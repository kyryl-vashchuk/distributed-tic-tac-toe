create table if not exists game_sessions
(
    id uuid primary key,
    game_id uuid not null,
    player_cross_name varchar(100) not null,
    player_nought_name varchar(100) not null,
    current_turn varchar(20),
    status varchar(20) not null,
    game_status varchar(20) not null,
    winner varchar(20),
    board_cells varchar(9) not null,
    created_at timestamptz not null,
    last_updated_at timestamptz not null,
    version bigint not null default 0
);

create unique index if not exists idx_game_sessions_game_id
    on game_sessions(game_id);

create index if not exists idx_game_sessions_status
    on game_sessions(status);
