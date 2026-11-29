-- Inbox preview text (preheader). Rendered as a hidden block at the top of the HTML at send time.
ALTER TABLE campaigns ADD COLUMN preview_text VARCHAR(255);
