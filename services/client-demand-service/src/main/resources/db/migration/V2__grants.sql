-- client_demand_app is the non-superuser role the running application
-- connects as (created in infra/postgres/init-db.sh); Flyway itself runs as
-- the table-owning bootstrap role so it can grant this without needing
-- superuser privileges on the app's own runtime connection.
GRANT USAGE ON SCHEMA public TO client_demand_app;
GRANT SELECT, INSERT, UPDATE ON clients TO client_demand_app;
GRANT SELECT, INSERT, UPDATE ON cost_centers TO client_demand_app;
GRANT SELECT, INSERT, UPDATE ON projects TO client_demand_app;
GRANT SELECT, INSERT, UPDATE ON role_taxonomies TO client_demand_app;
GRANT SELECT, INSERT, UPDATE ON client_demands TO client_demand_app;
GRANT SELECT, INSERT, UPDATE ON requisitions TO client_demand_app;
