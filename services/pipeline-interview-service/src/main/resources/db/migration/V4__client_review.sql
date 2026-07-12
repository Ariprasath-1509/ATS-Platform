-- Local mirror of client-demand-service's Requisition.clientId, populated
-- from the requisition-created Kafka topic. clientId is immutable once a
-- requisition is created, so this is a simple insert-only upsert keyed by
-- requisition_id.
CREATE TABLE requisition_client_mirror (
    requisition_id  UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    client_id       UUID NOT NULL
);
CREATE INDEX idx_requisition_client_mirror_organization_id ON requisition_client_mirror (organization_id);

ALTER TABLE requisition_client_mirror ENABLE ROW LEVEL SECURITY;
ALTER TABLE requisition_client_mirror FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_requisition_client_mirror ON requisition_client_mirror
    USING (organization_id = NULLIF(current_setting('app.current_org', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE ON requisition_client_mirror TO pipeline_interview_app;

-- Denormalized so a CLIENT-scoped RLS policy can filter applications
-- directly. Nullable: an application never shared with a client (or shared
-- before the mirror above is warm for its requisition) has no known
-- client_id and is simply invisible to CLIENT-scoped callers -- the correct
-- default, since a client should never see un-shared candidates.
ALTER TABLE applications ADD COLUMN client_id UUID;
ALTER TABLE applications ADD COLUMN client_review_status VARCHAR(20);
ALTER TABLE applications ADD COLUMN shared_with_client_at TIMESTAMPTZ;
ALTER TABLE applications ADD COLUMN shared_by_id UUID;
ALTER TABLE applications ADD COLUMN client_feedback_at TIMESTAMPTZ;
ALTER TABLE applications ADD COLUMN client_feedback_by_id UUID;
ALTER TABLE applications ADD COLUMN client_feedback_notes TEXT;

-- Restrictive policy ANDs with the existing permissive tenant_isolation_*
-- policy: a no-op (full org visibility) for staff, whose tokens never carry
-- a client_id claim; a hard filter to one client's rows for CLIENT-role
-- callers. Same pattern as Phase 9/10's client-scoping policies.
CREATE POLICY client_scope_applications ON applications AS RESTRICTIVE
    USING (NULLIF(current_setting('app.current_client', true), '') IS NULL
        OR client_id = NULLIF(current_setting('app.current_client', true), '')::uuid);
