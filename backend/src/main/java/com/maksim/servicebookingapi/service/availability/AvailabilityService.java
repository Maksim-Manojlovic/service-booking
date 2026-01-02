package com.maksim.servicebookingapi.service.availability;

import com.maksim.servicebookingapi.api.availability.dto.AvailabilityResponse;
import com.maksim.servicebookingapi.api.availability.dto.CreateAvailabilityRequest;
import com.maksim.servicebookingapi.common.exception.BadRequestException;
import com.maksim.servicebookingapi.common.exception.ConflictException;
import com.maksim.servicebookingapi.common.exception.NotFoundException;
import com.maksim.servicebookingapi.persistence.entity.ProviderAvailabilityEntity;
import com.maksim.servicebookingapi.persistence.entity.ProviderEntity;
import com.maksim.servicebookingapi.persistence.repository.ProviderAvailabilityRepository;
import com.maksim.servicebookingapi.persistence.repository.ProviderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Service
public class AvailabilityService {

    private final ProviderRepository providerRepository;
    private final ProviderAvailabilityRepository availabilityRepository;

    public AvailabilityService(ProviderRepository providerRepository,
                               ProviderAvailabilityRepository availabilityRepository) {
        this.providerRepository = providerRepository;
        this.availabilityRepository = availabilityRepository;
    }

    @Transactional
    public AvailabilityResponse create(Long providerId, CreateAvailabilityRequest req) {
        ProviderEntity provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new NotFoundException("Provider not found"));

        validateTimeRange(req.startTime(), req.endTime());

        // proveri overlap za isti dan
        List<ProviderAvailabilityEntity> sameDay = availabilityRepository
                .findAllByProviderIdAndDayOfWeekOrderByStartTimeAsc(providerId, req.dayOfWeek());

        for (ProviderAvailabilityEntity existing : sameDay) {
            if (overlaps(req.startTime(), req.endTime(), existing.getStartTime(), existing.getEndTime())) {
                throw new ConflictException("Availability overlaps existing time range");
            }
        }

        ProviderAvailabilityEntity saved = availabilityRepository.save(
                new ProviderAvailabilityEntity(provider, req.dayOfWeek(), req.startTime(), req.endTime())
        );

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AvailabilityResponse> list(Long providerId) {
        if (!providerRepository.existsById(providerId)) {
            throw new NotFoundException("Provider not found");
        }

        return availabilityRepository.findAllByProviderIdOrderByDayOfWeekAscStartTimeAsc(providerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private void validateTimeRange(LocalTime start, LocalTime end) {
        if (!start.isBefore(end)) {
            throw new BadRequestException("startTime must be before endTime");
        }
    }

    // overlap ako nije potpuno pre ili potpuno posle
    private boolean overlaps(LocalTime newStart, LocalTime newEnd, LocalTime existingStart, LocalTime existingEnd) {
        return newStart.isBefore(existingEnd) && newEnd.isAfter(existingStart);
    }

    private AvailabilityResponse toResponse(ProviderAvailabilityEntity e) {
        return new AvailabilityResponse(
                e.getId(),
                e.getProvider().getId(),
                e.getDayOfWeek(),
                e.getStartTime(),
                e.getEndTime()
        );
    }
}
