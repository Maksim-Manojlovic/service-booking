package com.maksim.servicebookingapi.service.slots;

import com.maksim.servicebookingapi.api.slots.dto.TimeSlotResponse;
import com.maksim.servicebookingapi.common.exception.BadRequestException;
import com.maksim.servicebookingapi.common.exception.NotFoundException;
import com.maksim.servicebookingapi.persistence.entity.BookingStatus;
import com.maksim.servicebookingapi.persistence.entity.ServiceEntity;
import com.maksim.servicebookingapi.persistence.repository.BookingRepository;
import com.maksim.servicebookingapi.persistence.repository.ProviderAvailabilityRepository;
import com.maksim.servicebookingapi.persistence.repository.ProviderRepository;
import com.maksim.servicebookingapi.persistence.repository.ServiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class FreeSlotsService {

    private final ProviderRepository providerRepository;
    private final ServiceRepository serviceRepository;
    private final ProviderAvailabilityRepository availabilityRepository;
    private final BookingRepository bookingRepository;

    public FreeSlotsService(ProviderRepository providerRepository,
                            ServiceRepository serviceRepository,
                            ProviderAvailabilityRepository availabilityRepository,
                            BookingRepository bookingRepository) {
        this.providerRepository = providerRepository;
        this.serviceRepository = serviceRepository;
        this.availabilityRepository = availabilityRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public List<TimeSlotResponse> getFreeSlots(Long providerId, Long serviceId, LocalDate date) {
        if (date == null) {
            throw new BadRequestException("date query param is required (YYYY-MM-DD)");
        }

        if (!providerRepository.existsById(providerId)) {
            throw new NotFoundException("Provider not found");
        }

        ServiceEntity service = serviceRepository.findByIdWithProvider(serviceId)
                .orElseThrow(() -> new NotFoundException("Service not found"));

        if (!service.getProvider().getId().equals(providerId)) {
            throw new NotFoundException("Service not found for this provider");
        }

        int durationMinutes = service.getDurationMinutes();

        var day = date.getDayOfWeek();
        var ranges = availabilityRepository.findAllByProviderIdAndDayOfWeekOrderByStartTimeAsc(providerId, day);
        if (ranges.isEmpty()) return List.of();

        var confirmed = bookingRepository.findAllByProviderIdAndBookingDateAndStatus(
                providerId, date, BookingStatus.CONFIRMED
        );

        List<TimeSlotResponse> free = new ArrayList<>();

        for (var r : ranges) {
            LocalTime cursor = r.getStartTime();
            LocalTime end = r.getEndTime();

            while (!cursor.plusMinutes(durationMinutes).isAfter(end)) {
                LocalTime slotStart = cursor;
                LocalTime slotEnd = slotStart.plusMinutes(durationMinutes);

                boolean overlapsAny = confirmed.stream().anyMatch(b ->
                        slotStart.isBefore(b.getEndTime()) &&
                                slotEnd.isAfter(b.getStartTime())
                );

                if (!overlapsAny) {
                    free.add(new TimeSlotResponse(slotStart, slotEnd));
                }

                cursor = slotEnd;
            }


        }

        return free;
    }
}
