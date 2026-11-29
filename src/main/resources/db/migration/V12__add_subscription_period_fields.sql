ALTER TABLE accounts
    ADD COLUMN stripe_current_period_end TIMESTAMPTZ,
    ADD COLUMN stripe_cancel_at_period_end BOOLEAN NOT NULL DEFAULT FALSE;
