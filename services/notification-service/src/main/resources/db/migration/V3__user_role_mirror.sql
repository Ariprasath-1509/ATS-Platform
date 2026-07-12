CREATE TABLE user_role_mirror (
    user_id         UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    role            VARCHAR(50) NOT NULL
);
CREATE INDEX idx_user_role_mirror_org_role ON user_role_mirror (organization_id, role);

ALTER TABLE user_role_mirror ENABLE ROW LEVEL SECURITY;
ALTER TABLE user_role_mirror FORCE ROW LEVEL SECURITY;

-- Unlike notifications (personal, org+recipient scoped -- see V1__init.sql),
-- this is a roster mirror consulted only from Kafka listeners doing
-- role-broadcast lookups ("everyone with role X in org O"), so it's scoped
-- like every other business-data table in the platform: org-only.
CREATE POLICY tenant_isolation_user_role_mirror ON user_role_mirror
    USING (organization_id = NULLIF(current_setting('app.current_org', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE ON user_role_mirror TO notification_app;
