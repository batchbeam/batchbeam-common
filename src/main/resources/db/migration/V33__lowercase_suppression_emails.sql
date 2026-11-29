DELETE FROM suppressions
WHERE id IN (
    SELECT id FROM (
        SELECT id, row_number() OVER (PARTITION BY account_id, lower(email) ORDER BY unsubscribed_at, id) AS n
        FROM suppressions
    ) ranked
    WHERE n > 1
);

UPDATE suppressions SET email = lower(email) WHERE email <> lower(email);

ALTER TABLE suppressions ADD CONSTRAINT suppressions_email_lowercase CHECK (email = lower(email));
