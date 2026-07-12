#!/bin/bash
set -e

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
    CREATE DATABASE identity_db;

    -- Non-superuser role each service's app connection uses at runtime.
    -- $POSTGRES_USER (the bootstrap role) is a Postgres SUPERUSER, and
    -- superusers unconditionally bypass Row Level Security no matter what
    -- ENABLE/FORCE RLS says on a table -- so the app must never connect as
    -- it, only Flyway (schema migrations) should. See V2__grants.sql for the
    -- privileges this role gets on identity_db's tables.
    CREATE ROLE identity_app LOGIN PASSWORD 'identity_app' NOSUPERUSER NOCREATEDB NOCREATEROLE;
    GRANT CONNECT ON DATABASE identity_db TO identity_app;

    CREATE DATABASE client_demand_db;
    CREATE ROLE client_demand_app LOGIN PASSWORD 'client_demand_app' NOSUPERUSER NOCREATEDB NOCREATEROLE;
    GRANT CONNECT ON DATABASE client_demand_db TO client_demand_app;

    CREATE DATABASE candidate_sourcing_db;
    CREATE ROLE candidate_sourcing_app LOGIN PASSWORD 'candidate_sourcing_app' NOSUPERUSER NOCREATEDB NOCREATEROLE;
    GRANT CONNECT ON DATABASE candidate_sourcing_db TO candidate_sourcing_app;

    CREATE DATABASE pipeline_interview_db;
    CREATE ROLE pipeline_interview_app LOGIN PASSWORD 'pipeline_interview_app' NOSUPERUSER NOCREATEDB NOCREATEROLE;
    GRANT CONNECT ON DATABASE pipeline_interview_db TO pipeline_interview_app;

    CREATE DATABASE offer_bgv_db;
    CREATE ROLE offer_bgv_app LOGIN PASSWORD 'offer_bgv_app' NOSUPERUSER NOCREATEDB NOCREATEROLE;
    GRANT CONNECT ON DATABASE offer_bgv_db TO offer_bgv_app;

    CREATE DATABASE htd_db;
    CREATE ROLE htd_app LOGIN PASSWORD 'htd_app' NOSUPERUSER NOCREATEDB NOCREATEROLE;
    GRANT CONNECT ON DATABASE htd_db TO htd_app;

    CREATE DATABASE notification_db;
    CREATE ROLE notification_app LOGIN PASSWORD 'notification_app' NOSUPERUSER NOCREATEDB NOCREATEROLE;
    GRANT CONNECT ON DATABASE notification_db TO notification_app;

    CREATE DATABASE analytics_db;
    CREATE ROLE analytics_app LOGIN PASSWORD 'analytics_app' NOSUPERUSER NOCREATEDB NOCREATEROLE;
    GRANT CONNECT ON DATABASE analytics_db TO analytics_app;

    CREATE DATABASE deployment_db;
    CREATE ROLE deployment_app LOGIN PASSWORD 'deployment_app' NOSUPERUSER NOCREATEDB NOCREATEROLE;
    GRANT CONNECT ON DATABASE deployment_db TO deployment_app;

    CREATE DATABASE performance_db;
    CREATE ROLE performance_app LOGIN PASSWORD 'performance_app' NOSUPERUSER NOCREATEDB NOCREATEROLE;
    GRANT CONNECT ON DATABASE performance_db TO performance_app;
EOSQL
