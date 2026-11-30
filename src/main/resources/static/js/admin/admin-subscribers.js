(async () => {
  const authenticatedUser = await window.DaroriAdminAuthPage.ready;
  if (!authenticatedUser) return;
  const data = window.DaroriAdminSubscribersData;
  const $ = id => document.getElementById(id);
  const form = $('subscriber-form');
  const dialog = $('subscriber-delete-dialog');
  const pageSize = 4;
  let page = 0;
  let pendingDelete = null;
  let busy = false;
  const routes = window.DaroriAdmin.routes;
  routes.subscribers = 'subscribers.html';
  routes.notices = 'notices.html';
  document.querySelector('[data-admin-sidebar] [aria-current="page"]').href = routes.subscribers;
  function status(message) { $('subscriber-status-message').textContent = message; }
  function showErrors(errors) {
    for (const key of ['name', 'email']) {
      const error = $(`subscriber-${key}-error`);
      error.textContent = errors[key] || ''; error.hidden = !errors[key];
      $(`subscriber-${key}`).setAttribute('aria-invalid', String(Boolean(errors[key])));
    }
  }
  function focusError(errors) { $(`subscriber-${Object.keys(errors)[0]}`).focus(); }
  async function run(action, errorTarget) {
    if (busy) return;
    busy = true;
    const controls = [...document.querySelectorAll('#subscriber-form button, #subscriber-list button, #subscriber-more, #subscriber-delete-dialog button')];
    const disabled = controls.map(node => node.disabled);
    controls.forEach(node => { node.disabled = true; });
    try { await action(); }
    catch (error) {
      if (error.fields) { showErrors(error.fields); focusError(error.fields); }
      else if (errorTarget && dialog.open) { errorTarget.textContent = error.message || '처리하지 못했습니다. 다시 시도해 주세요.'; errorTarget.hidden = false; }
      else status(error.message || '처리하지 못했습니다. 다시 시도해 주세요.');
    } finally { controls.forEach((node, index) => { node.disabled = disabled[index]; }); busy = false; }
  }
  function openDelete(item) {
    if (busy || dialog.open) return;
    pendingDelete = item;
    $('subscriber-delete-name').textContent = item.name || '이름 미입력';
    $('subscriber-delete-email').textContent = item.email;
    $('subscriber-delete-error').textContent = ''; $('subscriber-delete-error').hidden = true;
    dialog.returnValue = '';
    dialog.showModal(); $('subscriber-delete-cancel').focus();
  }
  async function render(nextPage = 0) {
    const result = await data.list(nextPage, pageSize);
    page = result.page;
    const items = result.subscribers;
    $('subscriber-summary').textContent = `현재 구독자 ${result.totalElements}명`;
    const list = $('subscriber-list');
    if (page === 0) list.replaceChildren();
    if (page === 0 && !items.length) {
      const empty = document.createElement('li'); empty.className = 'subscriber-empty'; empty.textContent = '현재 구독 중인 구독자가 없습니다.'; list.append(empty);
    }
    items.forEach(item => {
      const row = document.createElement('li'); row.className = 'subscriber-row';
      const person = document.createElement('div'); person.className = 'subscriber-person';
      const email = document.createElement('p'); email.className = 'subscriber-email'; email.textContent = item.email;
      const meta = document.createElement('div'); meta.className = 'subscriber-person-meta';
      const name = document.createElement('span'); name.className = 'subscriber-name'; name.textContent = item.name || '이름 미입력';
      const badge = document.createElement('span'); badge.className = 'subscriber-state'; badge.textContent = '구독 중';
      meta.append(name, badge);
      if (Number.isInteger(item.newsletterQuizCorrectCount)) {
        const count = document.createElement('span');
        count.textContent = `퀴즈 정답 ${item.newsletterQuizCorrectCount}회`;
        meta.append(count);
      }
      person.append(email, meta);
      const remove = document.createElement('button'); remove.type = 'button'; remove.className = 'admin-button admin-button--outline subscriber-remove'; remove.textContent = '삭제';
      remove.setAttribute('aria-label', `${item.email} 삭제 확인`); remove.addEventListener('click', () => openDelete(item));
      row.append(person, remove); list.append(row);
    });
    const remaining = Math.max(0, result.totalElements - (page * pageSize + items.length));
    $('subscriber-more').hidden = !result.hasNext;
    $('subscriber-more-label').textContent = `더 보기 (남은 ${remaining}명)`;
  }
  form.addEventListener('submit', event => {
    event.preventDefault(); if (busy) return;
    const input = { name: $('subscriber-name').value, email: $('subscriber-email').value };
    const errors = data.validate(input);
    if (!errors.email && $('subscriber-email').validity.typeMismatch) errors.email = '올바른 이메일 형식을 입력해 주세요.';
    showErrors(errors);
    if (Object.keys(errors).length) { focusError(errors); return; }
    run(async () => {
      await data.create(input); form.reset(); showErrors({}); await render();
      status('구독자를 추가했습니다.'); $('subscriber-list-heading').focus();
    });
  });
  $('subscriber-more').addEventListener('click', () => run(async () => {
    const previousCount = $('subscriber-list').childElementCount; await render(page + 1);
    $('subscriber-list').children[previousCount]?.querySelector('button')?.focus();
  }));
  $('subscriber-delete-confirm').addEventListener('click', () => {
    if (!pendingDelete) return;
    const id = pendingDelete.subscriberId;
    run(async () => {
      await data.remove(id); dialog.close('deleted');
      status('구독을 해지했습니다.'); await render(); $('subscriber-list-heading').focus();
    }, $('subscriber-delete-error'));
  });
  dialog.addEventListener('cancel', event => { if (busy) event.preventDefault(); });
  dialog.addEventListener('close', () => { pendingDelete = null; });
  run(render);
})();
