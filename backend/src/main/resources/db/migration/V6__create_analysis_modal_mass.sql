CREATE TABLE IF NOT EXISTS analysis_modal_mass (
  id uuid PRIMARY KEY,
  analysis_id uuid NOT NULL REFERENCES analyses(id) ON DELETE CASCADE,
  sum_ux numeric(10,4) NOT NULL,
  sum_uy numeric(10,4) NOT NULL,
  target numeric(10,4) NOT NULL,
  created_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_modal_mass_analysis_id
  ON analysis_modal_mass(analysis_id);