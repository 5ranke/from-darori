CREATE TABLE IF NOT EXISTS story_analytics_event
(
    id                 UUID PRIMARY KEY,
    visit_id           UUID        NOT NULL,
    published_story_id UUID        NOT NULL REFERENCES newsletter_story (id) ON DELETE CASCADE,
    surface            VARCHAR(20) NOT NULL CHECK (surface IN ('HOME', 'CATEGORY_LIST', 'NEWSLETTER', 'STORY_DETAIL')),
    target             VARCHAR(10) NOT NULL CHECK (target IN ('CARD', 'BODY', 'LINK')),
    event_type         VARCHAR(20) NOT NULL CHECK (event_type IN ('IMPRESSION', 'CLICK', 'BODY_END', 'ACTIVE_TIME')),
    duration_ms        INTEGER     NOT NULL CHECK (duration_ms BETWEEN 0 AND 15000),
    received_at        TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_story_analytics_story_received
    ON story_analytics_event (published_story_id, received_at);
