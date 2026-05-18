create table if not exists games
(
    id uuid primary key,
    status varchar(20) not null,
    current_turn varchar(10),
    winner varchar(10),
    created_at timestamptz not null,
    last_updated_at timestamptz not null,
    version bigint not null default 0
);
