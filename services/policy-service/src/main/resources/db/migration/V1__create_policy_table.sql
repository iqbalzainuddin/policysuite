CREATE TABLE policy (
    id UUID PRIMARY KEY,
    holder_name VARCHAR(200) NOT NULL,
    holder_email VARCHAR(200) NOT NULL,
    premium NUMERIC(19, 2) NOT NULL,
    premium_currency VARCHAR(3) NOT NULL,
    effective_from DATE NOT NULL,
    effective_to DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT check_policy_effective_period CHECK(effective_from <= effective_to),
    CONSTRAINT check_policy_premium_positive CHECK (premium > 0)
);

CREATE TABLE policy_coverage (
    id UUID PRIMARY KEY,
    policy_id UUID NOT NULL REFERENCES policy(id) ON DELETE CASCADE,
    peril VARCHAR(100) NOT NULL,
    coverage_limit NUMERIC(19, 2) NOT NULL,
    deductible NUMERIC(19, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT check_policy_coverage_limit_positive CHECK(coverage_limit > 0),
    CONSTRAINT check_policy_coverage_deductible_non_negative CHECK(deductible >= 0),
    CONSTRAINT check_policy_coverage_deductible_lte_limit CHECK(deductible <= coverage_limit)
);

CREATE INDEX idx_policy_coverage_policy_id ON policy_coverage(policy_id);