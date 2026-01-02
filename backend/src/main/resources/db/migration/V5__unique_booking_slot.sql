ALTER TABLE bookings
    ADD CONSTRAINT uk_booking_provider_date_start
        UNIQUE (provider_id, booking_date, start_time);
