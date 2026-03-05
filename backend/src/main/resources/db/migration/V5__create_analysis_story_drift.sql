CREATE TABLE IF NOT EXISTS analysis_story_drift (
  id uuid PRIMARY KEY,
  analysis_id uuid NOT NULL REFERENCES analyses(id) ON DELETE CASCADE,
  combo varchar(100) NOT NULL,
  story varchar(50) NOT NULL,
  drift_ratio numeric(10,6) NOT NULL,
  created_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_story_drift_analysis_id
  ON analysis_story_drift(analysis_id);