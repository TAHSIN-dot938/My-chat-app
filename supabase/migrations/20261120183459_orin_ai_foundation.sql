create table public.orin_conversations (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  title text not null default 'New conversation' check (char_length(title) between 1 and 120),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (id, user_id)
);

create table public.orin_messages (
  id uuid primary key default gen_random_uuid(),
  conversation_id uuid not null,
  user_id uuid not null references auth.users(id) on delete cascade,
  role text not null check (role in ('user', 'assistant')),
  content text not null check (char_length(content) between 1 and 20000),
  created_at timestamptz not null default now(),
  constraint orin_messages_conversation_owner_fk
    foreign key (conversation_id, user_id)
    references public.orin_conversations(id, user_id)
    on delete cascade
);

create index orin_messages_conversation_created_idx
  on public.orin_messages (conversation_id, created_at);

create table public.orin_memories (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  memory_type text not null default 'preference'
    check (memory_type in ('preference', 'fact', 'goal', 'instruction')),
  content text not null check (char_length(content) between 1 and 2000),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create index orin_memories_user_updated_idx
  on public.orin_memories (user_id, updated_at desc);

alter table public.orin_conversations enable row level security;
alter table public.orin_messages enable row level security;
alter table public.orin_memories enable row level security;

create policy "Users manage their own ORIN conversations"
  on public.orin_conversations
  for all to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

create policy "Users read their own ORIN messages"
  on public.orin_messages
  for select to authenticated
  using ((select auth.uid()) = user_id);

create policy "Users add messages to their own ORIN conversations"
  on public.orin_messages
  for insert to authenticated
  with check (
    (select auth.uid()) = user_id
    and exists (
      select 1
      from public.orin_conversations c
      where c.id = conversation_id
        and c.user_id = (select auth.uid())
    )
  );

create policy "Users delete their own ORIN messages"
  on public.orin_messages
  for delete to authenticated
  using ((select auth.uid()) = user_id);

create policy "Users manage their own ORIN memories"
  on public.orin_memories
  for all to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

revoke all on public.orin_conversations, public.orin_messages, public.orin_memories from anon;
grant select, insert, update, delete on public.orin_conversations to authenticated;
grant select, insert, delete on public.orin_messages to authenticated;
grant select, insert, update, delete on public.orin_memories to authenticated;
