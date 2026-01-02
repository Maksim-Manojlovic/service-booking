create table if not exists provider_availability (
                                                     id bigserial primary key,
                                                     provider_id bigint not null,
                                                     day_of_week varchar(10) not null,
    start_time time not null,
    end_time time not null,
    created_at timestamptz not null default now(),

    constraint fk_availability_provider
    foreign key (provider_id)
    references providers(id)
    on delete cascade,

    constraint chk_time_range
    check (start_time < end_time),

    constraint uq_availability_unique
    unique (provider_id, day_of_week, start_time, end_time)
    );

create index if not exists idx_availability_provider_day
    on provider_availability(provider_id, day_of_week);
