package com.maksim.servicebookingapi.persistence.repository;

import com.maksim.servicebookingapi.persistence.entity.ProviderAvailabilityEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;

public interface ProviderAvailabilityRepository extends JpaRepository<ProviderAvailabilityEntity, Long> {

    List<ProviderAvailabilityEntity> findAllByProviderIdOrderByDayOfWeekAscStartTimeAsc(Long providerId);

    List<ProviderAvailabilityEntity> findAllByProviderIdAndDayOfWeekOrderByStartTimeAsc(Long providerId, DayOfWeek dayOfWeek);
}
