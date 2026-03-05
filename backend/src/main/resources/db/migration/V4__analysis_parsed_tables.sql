create table if not exists analysis_settings (
  analysis_id uuid primary key references analyses(id) on delete cascade,
  hazard_level varchar(10) not null default 'DD2',
  soil_class varchar(4) not null default 'ZC',
  importance_factor numeric(4,2) not null default 1.00,
  system_type varchar(20) not null default 'DUAL',
  r_factor numeric(6,2) not null default 7.00,
  drift_limit numeric(6,4) not null default 0.0200,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists analysis_story_drifts (
  id uuid primary key,
  analysis_id uuid not null references analyses(id) on delete cascade,
  story varchar(32) not null,
  combo varchar(64) not null,
  drift_ratio numeric(10,6) not null
);
create index if not exists idx_story_drifts_analysis on analysis_story_drifts(analysis_id);

create table if not exists analysis_modal_mass (
  id uuid primary key,
  analysis_id uuid not null references analyses(id) on delete cascade,
  mode int not null,
  period_sec numeric(10,4) not null,
  ux numeric(10,6) not null,
  uy numeric(10,6) not null
);
create index if not exists idx_modal_mass_analysis on analysis_modal_mass(analysis_id);