CREATE TABLE clients (
    id                     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id        UUID NOT NULL,
    name                   VARCHAR(255) NOT NULL,
    account_code           VARCHAR(100) NOT NULL,
    account_status         VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    approval_status        VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    billing_model          VARCHAR(50),
    margin_target_percent  NUMERIC(5,2),
    created_at             TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_clients_org_account_code UNIQUE (organization_id, account_code)
);
CREATE INDEX idx_clients_organization_id ON clients (organization_id);
CREATE INDEX idx_clients_org_status ON clients (organization_id, account_status);

CREATE TABLE cost_centers (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    name            VARCHAR(255) NOT NULL,
    code            VARCHAR(100) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_cost_centers_org_code UNIQUE (organization_id, code)
);
CREATE INDEX idx_cost_centers_organization_id ON cost_centers (organization_id);

CREATE TABLE projects (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    client_id       UUID NOT NULL REFERENCES clients(id),
    name            VARCHAR(255) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_projects_organization_id ON projects (organization_id);
CREATE INDEX idx_projects_client_id ON projects (client_id);

CREATE TABLE role_taxonomies (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    title           VARCHAR(255) NOT NULL,
    version         INTEGER NOT NULL DEFAULT 1,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_role_taxonomies_organization_id ON role_taxonomies (organization_id);

CREATE TABLE client_demands (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id         UUID NOT NULL,
    demand_code             VARCHAR(100) NOT NULL,
    client_id               UUID NOT NULL REFERENCES clients(id),
    project_id              UUID REFERENCES projects(id),
    status                  VARCHAR(30) NOT NULL DEFAULT 'RAISED',
    ats_stage               VARCHAR(30) NOT NULL DEFAULT 'CLIENT_DEMAND',
    assigned_rc_manager_id  UUID,
    assigned_rc_lead_id     UUID,
    raised_by_id            UUID NOT NULL,
    requirement_poc_id      UUID,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_client_demands_org_code UNIQUE (organization_id, demand_code)
);
CREATE INDEX idx_client_demands_organization_id ON client_demands (organization_id);
CREATE INDEX idx_client_demands_client_id ON client_demands (client_id);
CREATE INDEX idx_client_demands_org_status ON client_demands (organization_id, status);

CREATE TABLE requisitions (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id     UUID NOT NULL,
    client_demand_id    UUID NOT NULL REFERENCES client_demands(id),
    cost_center_id      UUID REFERENCES cost_centers(id),
    role_taxonomy_id    UUID REFERENCES role_taxonomies(id),
    hiring_manager_id   UUID,
    created_by_id       UUID NOT NULL,
    approval_level      INTEGER NOT NULL DEFAULT 0,
    status              VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    jd_text             TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_requisitions_client_demand_id UNIQUE (client_demand_id)
);
CREATE INDEX idx_requisitions_organization_id ON requisitions (organization_id);
CREATE INDEX idx_requisitions_org_status ON requisitions (organization_id, status);

-- Same tenant-isolation pattern as identity-service's app_users: RLS enforced
-- for every table, FORCE'd so even the owning role can't bypass it, backstopped
-- by connecting at runtime as the non-superuser client_demand_app role (see
-- infra/postgres/init-db.sh). No bootstrap-escape-hatch clause is needed here
-- (unlike app_users' keycloak_id OR-clause) because organization_id always
-- arrives pre-known from the JWT's org_id claim -- there's no "who am I"
-- chicken-and-egg lookup in this service.
DO $$
DECLARE
    tbl TEXT;
BEGIN
    FOR tbl IN SELECT unnest(ARRAY['clients','cost_centers','projects','role_taxonomies','client_demands','requisitions'])
    LOOP
        EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', tbl);
        EXECUTE format('ALTER TABLE %I FORCE ROW LEVEL SECURITY', tbl);
        EXECUTE format(
            'CREATE POLICY tenant_isolation_%1$s ON %1$s USING (organization_id = NULLIF(current_setting(''app.current_org'', true), '''')::uuid)',
            tbl
        );
    END LOOP;
END $$;
