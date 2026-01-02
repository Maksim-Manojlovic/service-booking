create table if not exists providers (
                                         id bigserial primary key,
                                         name varchar(120) not null,
    email varchar(255) not null unique,
    created_at timestamptz not null default now()
    );
