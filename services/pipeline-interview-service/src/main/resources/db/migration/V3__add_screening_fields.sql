ALTER TABLE applications
    ADD COLUMN match_score   INTEGER,
    ADD COLUMN match_verdict VARCHAR(30),
    ADD COLUMN screened_at   TIMESTAMPTZ;
