-- PlayerBox: initial admin authorization and media catalog
create table if not exists public.admin_members (
    email text primary key,
    role text not null default 'admin' check (role in ('owner', 'admin')),
    active boolean not null default true,
    created_at timestamptz not null default now(),
    constraint admin_members_email_lowercase check (email = lower(email))
);

alter table public.admin_members enable row level security;

drop policy if exists "Admins can read their own membership" on public.admin_members;
create policy "Admins can read their own membership"
on public.admin_members
for select
to authenticated
using (email = lower((select auth.jwt() ->> 'email')));

create or replace function public.is_playerbox_admin()
returns boolean
language sql
stable
security invoker
set search_path = ''
as $$
    select exists (
        select 1
        from public.admin_members
        where email = lower((select auth.jwt() ->> 'email'))
          and active = true
    );
$$;

revoke all on function public.is_playerbox_admin() from public;
grant execute on function public.is_playerbox_admin() to anon, authenticated;

create table if not exists public.media_items (
    id uuid primary key default gen_random_uuid(),
    media_type text not null check (media_type in ('movie', 'series', 'live')),
    title text not null,
    synopsis text not null default '',
    poster_url text,
    stream_url text,
    published boolean not null default false,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index if not exists media_items_type_published_idx
on public.media_items (media_type, published);

alter table public.media_items enable row level security;

drop policy if exists "Public can read published media" on public.media_items;
create policy "Public can read published media"
on public.media_items
for select
to anon, authenticated
using (published = true or (select public.is_playerbox_admin()));

drop policy if exists "Admins can insert media" on public.media_items;
create policy "Admins can insert media"
on public.media_items
for insert
to authenticated
with check ((select public.is_playerbox_admin()));

drop policy if exists "Admins can update media" on public.media_items;
create policy "Admins can update media"
on public.media_items
for update
to authenticated
using ((select public.is_playerbox_admin()))
with check ((select public.is_playerbox_admin()));

drop policy if exists "Admins can delete media" on public.media_items;
create policy "Admins can delete media"
on public.media_items
for delete
to authenticated
using ((select public.is_playerbox_admin()));

insert into public.admin_members (email, role, active)
values ('leonardomaluco1285@gmail.com', 'owner', true)
on conflict (email) do update
set role = excluded.role, active = excluded.active;
