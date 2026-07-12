CREATE TABLE candidates (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    email           VARCHAR(255) NOT NULL,
    first_name      VARCHAR(255) NOT NULL,
    last_name       VARCHAR(255) NOT NULL,
    phone           VARCHAR(50),
    resume_text     TEXT,
    dedupe_hash     VARCHAR(64) NOT NULL,
    location        VARCHAR(255),
    status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_candidates_org_email UNIQUE (organization_id, email)
);
-- Dedupe is per-org, matching uq_candidates_org_email above: two different
-- tenants can legitimately have a candidate with the same resume content.
CREATE INDEX idx_candidates_organization_id ON candidates (organization_id);
CREATE INDEX idx_candidates_org_dedupe_hash ON candidates (organization_id, dedupe_hash);

CREATE TABLE talent_pools (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    name            VARCHAR(255) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_talent_pools_organization_id ON talent_pools (organization_id);

CREATE TABLE talent_pool_members (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    pool_id         UUID NOT NULL REFERENCES talent_pools(id),
    candidate_id    UUID NOT NULL REFERENCES candidates(id),
    added_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_pool_member UNIQUE (pool_id, candidate_id)
);
CREATE INDEX idx_talent_pool_members_organization_id ON talent_pool_members (organization_id);
CREATE INDEX idx_talent_pool_members_candidate_id ON talent_pool_members (candidate_id);

-- Same tenant-isolation pattern as identity-service/client-demand-service.
DO $$
DECLARE
    tbl TEXT;
BEGIN
    FOR tbl IN SELECT unnest(ARRAY['candidates','talent_pools','talent_pool_members'])
    LOOP
        EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', tbl);
        EXECUTE format('ALTER TABLE %I FORCE ROW LEVEL SECURITY', tbl);
        EXECUTE format(
            'CREATE POLICY tenant_isolation_%1$s ON %1$s USING (organization_id = NULLIF(current_setting(''app.current_org'', true), '''')::uuid)',
            tbl
        );
    END LOOP;
END $$;
