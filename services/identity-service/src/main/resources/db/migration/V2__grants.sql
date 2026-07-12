-- identity_app is the non-superuser role the running application connects
-- as (created in infra/postgres/init-db.sh); this migration runs as the
-- table-owning bootstrap role and grants identity_app exactly the DML it
-- needs -- no DDL, no bypassing the tenant_isolation_app_users RLS policy.
GRANT USAGE ON SCHEMA public TO identity_app;
GRANT SELECT, INSERT, UPDATE ON organizations TO identity_app;
GRANT SELECT, INSERT, UPDATE ON app_users TO identity_app;
