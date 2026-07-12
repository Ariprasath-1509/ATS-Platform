CREATE TABLE organizations (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name        VARCHAR(255) NOT NULL,
    slug        VARCHAR(100) NOT NULL UNIQUE,
    plan_tier   VARCHAR(50)  NOT NULL DEFAULT 'STANDARD',
    status      VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE app_users (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    keycloak_id     UUID NOT NULL UNIQUE,
    email           VARCHAR(255) NOT NULL,
    display_name    VARCHAR(255) NOT NULL,
    role            VARCHAR(50)  NOT NULL,
    status          VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_app_users_org_email UNIQUE (organization_id, email)
);

CREATE INDEX idx_app_users_organization_id ON app_users (organization_id);
CREATE INDEX idx_app_users_role ON app_users (role);

-- Tenant isolation backstop: even if a future query forgets a WHERE clause,
-- Postgres itself refuses to return rows outside the caller's current org.
-- `app.current_org` is set per-transaction via TenantContext (see TenantContext.java) —
-- never at the session/connection level, so it can never leak across pooled connections.
-- FORCE is required in addition to ENABLE: without it, Postgres exempts the
-- table's *owning* role from RLS — and the app connects as that owning role,
-- which would silently defeat the whole policy.
ALTER TABLE app_users ENABLE ROW LEVEL SECURITY;
ALTER TABLE app_users FORCE ROW LEVEL SECURITY;

-- Bootstrap escape hatch: resolving "which org am I in" (GET /me) requires
-- looking a user up by keycloak_id *before* their org is known, so the plain
-- org filter alone would deadlock a user out of their own row. A user may
-- always see their own row via `app.current_keycloak_id` (set straight from
-- the JWT's `sub` claim, no DB round-trip); every other query still requires
-- the org filter. See TenantContext.applyCurrentKeycloakId / applyCurrentOrg.
CREATE POLICY tenant_isolation_app_users ON app_users
    USING (
        organization_id = current_setting('app.current_org', true)::uuid
        OR keycloak_id = current_setting('app.current_keycloak_id', true)::uuid
    );
