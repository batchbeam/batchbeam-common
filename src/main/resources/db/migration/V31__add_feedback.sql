-- Feedback from the dashboard (signed in) and the marketing pages (anonymous, Turnstile-checked). Only the api
-- reads or writes it; each row is also emailed to the team when it arrives.
CREATE TABLE feedback (
    id         UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    -- null for marketing feedback, and once the account is deleted
    account_id UUID        REFERENCES accounts(id) ON DELETE SET NULL,
    -- the account's plan when it was sent
    plan       TEXT,
    -- app | first_campaign | marketing
    source     TEXT        NOT NULL,
    -- marketing page path the form was on
    page       TEXT,
    message    TEXT        NOT NULL,
    -- reply address a marketing visitor chose to leave; signed-in feedback replies to the account email instead
    email      TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_feedback_account_id ON feedback (account_id);
