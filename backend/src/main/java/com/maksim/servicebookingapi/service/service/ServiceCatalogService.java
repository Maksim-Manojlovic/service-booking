package com.maksim.servicebookingapi.service.service;

import com.maksim.servicebookingapi.api.service.dto.CreateServiceRequest;
import com.maksim.servicebookingapi.api.service.dto.ServiceResponse;
import com.maksim.servicebookingapi.common.exception.ConflictException;
import com.maksim.servicebookingapi.common.exception.NotFoundException;
import com.maksim.servicebookingapi.persistence.entity.ProviderEntity;
import com.maksim.servicebookingapi.persistence.entity.ServiceEntity;
import com.maksim.servicebookingapi.persistence.repository.ProviderRepository;
import com.maksim.servicebookingapi.persistence.repository.ServiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServiceCatalogService {

    private final ProviderRepository providerRepository;
    private final ServiceRepository serviceRepository;

    public ServiceCatalogService(ProviderRepository providerRepository, ServiceRepository serviceRepository) {
        this.providerRepository = providerRepository;
        this.serviceRepository = serviceRepository;
    }

    @Transactional
    public ServiceResponse createForProvider(Long providerId, CreateServiceRequest req) {
        ProviderEntity provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new NotFoundException("Provider not found"));

        if (serviceRepository.existsByProviderIdAndNameIgnoreCase(providerId, req.name())) {
            throw new ConflictException("Service with this name already exists for this provider");
        }

        ServiceEntity saved = serviceRepository.save(
                new ServiceEntity(provider, req.name(), req.durationMinutes(), req.price())
        );

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ServiceResponse> listForProvider(Long providerId) {
        // opcionalno: proveri da provider postoji, da ne vracas prazno za nepostojeci provider
        if (!providerRepository.existsById(providerId)) {
            throw new NotFoundException("Provider not found");
        }

        return serviceRepository.findAllByProviderId(providerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private ServiceResponse toResponse(ServiceEntity e) {
        return new ServiceResponse(
                e.getId(),
                e.getProvider().getId(),
                e.getName(),
                e.getDurationMinutes(),
                e.getPrice()
        );
    }
}
