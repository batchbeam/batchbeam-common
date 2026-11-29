ALTER TABLE unsubscribes RENAME TO suppressions;

ALTER TABLE suppressions
    ADD COLUMN reason VARCHAR(32) NOT NULL DEFAULT 'UNSUBSCRIBE';

ALTER TABLE suppressions
    RENAME CONSTRAINT unsubscribes_account_id_email_key TO suppressions_account_id_email_key;

CREATE INDEX idx_suppressions_account_id
    ON suppressions(account_id);
