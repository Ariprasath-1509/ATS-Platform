CREATE TABLE applications (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    candidate_id    UUID NOT NULL,
    requisition_id  UUID NOT NULL,
    status          VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
    pipeline_stage  VARCHAR(30) NOT NULL DEFAULT 'SOURCING',
    submitted_by_id UUID NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_applications_org_candidate_requisition UNIQUE (organization_id, candidate_id, requisition_id)
);
CREATE INDEX idx_applications_organization_id ON applications (organization_id);
CREATE INDEX idx_applications_org_status ON applications (organization_id, status);
CREATE INDEX idx_applications_candidate_id ON applications (candidate_id);
CREATE INDEX idx_applications_requisition_id ON applications (requisition_id);

-- Append-only: fixes the pilot's flaw where a single timestamp field per
-- transition meant a second status change silently overwrote the first
-- transition's actor/timestamp. No UPDATE or DELETE path exists on this
-- table from the API -- see ApplicationService.updateStatus.
CREATE TABLE application_history (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    application_id  UUID NOT NULL REFERENCES applications(id),
    from_status     VARCHAR(30),
    to_status       VARCHAR(30) NOT NULL,
    actor_id        UUID NOT NULL,
    occurred_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_application_history_organization_id ON application_history (organization_id);
CREATE INDEX idx_application_history_application_id ON application_history (application_id, occurred_at);

CREATE TABLE interviews (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id   UUID NOT NULL,
    application_id    UUID NOT NULL REFERENCES applications(id),
    round             INTEGER NOT NULL,
    panelist_id       UUID NOT NULL,
    scheduled_at      TIMESTAMPTZ NOT NULL,
    duration_minutes  INTEGER NOT NULL DEFAULT 60,
    status            VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    scorecard_notes   TEXT,
    candidate_nps     INTEGER,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    -- DB-level backstop for the duplicate-round rule; the panelist-overlap
    -- check has no equivalent constraint (it's a time-range comparison) and
    -- is enforced only in InterviewService.
    CONSTRAINT uq_interviews_application_round UNIQUE (application_id, round)
);
CREATE INDEX idx_interviews_organization_id ON interviews (organization_id);
CREATE INDEX idx_interviews_application_id ON interviews (application_id);
CREATE INDEX idx_interviews_org_panelist_scheduled ON interviews (organization_id, panelist_id, scheduled_at);

-- Same tenant-isolation pattern as every other service.
DO $$
DECLARE
    tbl TEXT;
BEGIN
    FOR tbl IN SELECT unnest(ARRAY['applications','application_history','interviews'])
    LOOP
        EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', tbl);
        EXECUTE format('ALTER TABLE %I FORCE ROW LEVEL SECURITY', tbl);
        EXECUTE format(
            'CREATE POLICY tenant_isolation_%1$s ON %1$s USING (organization_id = NULLIF(current_setting(''app.current_org'', true), '''')::uuid)',
            tbl
        );
    END LOOP;
END $$;
