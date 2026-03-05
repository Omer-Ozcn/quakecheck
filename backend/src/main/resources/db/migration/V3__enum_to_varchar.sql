-- 1) analyses.status: analysis_status -> varchar
alter table analyses
  alter column status type varchar(20)
  using status::text;

-- 2) findings.severity: severity -> varchar
alter table findings
  alter column severity type varchar(20)
  using severity::text;

-- (opsiyonel) DB enum type'larını artık kullanmayacaksak silebiliriz
-- drop type if exists analysis_status;
-- drop type if exists severity;