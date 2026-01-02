create table if not exists bookings (
                                        id bigserial primary key,
                                        provider_id bigint not null,
                                        service_id bigint not null,

                                        booking_date date not null,
                                        start_time time not null,
                                        end_time time not null,

                                        customer_name varchar(120) not null,
    customer_email varchar(255),

    status varchar(20) not null,

    created_at timestamptz not null default now(),

    constraint fk_bookings_provider
    foreign key (provider_id) references providers(id) on delete cascade,

    constraint fk_bookings_service
    foreign key (service_id) references services(id) on delete cascade,

    constraint chk_booking_time_range
    check (start_time < end_time)
    );

create index if not exists idx_bookings_provider_date
    on bookings(provider_id, booking_date);

create index if not exists idx_bookings_provider_date_time
    on bookings(provider_id, booking_date, start_time, end_time);
