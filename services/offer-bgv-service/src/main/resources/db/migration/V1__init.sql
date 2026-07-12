CREATE TABLE offers (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    application_id  UUID NOT NULL,
    -- Denormalized from the application at creation time: enforcing
    -- one-active-offer-per-candidate needs to query by candidate without a
    -- cross-service call back to pipeline-interview-service.
    candidate_id    UUID NOT NULL,
    ctc_fixed       NUMERIC(12,2) NOT NULL,
    ctc_variable    NUMERIC(12,2),
    band_min        NUMERIC(12,2) NOT NULL,
    band_max        NUMERIC(12,2) NOT NULL,
    compa_ratio     NUMERIC(6,4) NOT NULL,
    is_band_breach  BOOLEAN NOT NULL,
    status          VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    created_by_id   UUID NOT NULL,
    approver_id     UUID,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_offers_organization_id ON offers (organization_id);
CREATE INDEX idx_offers_org_candidate ON offers (organization_id, candidate_id);
CREATE INDEX idx_offers_org_status ON offers (organization_id, status);

CREATE TABLE bgv_cases (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    offer_id        UUID NOT NULL REFERENCES offers(id),
    vendor          VARCHAR(100),
    status          VARCHAR(30) NOT NULL DEFAULT 'INITIATED',
    report_rating   VARCHAR(30),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_bgv_cases_offer_id UNIQUE (offer_id)
);
CREATE INDEX idx_bgv_cases_organization_id ON bgv_cases (organization_id);

CREATE TABLE bgv_checks (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    bgv_case_id     UUID NOT NULL REFERENCES bgv_cases(id),
    check_type      VARCHAR(30) NOT NULL,
    status          VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_bgv_checks_case_type UNIQUE (bgv_case_id, check_type)
);
CREATE INDEX idx_bgv_checks_organization_id ON bgv_checks (organization_id);
CREATE INDEX idx_bgv_checks_case_id ON bgv_checks (bgv_case_id);

CREATE TABLE onboarding_tasks (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    offer_id        UUID NOT NULL REFERENCES offers(id),
    task_type       VARCHAR(100) NOT NULL,
    owner_id        UUID NOT NULL,
    approver_id     UUID,
    status          VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_onboarding_tasks_organization_id ON onboarding_tasks (organization_id);
CREATE INDEX idx_onboarding_tasks_offer_id ON onboarding_tasks (offer_id);

-- Same tenant-isolation pattern as every other service.
DO $$
DECLARE
    tbl TEXT;
BEGIN
    FOR tbl IN SELECT unnest(ARRAY['offers','bgv_cases','bgv_checks','onboarding_tasks'])
    LOOP
        EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', tbl);
        EXECUTE format('ALTER TABLE %I FORCE ROW LEVEL SECURITY', tbl);
        EXECUTE format(
            'CREATE POLICY tenant_isolation_%1$s ON %1$s USING (organization_id = NULLIF(current_setting(''app.current_org'', true), '''')::uuid)',
            tbl
        );
    END LOOP;
END $$;
