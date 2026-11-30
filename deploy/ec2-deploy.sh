#!/usr/bin/env bash
set -Eeuo pipefail

deploy_path=${1:?Pass the existing production checkout directory}
target_sha=${2:?Pass the full deployment commit SHA}
diagnostic_log=${3:?Pass a private diagnostic log path}
[[ "$deploy_path" == /* && "$diagnostic_log" == /* && "$target_sha" =~ ^[0-9a-f]{40}$ ]] || exit 1

umask 077
# Keep raw Git, Docker, and database output on EC2. SSM receives stage summaries only.
exec 3>&1 >>"$diagnostic_log" 2>&1
stage='opening checkout'
trap 'if (( BASH_SUBSHELL == 0 )); then printf "Deployment failed at %s for %s. See %s\n" "$stage" "$target_sha" "$diagnostic_log" >&3; fi' ERR

cd "$deploy_path"
lock_path=$(git rev-parse --git-path from-darori-deploy.lock)
exec 9>"$lock_path"
stage='acquiring deployment lock'
flock -w 30 9

stage='checking production checkout'
if [[ "$(git branch --show-current)" != main || -n "$(git status --porcelain --untracked-files=no)" ]]; then
  echo 'Use a clean main checkout and preserve local changes before retrying.' >&3
  exit 1
fi
if ! git merge-base --is-ancestor HEAD "$target_sha"; then
  echo 'The requested SHA is older than or diverges from production main. Run the current main instead.' >&3
  exit 1
fi
test -f .env

stage='checking out requested SHA'
git merge --ff-only "$target_sha"
actual_sha=$(git rev-parse HEAD)
if [[ "$actual_sha" != "$target_sha" ]]; then
  echo 'The checkout does not match the requested SHA. Deployment stopped.' >&3
  exit 1
fi
printf 'EC2 checkout SHA: %s\n' "$actual_sha" >&3

stage='checking Compose and the existing database'
docker compose config --quiet
db_id=$(docker compose ps -q db)
if [[ -z "$db_id" || "$(docker inspect -f '{{.State.Health.Status}}' "$db_id")" != healthy ]]; then
  echo 'The existing Compose database must be running and healthy.' >&3
  exit 1
fi
docker compose images app

stage='building app image'
echo 'Building app image.' >&3
docker compose build app

db_sql() {
  docker compose exec -T db sh -c 'exec psql -X -v ON_ERROR_STOP=1 --single-transaction \
    -U "$POSTGRES_USER" -d "$POSTGRES_DB" "$@" -f -' psql "$@"
}

stage='checking migration history'
db_sql <<'SQL'
CREATE TABLE IF NOT EXISTS deployment_migration (
    filename TEXT PRIMARY KEY,
    applied_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
SQL

shopt -s nullglob
export LC_ALL=C
for migration in deploy/postgres/migrations/*.sql; do
  filename=${migration##*/}
  stage="applying migration $filename"
  printf 'Checking migration %s\n' "$filename" >&3
  {
    cat <<'SQL'
SELECT NOT EXISTS (
    SELECT 1 FROM deployment_migration WHERE filename = :'migration'
) AS pending \gset
\if :pending
SQL
    cat "$migration"
    printf '\n'
    cat <<'SQL'
INSERT INTO deployment_migration (filename) VALUES (:'migration');
\else
\echo Already applied
\endif
SQL
  } | db_sql --set="migration=$filename"
done

stage='starting app container'
docker compose up -d --no-deps --no-build app
app_id=$(docker compose ps -aq app)
test -n "$app_id"

stage='checking app container and HTTP'
for ((attempt = 1; attempt <= 60; attempt++)); do
  state=$(docker inspect -f '{{.State.Status}} {{if .State.Health}}{{.State.Health.Status}}{{end}}' "$app_id")
  if [[ "$state" == 'running ' || "$state" == 'running healthy' ]]; then
    if status=$(curl --silent --max-time 2 -o /dev/null -w '%{http_code}' \
      http://127.0.0.1:8080/api/v1/notices) && [[ "$status" == 200 ]]; then
      printf 'Deployed SHA: %s (app running, notices HTTP 200)\n' "$actual_sha" >&3
      exit 0
    fi
  fi
  sleep 2
done

docker compose ps -a app
echo 'The application did not become ready. Check docker compose logs --tail=100 app on EC2.' >&3
exit 1
