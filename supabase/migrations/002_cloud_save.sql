-- Cloud save. Run once in the Supabase dashboard: SQL Editor -> New query -> paste -> Run.
--
-- Players sign in through Supabase Auth, so auth.uid() is a verified identity. Every table below has
-- row level security: a player can only ever read and change their own rows.

create table if not exists public.puzzle_progress (
  user_id uuid not null default auth.uid() references auth.users (id) on delete cascade,
  level int not null check (level between 1 and 10000),
  points int check (points between -100 and 100),
  solved boolean not null default false,
  skipped boolean not null default false,
  primary key (user_id, level)
);

create table if not exists public.daily_activity (
  user_id uuid not null default auth.uid() references auth.users (id) on delete cascade,
  day date not null,
  points int not null default 0,
  played int not null default 0,
  daily_done boolean not null default false,
  primary key (user_id, day)
);

create table if not exists public.player_stats (
  user_id uuid primary key default auth.uid() references auth.users (id) on delete cascade,
  best_correct_run int not null default 0,
  daily_start date,
  -- Goes up on every "Reset progress", so a phone still holding older data cannot upload it again.
  reset_epoch int not null default 0
);

alter table public.puzzle_progress enable row level security;
alter table public.daily_activity enable row level security;
alter table public.player_stats enable row level security;

drop policy if exists own_rows on public.puzzle_progress;
drop policy if exists own_rows on public.daily_activity;
drop policy if exists own_rows on public.player_stats;
create policy own_rows on public.puzzle_progress for all to authenticated
  using (user_id = (select auth.uid())) with check (user_id = (select auth.uid()));
create policy own_rows on public.daily_activity for all to authenticated
  using (user_id = (select auth.uid())) with check (user_id = (select auth.uid()));
create policy own_rows on public.player_stats for all to authenticated
  using (user_id = (select auth.uid())) with check (user_id = (select auth.uid()));

revoke all on public.puzzle_progress, public.daily_activity, public.player_stats from anon;
grant select, insert, update, delete on public.puzzle_progress, public.daily_activity, public.player_stats to authenticated;

-- Merges the phone's progress into the cloud copy and returns the result.
create or replace function public.sync_progress(p jsonb)
returns jsonb
language plpgsql
security invoker set search_path = ''
as $$
declare
  me uuid := auth.uid();
  epoch int;
begin
  if me is null then
    raise exception 'sign in required';
  end if;
  insert into public.player_stats (user_id) values (me) on conflict (user_id) do nothing;
  -- Locking the row makes two phones syncing at once take turns.
  select reset_epoch into epoch from public.player_stats where user_id = me for update;

  -- A phone that has not seen the latest reset only receives; its old data is ignored.
  -- (-1 means it has never synced, as with a guest, so there is nothing stale about it.)
  if coalesce((p ->> 'resetEpoch')::int, -1) = -1 or (p ->> 'resetEpoch')::int >= epoch then
    insert into public.puzzle_progress as t (user_id, level, points, solved, skipped)
    select me, x.level, x.points, coalesce(x.solved, false), coalesce(x.skipped, false)
    from jsonb_to_recordset(coalesce(p -> 'puzzles', '[]')) as x(level int, points int, solved boolean, skipped boolean)
    on conflict (user_id, level) do update set
      points = coalesce(t.points, excluded.points), -- the first score saved wins
      solved = t.solved or excluded.solved,
      skipped = t.skipped or excluded.skipped;

    insert into public.daily_activity as t (user_id, day, points, played, daily_done)
    select me, x.day, coalesce(x.points, 0), coalesce(x.played, 0), coalesce(x.daily, false)
    from jsonb_to_recordset(coalesce(p -> 'days', '[]')) as x(day date, points int, played int, daily boolean)
    on conflict (user_id, day) do update set
      -- points can be negative, so the day with more plays carries the points
      points = case when excluded.played > t.played then excluded.points else t.points end,
      played = greatest(t.played, excluded.played),
      daily_done = t.daily_done or excluded.daily_done;

    update public.player_stats set
      best_correct_run = greatest(best_correct_run, coalesce((p ->> 'bestCorrectRun')::int, 0)),
      daily_start = least(daily_start, (p ->> 'dailyStart')::date) -- least() ignores nulls
    where user_id = me;
  end if;

  return (
    select jsonb_build_object(
      'resetEpoch', s.reset_epoch,
      'bestCorrectRun', s.best_correct_run,
      'dailyStart', s.daily_start,
      'puzzles', coalesce((
        select jsonb_agg(jsonb_build_object('level', level, 'points', points, 'solved', solved, 'skipped', skipped))
        from public.puzzle_progress where user_id = me), '[]'),
      'days', coalesce((
        select jsonb_agg(jsonb_build_object('day', day, 'points', points, 'played', played, 'daily', daily_done))
        from public.daily_activity where user_id = me), '[]'))
    from public.player_stats s where s.user_id = me);
end;
$$;

-- Erases the player's progress and returns the new reset number.
create or replace function public.reset_progress()
returns int
language plpgsql
security invoker set search_path = ''
as $$
declare
  me uuid := auth.uid();
  epoch int;
begin
  if me is null then
    raise exception 'sign in required';
  end if;
  delete from public.puzzle_progress where user_id = me;
  delete from public.daily_activity where user_id = me;
  insert into public.player_stats as s (user_id, reset_epoch) values (me, 1)
  on conflict (user_id) do update set reset_epoch = s.reset_epoch + 1, best_correct_run = 0, daily_start = null
  returning reset_epoch into epoch;
  return epoch;
end;
$$;

-- Deletes the signed-in player's account; their progress rows go with it.
create or replace function public.delete_account()
returns void
language plpgsql
security definer set search_path = ''
as $$
declare
  me uuid := auth.uid();
begin
  if me is null then
    raise exception 'sign in required';
  end if;
  delete from public.app_users where google_id in (
    select provider_id from auth.identities where user_id = me and provider = 'google');
  delete from auth.users where id = me;
end;
$$;

revoke all on function public.sync_progress(jsonb), public.reset_progress(), public.delete_account() from public, anon;
grant execute on function public.sync_progress(jsonb), public.reset_progress(), public.delete_account() to authenticated;

-- The old registration call trusted any Google id it was given. Supabase Auth replaces it.
drop function if exists public.register_user(text);
