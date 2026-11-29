-- Lets account deletion (and GDPR requests) reach an account's webhook events: raw_payload holds recipient emails,
-- and until now nothing tied an event to its account. Nullable: events stored before this have no account.
ALTER TABLE webhook_events
    ADD COLUMN account_id UUID REFERENCES accounts(id) ON DELETE CASCADE;

-- Without it, every account deletion scans webhook_events (the fastest-growing table) for the cascade.
CREATE INDEX idx_webhook_events_account_id ON webhook_events (account_id);
