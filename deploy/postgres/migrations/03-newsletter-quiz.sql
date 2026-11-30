ALTER TABLE newsletter_delivery
    ADD COLUMN IF NOT EXISTS quiz_choice_index INTEGER CHECK (quiz_choice_index IN (0, 1)),
    ADD COLUMN IF NOT EXISTS quiz_correct BOOLEAN,
    ADD COLUMN IF NOT EXISTS quiz_answered_at TIMESTAMPTZ CHECK (
        (quiz_answered_at IS NULL AND quiz_choice_index IS NULL AND quiz_correct IS NULL)
        OR (quiz_answered_at IS NOT NULL AND quiz_choice_index IS NOT NULL AND quiz_correct IS NOT NULL)
    );
