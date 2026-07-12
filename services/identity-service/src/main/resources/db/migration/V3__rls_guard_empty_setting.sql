-- current_setting(name, true) is documented to return NULL when a custom GUC
-- was never set in the session, but under HikariCP's pooled connections we
-- observed it come back as an empty string instead in some request paths
-- (GET /me hit this: casting '' to uuid threw, instead of the OR clause
-- simply evaluating to unknown/false the way NULL does). NULLIF guards both
-- representations of "not set" identically, with no change in the isolation
-- semantics -- an empty value still fails to match any real organization_id
-- or keycloak_id.
DROP POLICY tenant_isolation_app_users ON app_users;

CREATE POLICY tenant_isolation_app_users ON app_users
    USING (
        organization_id = NULLIF(current_setting('app.current_org', true), '')::uuid
        OR keycloak_id = NULLIF(current_setting('app.current_keycloak_id', true), '')::uuid
    );
