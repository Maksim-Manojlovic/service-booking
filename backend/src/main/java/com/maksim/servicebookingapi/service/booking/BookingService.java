package com.maksim.servicebookingapi.service.booking;

import com.maksim.servicebookingapi.api.booking.dto.BookingResponse;
import com.maksim.servicebookingapi.api.booking.dto.CreateBookingRequest;
import com.maksim.servicebookingapi.common.exception.ConflictException;
import com.maksim.servicebookingapi.common.exception.NotFoundException;
import com.maksim.servicebookingapi.persistence.entity.BookingEntity;
import com.maksim.servicebookingapi.persistence.entity.BookingStatus;
import com.maksim.servicebookingapi.persistence.entity.ProviderEntity;
import com.maksim.servicebookingapi.persistence.entity.ServiceEntity;
import com.maksim.servicebookingapi.persistence.repository.BookingRepository;
import com.maksim.servicebookingapi.persistence.repository.ProviderAvailabilityRepository;
import com.maksim.servicebookingapi.persistence.repository.ProviderRepository;
import com.maksim.servicebookingapi.persistence.repository.ServiceRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class BookingService {

    private final ProviderRepository providerRepository;
    private final ServiceRepository serviceRepository;
    private final ProviderAvailabilityRepository availabilityRepository;
    private final BookingRepository bookingRepository;

    public BookingService(
            ProviderRepository providerRepository,
            ServiceRepository serviceRepository,
            ProviderAvailabilityRepository availabilityRepository,
            BookingRepository bookingRepository
    ) {
        this.providerRepository = providerRepository;
        this.serviceRepository = serviceRepository;
        this.availabilityRepository = availabilityRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public BookingResponse create(CreateBookingRequest req) {
        ProviderEntity provider = providerRepository.findById(req.providerId())
                .orElseThrow(() -> new NotFoundException("Provider not found"));

        ServiceEntity service = serviceRepository.findByIdWithProvider(req.serviceId())
                .orElseThrow(() -> new NotFoundException("Service not found"));

        if (!service.getProvider().getId().equals(provider.getId())) {
            throw new NotFoundException("Service not found for this provider");
        }

        LocalTime endTime = req.startTime().plusMinutes(service.getDurationMinutes());

        // 1) mora biti u okviru availability-ja tog dana
        var day = req.date().getDayOfWeek();
        var ranges = availabilityRepository.findAllByProviderIdAndDayOfWeekOrderByStartTimeAsc(provider.getId(), day);

        boolean fits = ranges.stream().anyMatch(r ->
                !req.startTime().isBefore(r.getStartTime()) && !endTime.isAfter(r.getEndTime())
        );

        if (!fits) {
            throw new ConflictException("Requested time is outside provider availability");
        }

        // 2) ne sme overlap sa postojecim CONFIRMED bookingom (nice-to-have check)
        boolean overlap = bookingRepository.existsOverlap(
                provider.getId(),
                req.date(),
                req.startTime(),
                endTime,
                BookingStatus.CONFIRMED
        );
        if (overlap) {
            throw new ConflictException("Time slot is already booked");
        }

        // 3) DB je finalna zastita (race condition): UNIQUE constraint ce baciti exception
        try {
            BookingEntity saved = bookingRepository.save(
                    new BookingEntity(
                            provider,
                            service,
                            req.date(),
                            req.startTime(),
                            endTime,
                            req.customerName(),
                            req.customerEmail()
                    )
            );
            return toResponse(saved);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Time slot is already booked");
        }
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> listForProviderAndDate(Long providerId, LocalDate date) {
        if (!providerRepository.existsById(providerId)) {
            throw new NotFoundException("Provider not found");
        }

        return bookingRepository
                .findAllByProviderIdAndBookingDateAndStatus(providerId, date, BookingStatus.CONFIRMED)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public BookingResponse cancel(Long bookingId) {
        BookingEntity booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found"));

        booking.cancel();
        return toResponse(booking);
    }

    private BookingResponse toResponse(BookingEntity b) {
        return new BookingResponse(
                b.getId(),
                b.getProvider().getId(),
                b.getService().getId(),
                b.getBookingDate(),
                b.getStartTime(),
                b.getEndTime(),
                b.getStatus(),
                b.getCustomerName(),
                b.getCustomerEmail()
        );
    }
}
