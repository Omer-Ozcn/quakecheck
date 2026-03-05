create extension if not exists pgcrypto;

create table if not exists projects (
  id uuid primary key default gen_random_uuid(),
  name varchar(200) not null,
  created_at timestamptz not null default now()
);

create type analysis_status as enum ('UPLOADED','PARSED','FAILED');

create table if not exists analyses (
  id uuid primary key default gen_random_uuid(),
  project_id uuid not null references projects(id) on delete cascade,
  status analysis_status not null,
  original_filename varchar(255) not null,
  storage_path varchar(500) not null,
  created_at timestamptz not null default now()
);

create type severity as enum ('CRITICAL','HIGH','MEDIUM','LOW','INFO');

create table if not exists findings (
  id uuid primary key default gen_random_uuid(),
  analysis_id uuid not null references analyses(id) on delete cascade,
  severity severity not null,
  code varchar(50) not null,
  title varchar(200) not null,
  recommendation text not null,
  evidence_json jsonb not null,
  created_at timestamptz not null default now()
);

create index if not exists idx_findings_analysis_id on findings(analysis_id);
create index if not exists idx_findings_evidence_json on findings using gin (evidence_json);

insert into projects(name)
select 'Demo Building Project'
where not exists (select 1 from projects);