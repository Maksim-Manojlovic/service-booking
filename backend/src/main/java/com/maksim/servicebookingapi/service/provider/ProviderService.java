package com.maksim.servicebookingapi.service.provider;

import com.maksim.servicebookingapi.api.provider.dto.CreateProviderRequest;
import com.maksim.servicebookingapi.api.provider.dto.ProviderResponse;
import com.maksim.servicebookingapi.common.exception.ConflictException;
import com.maksim.servicebookingapi.common.exception.NotFoundException;
import com.maksim.servicebookingapi.persistence.entity.ProviderEntity;
import com.maksim.servicebookingapi.persistence.repository.ProviderRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProviderService {

    private final ProviderRepository providerRepository;
    private final PasswordEncoder passwordEncoder;

    // 🔹 PROŠIREN KONSTRUKTOR
    public ProviderService(
            ProviderRepository providerRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.providerRepository = providerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ProviderResponse create(CreateProviderRequest req) {
        if (providerRepository.existsByEmail(req.email())) {
            throw new ConflictException("Provider with this email already exists");
        }

        // 🔐 HASHOVANJE PASSWORD-A
        String hash = passwordEncoder.encode(req.password());

        ProviderEntity saved = providerRepository.save(
                new ProviderEntity(req.name(), req.email(), hash)
        );

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ProviderResponse getById(Long id) {
        ProviderEntity provider = providerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Provider not found"));
        return toResponse(provider);
    }

    @Transactional(readOnly = true)
    public List<ProviderResponse> list() {
        return providerRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ProviderResponse toResponse(ProviderEntity e) {
        return new ProviderResponse(
                e.getId(),
                e.getName(),
                e.getEmail()
        );
    }
}
