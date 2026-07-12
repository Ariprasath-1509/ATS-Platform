-- Local mirror of client-demand-service's ClientDemand.clientId, populated
-- from the demand-raised Kafka topic. clientId is immutable after a demand
-- is raised, so this is a simple insert-only upsert keyed by demand_id.
CREATE TABLE demand_client_mirror (
    demand_id       UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    client_id       UUID NOT NULL
);
CREATE INDEX idx_demand_client_mirror_organization_id ON demand_client_mirror (organization_id);

ALTER TABLE demand_client_mirror ENABLE ROW LEVEL SECURITY;
ALTER TABLE demand_client_mirror FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_demand_client_mirror ON demand_client_mirror
    USING (organization_id = NULLIF(current_setting('app.current_org', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE ON demand_client_mirror TO htd_app;

-- Denormalized so a CLIENT-scoped RLS policy can filter shares directly.
-- Nullable: shares created before this migration (or before the Kafka mirror
-- above is warm for a given demand) have no known client_id and are simply
-- invisible to CLIENT-scoped callers -- see the Phase 10 plan's scope note.
ALTER TABLE htd_profile_shares ADD COLUMN client_id UUID;

-- Restrictive policy ANDs with the existing permissive tenant_isolation_*
-- policy: a no-op (full org visibility) for staff, whose tokens never carry
-- a client_id claim; a hard filter to one client's rows for CLIENT-role
-- callers. Same pattern as Phase 9's client-demand-service policies.
CREATE POLICY client_scope_htd_profile_shares ON htd_profile_shares AS RESTRICTIVE
    USING (NULLIF(current_setting('app.current_client', true), '') IS NULL
        OR client_id = NULLIF(current_setting('app.current_client', true), '')::uuid);
