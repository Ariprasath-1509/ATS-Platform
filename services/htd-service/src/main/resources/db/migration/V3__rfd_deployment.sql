CREATE TABLE htd_interview_evaluations (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id   UUID NOT NULL,
    batch_resource_id UUID NOT NULL REFERENCES htd_batch_resources(id),
    round             INTEGER NOT NULL,
    evaluator_id      UUID NOT NULL,
    score             NUMERIC(5,2),
    feedback          TEXT,
    recommendation    VARCHAR(20) NOT NULL DEFAULT 'HOLD',
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_htd_interview_evaluations_resource_round UNIQUE (batch_resource_id, round)
);
CREATE INDEX idx_htd_interview_evaluations_organization_id ON htd_interview_evaluations (organization_id);
CREATE INDEX idx_htd_interview_evaluations_batch_resource_id ON htd_interview_evaluations (batch_resource_id);

CREATE TABLE htd_resume_milestones (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id   UUID NOT NULL,
    batch_resource_id UUID NOT NULL REFERENCES htd_batch_resources(id),
    is_finalized      BOOLEAN NOT NULL DEFAULT false,
    finalized_at      TIMESTAMPTZ,
    notes             TEXT,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_htd_resume_milestones_batch_resource_id UNIQUE (batch_resource_id)
);
CREATE INDEX idx_htd_resume_milestones_organization_id ON htd_resume_milestones (organization_id);

CREATE TABLE htd_rfd_resources (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id   UUID NOT NULL,
    batch_resource_id UUID NOT NULL REFERENCES htd_batch_resources(id),
    status            VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    skill_summary     TEXT,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_htd_rfd_resources_batch_resource_id UNIQUE (batch_resource_id)
);
CREATE INDEX idx_htd_rfd_resources_organization_id ON htd_rfd_resources (organization_id);
CREATE INDEX idx_htd_rfd_resources_org_status ON htd_rfd_resources (organization_id, status);

CREATE TABLE htd_profile_shares (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    rfd_resource_id UUID NOT NULL REFERENCES htd_rfd_resources(id),
    -- Opaque reference to a ClientDemand in client-demand-service's own
    -- database -- no cross-service validation call, same posture used for
    -- every cross-service reference since Phase 1.
    demand_id       UUID NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'SHARED',
    shared_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_htd_profile_shares_organization_id ON htd_profile_shares (organization_id);
CREATE INDEX idx_htd_profile_shares_rfd_resource_id ON htd_profile_shares (rfd_resource_id);

CREATE TABLE htd_interview_schedules (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id  UUID NOT NULL,
    profile_share_id UUID NOT NULL REFERENCES htd_profile_shares(id),
    client_id        UUID NOT NULL,
    scheduled_at     TIMESTAMPTZ NOT NULL,
    status           VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_htd_interview_schedules_organization_id ON htd_interview_schedules (organization_id);
CREATE INDEX idx_htd_interview_schedules_profile_share_id ON htd_interview_schedules (profile_share_id);

CREATE TABLE htd_deployment_records (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id  UUID NOT NULL,
    profile_share_id UUID NOT NULL REFERENCES htd_profile_shares(id),
    client_id        UUID NOT NULL,
    deployed_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    billing_rate     NUMERIC(10,2),
    status           VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_htd_deployment_records_profile_share_id UNIQUE (profile_share_id)
);
CREATE INDEX idx_htd_deployment_records_organization_id ON htd_deployment_records (organization_id);

-- Same tenant-isolation pattern as every other table in this service.
DO $$
DECLARE
    tbl TEXT;
BEGIN
    FOR tbl IN SELECT unnest(ARRAY[
        'htd_interview_evaluations','htd_resume_milestones','htd_rfd_resources',
        'htd_profile_shares','htd_interview_schedules','htd_deployment_records'
    ])
    LOOP
        EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', tbl);
        EXECUTE format('ALTER TABLE %I FORCE ROW LEVEL SECURITY', tbl);
        EXECUTE format(
            'CREATE POLICY tenant_isolation_%1$s ON %1$s USING (organization_id = NULLIF(current_setting(''app.current_org'', true), '''')::uuid)',
            tbl
        );
    END LOOP;
END $$;
