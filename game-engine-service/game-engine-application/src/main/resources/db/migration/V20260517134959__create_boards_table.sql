create table if not exists boards
(
    id              uuid primary key,
    game_id         uuid        not null references games (id),
    cells           varchar(9)  not null default '---------',
    created_at      timestamptz not null,
    last_updated_at timestamptz not null,
    version         bigint      not null default 0
);
