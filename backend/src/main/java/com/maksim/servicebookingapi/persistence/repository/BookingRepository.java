package com.maksim.servicebookingapi.persistence.repository;

import com.maksim.servicebookingapi.persistence.entity.BookingEntity;
import com.maksim.servicebookingapi.persistence.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<BookingEntity, Long> {

    List<BookingEntity> findAllByProviderIdAndBookingDateAndStatus(Long providerId, LocalDate bookingDate, BookingStatus status);

    @Query("""
        select count(b) > 0 from BookingEntity b
        where b.provider.id = :providerId
          and b.bookingDate = :date
          and b.status = :status
          and (:start < b.endTime and :end > b.startTime)
    """)
    boolean existsOverlap(Long providerId, LocalDate date, LocalTime start, LocalTime end, BookingStatus status);
}
