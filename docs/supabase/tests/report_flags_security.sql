-- Pruebas de regresión para ejecutar SOLO en un proyecto Supabase de staging.
-- Este archivo no se ejecuta desde Gradle ni desde ALERTA EC.
-- La primera aserción comprueba que la migración no dependa de cabeceras del cliente.

do $$
declare
  body text;
begin
  select pg_get_functiondef(p.oid)
    into body
    from pg_proc p
    join pg_namespace n on n.oid = p.pronamespace
   where n.nspname = 'public'
     and p.proname = 'alerta_ec_flag_source_hash'
   limit 1;
  if body is null then raise exception 'Falta alerta_ec_flag_source_hash'; end if;
  if body ilike '%request.headers%' or body ilike '%x-forwarded-for%' then
    raise exception 'La huella depende de cabeceras controladas por cliente';
  end if;
end $$;

do $$
begin
  if to_regclass('public.report_flags') is null then raise exception 'Falta report_flags'; end if;
  if not exists (
    select 1 from pg_trigger
    where tgrelid = 'public.report_flags'::regclass
      and tgname = 'alerta_ec_validate_report_flag'
      and not tgisinternal
  ) then raise exception 'Falta trigger de validación'; end if;
  if not exists (
    select 1 from pg_indexes
    where schemaname = 'public'
      and tablename = 'report_flags'
      and indexname = 'report_flags_one_per_source_report_idx'
  ) then raise exception 'Falta índice de unicidad'; end if;
  if exists (
    select 1 from pg_trigger
    where tgrelid = 'public.report_flags'::regclass
      and tgname = 'alerta_ec_hide_flagged'
      and not tgisinternal
  ) then raise exception 'Sigue activo el ocultamiento automático'; end if;
end $$;

-- Revisión manual obligatoria en staging:
-- 1. Insertar dos flags autenticados con el mismo report_id y usuario: el segundo debe fallar.
-- 2. Intentar diez inserciones dentro de diez minutos: la siguiente debe fallar.
-- 3. Intentar created_at > now()+5 minutes: debe fallar.
-- 4. Confirmar que un flag no cambia community_reports.hidden.
-- 5. Confirmar que solo un panel administrativo autenticado puede moderar.
-- 6. Rollback controlado: restaurar backup, eliminar índices/columna/trigger añadidos
--    y restaurar la función/triggers previos; nunca improvisar un rollback en producción.
