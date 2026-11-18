-- Run once in the Supabase dashboard: SQL Editor -> New query -> paste -> Run.
--
-- One row per player: `id` is our own user id, `google_id` is Google's stable id for their account.
-- The app never touches the table directly. It calls register_user(), which finds the row for a
-- Google id or creates it and returns our id. Row level security stays on with no policies, so the
-- table itself cannot be read or written with the app's key.

create table if not exists public.app_users (
  id uuid primary key default gen_random_uuid(),
  google_id text not null unique,
  created_at timestamptz not null default now()
);

alter table public.app_users enable row level security;

create or replace function public.register_user(p_google_id text)
returns uuid
language plpgsql
security definer set search_path = ''
as $$
declare
  user_id uuid;
begin
  if p_google_id is null or length(p_google_id) = 0 then
    raise exception 'google id required';
  end if;
  insert into public.app_users (google_id) values (p_google_id)
    on conflict (google_id) do nothing;
  select id into user_id from public.app_users where google_id = p_google_id;
  return user_id;
end;
$$;

revoke all on function public.register_user(text) from public;
grant execute on function public.register_user(text) to anon, authenticated;
