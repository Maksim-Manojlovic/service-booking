package com.maksim.servicebookingapi.persistence.repository;

import com.maksim.servicebookingapi.persistence.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ServiceRepository extends JpaRepository<ServiceEntity, Long> {

    List<ServiceEntity> findAllByProviderId(Long providerId);

    boolean existsByProviderIdAndNameIgnoreCase(Long providerId, String name);

    @Query("""
        select s from ServiceEntity s
        join fetch s.provider
        where s.id = :serviceId
    """)
    Optional<ServiceEntity> findByIdWithProvider(Long serviceId);
}
