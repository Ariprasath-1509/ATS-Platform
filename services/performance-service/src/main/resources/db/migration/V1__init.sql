CREATE TABLE goals (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    associate_id    UUID,
    client_id       UUID,
    owner_id        UUID NOT NULL,
    title           VARCHAR(255) NOT NULL,
    description     TEXT,
    progress        INT NOT NULL DEFAULT 0,
    quarter         VARCHAR(20) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    kpi_type        VARCHAR(100),
    weight          NUMERIC(5, 2),
    approved_at     TIMESTAMPTZ,
    approved_by_id  UUID,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_goals_organization_id ON goals (organization_id);

ALTER TABLE goals ENABLE ROW LEVEL SECURITY;
ALTER TABLE goals FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_goals ON goals
    USING (organization_id = NULLIF(current_setting('app.current_org', true), '')::uuid);

CREATE TABLE performance_reviews (
    id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id       UUID NOT NULL,
    associate_id          UUID NOT NULL,
    client_id             UUID,
    cycle                 VARCHAR(20) NOT NULL,
    status                VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    rating                NUMERIC(3, 1),
    peer_score            NUMERIC(3, 1),
    manager_score         NUMERIC(3, 1),
    client_nps            NUMERIC(5, 2),
    self_score            NUMERIC(3, 1),
    calibration_band      VARCHAR(50),
    pip_required          BOOLEAN NOT NULL DEFAULT FALSE,
    review_period_start   DATE,
    review_period_end     DATE,
    manager_sign_off_at   TIMESTAMPTZ,
    client_sign_off_at    TIMESTAMPTZ,
    signed_off_by_id      UUID,
    comments              TEXT,
    created_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at            TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_performance_reviews_organization_id ON performance_reviews (organization_id);

ALTER TABLE performance_reviews ENABLE ROW LEVEL SECURITY;
ALTER TABLE performance_reviews FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_performance_reviews ON performance_reviews
    USING (organization_id = NULLIF(current_setting('app.current_org', true), '')::uuid);

CREATE TABLE certifications (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    associate_id    UUID NOT NULL,
    name            VARCHAR(255) NOT NULL,
    issuer          VARCHAR(255),
    valid_until     DATE,
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_certifications_organization_id ON certifications (organization_id);

ALTER TABLE certifications ENABLE ROW LEVEL SECURITY;
ALTER TABLE certifications FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_certifications ON certifications
    USING (organization_id = NULLIF(current_setting('app.current_org', true), '')::uuid);

CREATE TABLE career_paths (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    associate_id    UUID NOT NULL,
    target_role     VARCHAR(255) NOT NULL,
    skill_gaps      TEXT,
    progress        INT NOT NULL DEFAULT 0,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_career_paths_organization_id ON career_paths (organization_id);

ALTER TABLE career_paths ENABLE ROW LEVEL SECURITY;
ALTER TABLE career_paths FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_career_paths ON career_paths
    USING (organization_id = NULLIF(current_setting('app.current_org', true), '')::uuid);

CREATE TABLE recognitions (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    giver_id        UUID NOT NULL,
    receiver_id     UUID NOT NULL,
    associate_id    UUID,
    message         TEXT NOT NULL,
    points          INT NOT NULL DEFAULT 10,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_recognitions_organization_id ON recognitions (organization_id);

ALTER TABLE recognitions ENABLE ROW LEVEL SECURITY;
ALTER TABLE recognitions FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_recognitions ON recognitions
    USING (organization_id = NULLIF(current_setting('app.current_org', true), '')::uuid);
