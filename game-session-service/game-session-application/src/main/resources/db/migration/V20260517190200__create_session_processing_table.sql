create table if not exists session_processing
(
    id uuid primary key,
    session_id uuid not null unique references game_sessions(id),
    taken_for_processing boolean not null default false,
    taken_for_processing_at timestamptz,
    available_for_processing_at timestamptz,
    processing_attempts integer not null default 0,
    created_at timestamptz not null,
    last_updated_at timestamptz not null,
    version bigint not null default 0
);

create index if not exists idx_session_processing_available
    on session_processing(available_for_processing_at, session_id, taken_for_processing, taken_for_processing_at);
