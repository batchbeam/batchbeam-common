-- One row per logged-in device. Replaces the account's single API key as the dashboard credential: logging in on
-- one device no longer logs out the others, and the server enforces expiry and logout.
CREATE TABLE sessions (
    id           UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id   UUID        NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
    -- sha256 of the bm_session cookie value; the token itself is never stored
    token_hash   TEXT        NOT NULL UNIQUE,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    last_seen_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    expires_at   TIMESTAMPTZ NOT NULL,
    user_agent   TEXT
);

-- The cascade from accounts, and listing an account's devices.
CREATE INDEX idx_sessions_account_id ON sessions (account_id);

-- The API key is gone: the session cookie is the only credential. Drops idx_accounts_api_key_hash with it.
-- The worker and webhooks must already run a common whose Account no longer maps the column.
ALTER TABLE accounts DROP COLUMN api_key_hash;
