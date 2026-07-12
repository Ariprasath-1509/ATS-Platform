CREATE TABLE notifications (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    recipient_id    UUID NOT NULL,
    event_type      VARCHAR(50) NOT NULL,
    message         TEXT NOT NULL,
    is_read         BOOLEAN NOT NULL DEFAULT false,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_notifications_organization_id ON notifications (organization_id);
CREATE INDEX idx_notifications_org_recipient ON notifications (organization_id, recipient_id, created_at);

ALTER TABLE notifications ENABLE ROW LEVEL SECURITY;
ALTER TABLE notifications FORCE ROW LEVEL SECURITY;

-- Every other service's RLS policy checks organization_id alone -- correct
-- there, since org-scoped business data is meant to be visible to any
-- authenticated member of that org. Notifications are personal: User A must
-- never see User B's notifications even inside the same org, so this policy
-- requires BOTH conditions (AND), not the OR identity-service's app_users
-- policy uses for its bootstrap self-lookup escape hatch -- there is no
-- analogous "resolve who I am" problem here, both dimensions are always
-- known upfront from the validated JWT (org_id claim + sub claim).
CREATE POLICY tenant_and_recipient_isolation_notifications ON notifications
    USING (
        organization_id = NULLIF(current_setting('app.current_org', true), '')::uuid
        AND recipient_id = NULLIF(current_setting('app.current_user', true), '')::uuid
    );
