CREATE TABLE IF NOT EXISTS analysis_torsion (
    id UUID PRIMARY KEY,
    analysis_id UUID NOT NULL REFERENCES analyses(id) ON DELETE CASCADE,
    story VARCHAR(50) NOT NULL,
    direction VARCHAR(10) NOT NULL,
    delta_max NUMERIC(12,6) NOT NULL,
    delta_avg NUMERIC(12,6) NOT NULL,
    eta_bi NUMERIC(12,6) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_analysis_torsion_analysis_id
    ON analysis_torsion (analysis_id);