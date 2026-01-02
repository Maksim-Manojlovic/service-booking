create table if not exists services (
                                        id bigserial primary key,
                                        provider_id bigint not null,
                                        name varchar(120) not null,
    duration_minutes int not null,
    price numeric(10,2),
    created_at timestamptz not null default now(),

    constraint fk_services_provider
    foreign key (provider_id)
    references providers(id)
    on delete cascade
    );

create index if not exists idx_services_provider_id on services(provider_id);
