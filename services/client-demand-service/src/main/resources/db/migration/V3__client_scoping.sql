-- Denormalized so a CLIENT-scoped RLS policy can filter requisitions directly,
-- without requiring a join through client_demands inside the policy itself.
ALTER TABLE requisitions ADD COLUMN client_id UUID;
UPDATE requisitions r SET client_id = cd.client_id
    FROM client_demands cd WHERE cd.id = r.client_demand_id;
ALTER TABLE requisitions ALTER COLUMN client_id SET NOT NULL;
CREATE INDEX idx_requisitions_client_id ON requisitions (client_id);

-- Restrictive policies AND with the existing permissive tenant_isolation_*
-- policies: a no-op (full org visibility) for staff, whose tokens never carry
-- a client_id claim and so never call TenantContext.applyCurrentClient with a
-- non-null value; a hard filter to one client's rows for CLIENT-role callers.
-- This is what makes every existing @PreAuthorize-free GET endpoint in this
-- service automatically safe once a CLIENT-role user is provisioned.
CREATE POLICY client_scope_clients ON clients AS RESTRICTIVE
    USING (NULLIF(current_setting('app.current_client', true), '') IS NULL
        OR id = NULLIF(current_setting('app.current_client', true), '')::uuid);

CREATE POLICY client_scope_client_demands ON client_demands AS RESTRICTIVE
    USING (NULLIF(current_setting('app.current_client', true), '') IS NULL
        OR client_id = NULLIF(current_setting('app.current_client', true), '')::uuid);

CREATE POLICY client_scope_requisitions ON requisitions AS RESTRICTIVE
    USING (NULLIF(current_setting('app.current_client', true), '') IS NULL
        OR client_id = NULLIF(current_setting('app.current_client', true), '')::uuid);
