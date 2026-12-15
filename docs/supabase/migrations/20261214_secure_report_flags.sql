-- ALERTA EC: endurecimiento local de report_flags.
-- No se ejecuta automáticamente ni modifica el proyecto Supabase remoto.
-- Probar primero en un proyecto Supabase de staging.

alter table public.report_flags
  add column if not exists source_hash text;

create index if not exists report_flags_source_created_idx
  on public.report_flags (source_hash, created_at desc);

create unique index if not exists report_flags_one_per_source_report_idx
  on public.report_flags (report_id, source_hash)
  where source_hash is not null;

create or replace function public.alerta_ec_flag_source_hash()
returns text
language sql
stable
security definer
set search_path = public, pg_catalog
as $$
  -- Una sesión autenticada tiene un identificador verificable por Supabase Auth.
  -- Para anon no existe una identidad confiable en esta tabla: todos comparten
  -- un bucket conservador. El límite por IP debe vivir en Edge Function/WAF.
  select md5(coalesce(auth.uid()::text, 'anonymous'));
$$;

create or replace function public.alerta_ec_validate_report_flag()
returns trigger
language plpgsql
security definer
set search_path = public, pg_catalog
as $$
declare
  source text;
begin
  if new.created_at > now() + interval '5 minutes' then
    raise exception 'Fecha de denuncia no válida' using errcode = 'P0001';
  end if;

  source := public.alerta_ec_flag_source_hash();
  new.source_hash := source;

  -- Serializa el límite por origen para evitar que dos inserts simultáneos
  -- superen el contador antes de que cualquiera vea el commit del otro.
  perform pg_advisory_xact_lock(hashtext(source));

  if (
    select count(*)
    from public.report_flags
    where source_hash = source
      and created_at > now() - interval '10 minutes'
  ) >= 10 then
    raise exception 'Demasiadas denuncias en poco tiempo' using errcode = 'P0001';
  end if;

  return new;
end;
$$;

drop trigger if exists alerta_ec_validate_report_flag on public.report_flags;
create trigger alerta_ec_validate_report_flag
before insert on public.report_flags
for each row execute function public.alerta_ec_validate_report_flag();

-- Impide que el mecanismo heredado oculte reportes automáticamente por tres
-- flags anónimos. La moderación debe ser una decisión administrativa revisable.
drop trigger if exists alerta_ec_hide_flagged on public.report_flags;

-- No revocar EXECUTE a los roles que insertan: PostgreSQL puede comprobar ese
-- privilegio al invocar el trigger. En Supabase, no exponer estas funciones
-- como RPC público; el control de acceso debe quedar en la tabla/RLS y el trigger.

-- La unicidad evita que un mismo origen anónimo vote dos veces el mismo reporte.
-- La moderación definitiva debe ejecutarse desde un panel autenticado y revisarse
-- antes de convertir hidden=true en una decisión permanente.
