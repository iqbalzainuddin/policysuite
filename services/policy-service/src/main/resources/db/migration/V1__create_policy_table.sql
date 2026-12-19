CREATE TABLE policy (
    id UUID PRIMARY KEY,
    holder_name VARCHAR(200) NOT NULL,
    holder_email VARCHAR(200) NOT NULL,
    premium_amount NUMERIC(19, 2) NOT NULL,
    premium_currency VARCHAR(3) NOT NULL,
    effective_from DATE NOT NULL,
    effective_to DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT check_policy_effective_period CHECK(effective_from <= effective_to),
    CONSTRAINT check_policy_premium_positive CHECK (premium_amount > 0)
);

CREATE TABLE policy_coverage (
    id UUID PRIMARY KEY,
    policy_id UUID NOT NULL REFERENCES policy(id) ON DELETE CASCADE,
    peril VARCHAR(100) NOT NULL,
    limit_amount NUMERIC(19, 2) NOT NULL,
    deductible_amount NUMERIC(19, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT check_policy_coverage_limit_positive CHECK (limit_amount > 0),
    CONSTRAINT check_policy_coverage_deductible_non_negative CHECK (deductible_amount >= 0),
    CONSTRAINT check_policy_coverage_deductible_lte_limit CHECK (deductible_amount <= limit_amount)
);

CREATE INDEX idx_policy_coverage_policy_id ON policy_coverage(policy_id);