CREATE TABLE IF NOT EXISTS analysis_base_shear (
    id UUID PRIMARY KEY,
    analysis_id UUID NOT NULL REFERENCES analyses(id) ON DELETE CASCADE,
    load_case VARCHAR(20) NOT NULL,
    base_shear_kn NUMERIC(12,2) NOT NULL,
    scale_factor NUMERIC(12,4) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_analysis_base_shear_analysis_id
    ON analysis_base_shear (analysis_id);