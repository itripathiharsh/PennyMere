-- Website counts: how many visits and downloads the landing page gets each day, and from where.
--
-- Only totals are stored. No visitor id, IP address, cookie or device detail is kept.
-- `source` is a short label: the ?from= tag on a shared link (for example "whatsapp"), the site
-- the visitor came from, or "direct".
-- The page can only add to a total through record_site_event(); the public key cannot read the table.

create table if not exists public.site_counts (
  day    date    not null,
  event  text    not null check (event in ('visit', 'download')),
  source text    not null,
  total  integer not null default 0,
  primary key (day, event, source)
);

alter table public.site_counts enable row level security;
revoke all on public.site_counts from anon, authenticated;

create or replace function public.record_site_event(p_event text, p_source text)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
  v_day    date := (now() at time zone 'Asia/Kolkata')::date;
  v_source text := lower(trim(coalesce(p_source, '')));
begin
  if p_event is null or p_event not in ('visit', 'download') then
    raise exception 'invalid site event';
  end if;
  if v_source = '' then v_source := 'direct'; end if;
  if v_source !~ '^[a-z0-9._-]{1,40}$' then v_source := 'other'; end if;
  -- Made-up labels cannot grow the table without limit: after 100 in a day, new ones share "other".
  if not exists (select 1 from site_counts where day = v_day and source = v_source)
     and (select count(distinct source) from site_counts where day = v_day) >= 100 then
    v_source := 'other';
  end if;
  insert into site_counts (day, event, source, total) values (v_day, p_event, v_source, 1)
  on conflict (day, event, source) do update set total = site_counts.total + 1;
end;
$$;

revoke all on function public.record_site_event(text, text) from public;
grant execute on function public.record_site_event(text, text) to anon, authenticated;

-- For the owner: one row per day, newest first.
create or replace view public.growth_daily with (security_invoker = true) as
with app as (
  select day, count(*) as active_users,
         count(*) filter (where first_day) as new_users
  from (select day, day = min(day) over (partition by install_id) as first_day from public.app_opens) o
  group by day
), site as (
  select day, sum(total) filter (where event = 'visit') as visits,
         sum(total) filter (where event = 'download') as downloads
  from public.site_counts group by day
)
select coalesce(site.day, app.day) as day,
       coalesce(visits, 0) as website_visits, coalesce(downloads, 0) as website_downloads,
       coalesce(new_users, 0) as new_users, coalesce(active_users, 0) as active_users
from site full join app on app.day = site.day
order by 1 desc;

-- Which links and sites bring people, over the last 30 days.
create or replace view public.growth_sources with (security_invoker = true) as
select source,
       coalesce(sum(total) filter (where event = 'visit'), 0) as visits,
       coalesce(sum(total) filter (where event = 'download'), 0) as downloads
from public.site_counts
where day > (now() at time zone 'Asia/Kolkata')::date - 30
group by source
order by 3 desc, 2 desc;

-- Do people stay? Of those who first opened the app 7 or more days ago, how many opened it again after a week.
create or replace view public.growth_retention with (security_invoker = true) as
select count(*) as joined_7_days_ago_or_more,
       count(*) filter (where last_day >= first_day + 7) as still_using_after_a_week
from (select install_id, min(day) as first_day, max(day) as last_day from public.app_opens group by install_id) i
where first_day <= (now() at time zone 'Asia/Kolkata')::date - 7;

revoke all on public.growth_daily, public.growth_sources, public.growth_retention from anon, authenticated;
