CREATE TABLE htd_batches (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    batch_code      VARCHAR(100) NOT NULL,
    rc_manager_id   UUID NOT NULL,
    mentor_id       UUID NOT NULL,
    status          VARCHAR(30) NOT NULL DEFAULT 'FORMING',
    start_date      DATE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_htd_batches_org_code UNIQUE (organization_id, batch_code)
);
CREATE INDEX idx_htd_batches_organization_id ON htd_batches (organization_id);
CREATE INDEX idx_htd_batches_org_status ON htd_batches (organization_id, status);

CREATE TABLE htd_scrum_teams (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    batch_id        UUID NOT NULL REFERENCES htd_batches(id),
    name            VARCHAR(255) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_htd_scrum_teams_organization_id ON htd_scrum_teams (organization_id);
CREATE INDEX idx_htd_scrum_teams_batch_id ON htd_scrum_teams (batch_id);

CREATE TABLE htd_batch_resources (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    batch_id        UUID NOT NULL REFERENCES htd_batches(id),
    candidate_id    UUID NOT NULL,
    -- Full stage list up front (even though this phase only drives through
    -- MOCK_EVALUATION) so Phase 2b's RFD/deployment work doesn't need an
    -- enum-extending migration.
    stage           VARCHAR(30) NOT NULL DEFAULT 'ONBOARDING',
    scrum_team_id   UUID REFERENCES htd_scrum_teams(id),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_htd_batch_resources_batch_candidate UNIQUE (batch_id, candidate_id)
);
CREATE INDEX idx_htd_batch_resources_organization_id ON htd_batch_resources (organization_id);
CREATE INDEX idx_htd_batch_resources_batch_id ON htd_batch_resources (batch_id);
CREATE INDEX idx_htd_batch_resources_org_stage ON htd_batch_resources (organization_id, stage);

CREATE TABLE htd_onboarding_checklist_items (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id   UUID NOT NULL,
    batch_resource_id UUID NOT NULL REFERENCES htd_batch_resources(id),
    item_name         VARCHAR(255) NOT NULL,
    is_complete       BOOLEAN NOT NULL DEFAULT false,
    completed_at      TIMESTAMPTZ,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_htd_checklist_items_organization_id ON htd_onboarding_checklist_items (organization_id);
CREATE INDEX idx_htd_checklist_items_batch_resource_id ON htd_onboarding_checklist_items (batch_resource_id);

CREATE TABLE htd_training_records (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id   UUID NOT NULL,
    batch_resource_id UUID NOT NULL REFERENCES htd_batch_resources(id),
    training_date     DATE NOT NULL,
    topic             VARCHAR(255),
    attendance_status VARCHAR(30) NOT NULL DEFAULT 'PRESENT',
    score             NUMERIC(5,2),
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_htd_training_records_resource_date UNIQUE (batch_resource_id, training_date)
);
CREATE INDEX idx_htd_training_records_organization_id ON htd_training_records (organization_id);
CREATE INDEX idx_htd_training_records_batch_resource_id ON htd_training_records (batch_resource_id);

CREATE TABLE htd_mock_evaluations (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id   UUID NOT NULL,
    batch_resource_id UUID NOT NULL REFERENCES htd_batch_resources(id),
    mock_number       INTEGER NOT NULL,
    evaluator_id      UUID NOT NULL,
    score             NUMERIC(5,2),
    feedback          TEXT,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_htd_mock_evaluations_resource_mock UNIQUE (batch_resource_id, mock_number)
);
CREATE INDEX idx_htd_mock_evaluations_organization_id ON htd_mock_evaluations (organization_id);
CREATE INDEX idx_htd_mock_evaluations_batch_resource_id ON htd_mock_evaluations (batch_resource_id);

-- Same tenant-isolation pattern as every other service.
DO $$
DECLARE
    tbl TEXT;
BEGIN
    FOR tbl IN SELECT unnest(ARRAY[
        'htd_batches','htd_scrum_teams','htd_batch_resources',
        'htd_onboarding_checklist_items','htd_training_records','htd_mock_evaluations'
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
