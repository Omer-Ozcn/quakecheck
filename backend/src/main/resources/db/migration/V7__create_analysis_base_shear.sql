create table if not exists analysis_base_shear (
  id uuid primary key,
  analysis_id uuid not null references analyses(id) on delete cascade,
  load_case varchar(50) not null,
  base_shear_kn numeric(18,6) not null,
  scale_factor numeric(18,6) not null
);

create index if not exists idx_abs_analysis_id on analysis_base_shear(analysis_id);