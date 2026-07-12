CREATE TABLE screening_records (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    application_id  UUID NOT NULL,
    match_score     INTEGER NOT NULL,
    occurred_at     TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_screening_records_application UNIQUE (application_id)
);
CREATE INDEX idx_screening_records_organization_id ON screening_records (organization_id);

CREATE TABLE accepted_offer_records (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    offer_id        UUID NOT NULL,
    ctc_fixed       NUMERIC NOT NULL,
    occurred_at     TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_accepted_offer_records_offer UNIQUE (offer_id)
);
CREATE INDEX idx_accepted_offer_records_organization_id ON accepted_offer_records (organization_id);

DO $$
DECLARE
    tbl TEXT;
BEGIN
    FOR tbl IN SELECT unnest(ARRAY['screening_records','accepted_offer_records'])
    LOOP
        EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', tbl);
        EXECUTE format('ALTER TABLE %I FORCE ROW LEVEL SECURITY', tbl);
        EXECUTE format(
            'CREATE POLICY tenant_isolation_%1$s ON %1$s USING (organization_id = NULLIF(current_setting(''app.current_org'', true), '''')::uuid)',
            tbl
        );
    END LOOP;
END $$;

GRANT SELECT, INSERT, UPDATE ON screening_records TO analytics_app;
GRANT SELECT, INSERT, UPDATE ON accepted_offer_records TO analytics_app;
