ALTER TABLE findings
    ADD COLUMN IF NOT EXISTS tbdy_reference VARCHAR(50),
    ADD COLUMN IF NOT EXISTS formula_text TEXT,
    ADD COLUMN IF NOT EXISTS check_group VARCHAR(50),
    ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'FAIL';

ALTER TABLE analysis_settings
    ADD COLUMN IF NOT EXISTS equivalent_base_shear_x NUMERIC(12,2),
    ADD COLUMN IF NOT EXISTS equivalent_base_shear_y NUMERIC(12,2);