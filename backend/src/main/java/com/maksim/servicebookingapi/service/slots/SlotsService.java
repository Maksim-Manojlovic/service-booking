package com.maksim.servicebookingapi.service.slots;

import com.maksim.servicebookingapi.api.slots.dto.TimeSlotResponse;
import com.maksim.servicebookingapi.common.exception.BadRequestException;
import com.maksim.servicebookingapi.common.exception.NotFoundException;
import com.maksim.servicebookingapi.persistence.entity.ServiceEntity;
import com.maksim.servicebookingapi.persistence.entity.ProviderAvailabilityEntity;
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
public class SlotsService {

    private final ProviderRepository providerRepository;
    private final ServiceRepository serviceRepository;
    private final ProviderAvailabilityRepository availabilityRepository;

    public SlotsService(ProviderRepository providerRepository,
                        ServiceRepository serviceRepository,
                        ProviderAvailabilityRepository availabilityRepository) {
        this.providerRepository = providerRepository;
        this.serviceRepository = serviceRepository;
        this.availabilityRepository = availabilityRepository;
    }

    @Transactional(readOnly = true)
    public List<TimeSlotResponse> getSlots(Long providerId, Long serviceId, LocalDate date) {
        if (date == null) {
            throw new BadRequestException("date query param is required (YYYY-MM-DD)");
        }

        if (!providerRepository.existsById(providerId)) {
            throw new NotFoundException("Provider not found");
        }

        ServiceEntity service = serviceRepository.findByIdWithProvider(serviceId)
                .orElseThrow(() -> new NotFoundException("Service not found"));


        // sigurnosno: service mora pripadati tom provideru
        if (!service.getProvider().getId().equals(providerId)) {
            throw new NotFoundException("Service not found for this provider");
        }

        Integer durationMinutes = service.getDurationMinutes();
        if (durationMinutes == null || durationMinutes <= 0) {
            throw new BadRequestException("Service durationMinutes must be > 0");
        }

        var day = date.getDayOfWeek();
        List<ProviderAvailabilityEntity> ranges =
                availabilityRepository.findAllByProviderIdAndDayOfWeekOrderByStartTimeAsc(providerId, day);

        // ako provider ne radi tog dana -> nema slotova
        if (ranges.isEmpty()) {
            return List.of();
        }

        List<TimeSlotResponse> slots = new ArrayList<>();

        for (ProviderAvailabilityEntity r : ranges) {
            LocalTime cursor = r.getStartTime();
            LocalTime end = r.getEndTime();

            while (!cursor.plusMinutes(durationMinutes).isAfter(end)) {
                LocalTime slotEnd = cursor.plusMinutes(durationMinutes);
                slots.add(new TimeSlotResponse(cursor, slotEnd));
                cursor = slotEnd; // sledeći slot odmah nakon prethodnog
            }
        }

        return slots;
    }
}
