CREATE TABLE htd_retrospectives (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    batch_id        UUID NOT NULL REFERENCES htd_batches(id),
    month_key       VARCHAR(7) NOT NULL,
    summary         TEXT,
    created_by_id   UUID NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_htd_retrospectives_batch_month UNIQUE (batch_id, month_key)
);
CREATE INDEX idx_htd_retrospectives_organization_id ON htd_retrospectives (organization_id);
CREATE INDEX idx_htd_retrospectives_batch_id ON htd_retrospectives (batch_id);

CREATE TABLE htd_retrospective_action_items (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id   UUID NOT NULL,
    retrospective_id  UUID NOT NULL REFERENCES htd_retrospectives(id),
    description       TEXT NOT NULL,
    owner_id          UUID NOT NULL,
    status            VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    due_date          DATE,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_htd_action_items_organization_id ON htd_retrospective_action_items (organization_id);
CREATE INDEX idx_htd_action_items_retrospective_id ON htd_retrospective_action_items (retrospective_id);

CREATE TABLE htd_resource_documents (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id   UUID NOT NULL,
    batch_resource_id UUID NOT NULL REFERENCES htd_batch_resources(id),
    document_type     VARCHAR(30) NOT NULL,
    file_reference    TEXT NOT NULL,
    uploaded_by_id    UUID NOT NULL,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_htd_resource_documents_organization_id ON htd_resource_documents (organization_id);
CREATE INDEX idx_htd_resource_documents_batch_resource_id ON htd_resource_documents (batch_resource_id);

-- Same tenant-isolation pattern as every other table in this service.
DO $$
DECLARE
    tbl TEXT;
BEGIN
    FOR tbl IN SELECT unnest(ARRAY[
        'htd_retrospectives','htd_retrospective_action_items','htd_resource_documents'
    ])
    LOOP
        EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', tbl);
        EXECUTE format('ALTER TABLE %I FORCE ROW LEVEL SECURITY', tbl);
        EXECUTE format(
            'CREATE POLICY tenant_isolation_%1$s ON %1$s USING (organization_id = NULLIF(current_setting(''app.current_org'', true), '''')::uuid)',
            tbl
        );
    END LOOP;
END $$;
