CREATE TABLE associates (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    candidate_id    UUID NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'ON_BENCH',
    bench_since     TIMESTAMPTZ,
    billable        BOOLEAN NOT NULL DEFAULT FALSE,
    joined_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_associates_candidate_id UNIQUE (candidate_id)
);
CREATE INDEX idx_associates_organization_id ON associates (organization_id);

ALTER TABLE associates ENABLE ROW LEVEL SECURITY;
ALTER TABLE associates FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_associates ON associates
    USING (organization_id = NULLIF(current_setting('app.current_org', true), '')::uuid);

CREATE TABLE projects (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    code            VARCHAR(50) NOT NULL,
    name            VARCHAR(255) NOT NULL,
    client_id       UUID NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    start_date      DATE,
    end_date        DATE,
    skills_needed   TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_projects_code UNIQUE (code)
);
CREATE INDEX idx_projects_organization_id ON projects (organization_id);

ALTER TABLE projects ENABLE ROW LEVEL SECURITY;
ALTER TABLE projects FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_projects ON projects
    USING (organization_id = NULLIF(current_setting('app.current_org', true), '')::uuid);

CREATE TABLE project_allocations (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id     UUID NOT NULL,
    associate_id        UUID NOT NULL REFERENCES associates (id),
    project_id          UUID NOT NULL REFERENCES projects (id),
    allocation_percent  NUMERIC(5, 2) NOT NULL DEFAULT 100,
    start_date          DATE NOT NULL DEFAULT CURRENT_DATE,
    effective_date      DATE,
    end_date            DATE,
    billable            BOOLEAN NOT NULL DEFAULT TRUE,
    billing_rate        NUMERIC(12, 2),
    cost_rate           NUMERIC(12, 2),
    utilization_target  NUMERIC(5, 2),
    client_approved_at  TIMESTAMPTZ,
    approved_by_id      UUID,
    notes               TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_project_allocations_organization_id ON project_allocations (organization_id);
CREATE INDEX idx_project_allocations_associate_id ON project_allocations (associate_id);
CREATE INDEX idx_project_allocations_project_id ON project_allocations (project_id);

ALTER TABLE project_allocations ENABLE ROW LEVEL SECURITY;
ALTER TABLE project_allocations FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_project_allocations ON project_allocations
    USING (organization_id = NULLIF(current_setting('app.current_org', true), '')::uuid);
