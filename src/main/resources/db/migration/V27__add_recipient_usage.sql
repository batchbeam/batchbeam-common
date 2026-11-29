-- Which addresses an account has emailed in the last 30 days, for the plan's recipient limit.
-- Not tied to campaigns: retention deletes campaigns (Free after 7 days) and their recipients with them,
-- which made the 30-day limit forget people after 7 days.
CREATE TABLE recipient_usage (
    account_id    UUID        NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
    email         TEXT        NOT NULL,
    first_used_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (account_id, email)
);

CREATE INDEX idx_recipient_usage_account_first_used
    ON recipient_usage (account_id, first_used_at);

