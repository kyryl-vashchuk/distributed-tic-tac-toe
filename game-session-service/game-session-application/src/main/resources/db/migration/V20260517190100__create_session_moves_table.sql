create table if not exists session_moves
(
    id uuid primary key,
    session_id uuid not null references game_sessions(id),
    game_id uuid not null,
    move_number integer not null,
    player_name varchar(100) not null,
    cell varchar(20) not null,
    position integer not null,
    result_status varchar(20) not null,
    board_cells_before_move varchar(9) not null,
    board_cells_after_move varchar(9) not null,
    created_at timestamptz not null,
    last_updated_at timestamptz not null,
    version bigint not null default 0
);

create index if not exists idx_session_moves_session_id_created_at
    on session_moves(session_id, created_at);

create unique index if not exists idx_session_moves_session_id_move_number
    on session_moves(session_id, move_number);
