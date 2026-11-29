-- Never written or read. The link to a recipient is already in raw_payload->'data'->>'email_id'
-- (= campaign_recipients.resend_message_id), and the FK without ON DELETE would have made retention
-- fail with an FK violation as soon as the column was filled. Dropping the column drops the FK.
ALTER TABLE webhook_events DROP COLUMN campaign_recipient_id;
