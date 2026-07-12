CREATE TABLE event_counts (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    event_type      VARCHAR(50) NOT NULL,
    occurred_date   DATE NOT NULL,
    count           BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_event_counts_org_type_date UNIQUE (organization_id, event_type, occurred_date)
);
CREATE INDEX idx_event_counts_organization_id ON event_counts (organization_id);

ALTER TABLE event_counts ENABLE ROW LEVEL SECURITY;
ALTER TABLE event_counts FORCE ROW LEVEL SECURITY;

-- Aggregate counts, not personal data (unlike notifications) -- any
-- authenticated member of the org can see them, so this is the standard
-- single-dimension org policy used everywhere except notification-service.
CREATE POLICY tenant_isolation_event_counts ON event_counts
    USING (organization_id = NULLIF(current_setting('app.current_org', true), '')::uuid);
