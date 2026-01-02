package com.maksim.servicebookingapi;

import com.maksim.servicebookingapi.api.booking.dto.CreateBookingRequest;
import com.maksim.servicebookingapi.api.provider.dto.CreateProviderRequest;
import com.maksim.servicebookingapi.common.exception.ConflictException;
import com.maksim.servicebookingapi.persistence.entity.BookingStatus;
import com.maksim.servicebookingapi.persistence.entity.ProviderAvailabilityEntity;
import com.maksim.servicebookingapi.persistence.entity.ProviderEntity;
import com.maksim.servicebookingapi.persistence.entity.ServiceEntity;
import com.maksim.servicebookingapi.persistence.repository.BookingRepository;
import com.maksim.servicebookingapi.persistence.repository.ProviderAvailabilityRepository;
import com.maksim.servicebookingapi.persistence.repository.ProviderRepository;
import com.maksim.servicebookingapi.persistence.repository.ServiceRepository;
import com.maksim.servicebookingapi.service.booking.BookingService;
import com.maksim.servicebookingapi.service.provider.ProviderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@Testcontainers
@SpringBootTest
class BookingConcurrencyTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.enabled", () -> "true");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
    }

    @Autowired BookingService bookingService;

    @Autowired BookingRepository bookingRepository;
    @Autowired ProviderRepository providerRepository;
    @Autowired ServiceRepository serviceRepository;
    @Autowired ProviderAvailabilityRepository availabilityRepository;

    @Autowired ProviderService providerService;

    private Long providerId;
    private Long serviceId;

    @BeforeEach
    void seed() {
        // clean (redosled zbog FK)
        bookingRepository.deleteAll();
        availabilityRepository.deleteAll();
        serviceRepository.deleteAll();
        providerRepository.deleteAll();

        // ✅ create provider via service (sets password_hash)
        var createdProvider = providerService.create(
                new CreateProviderRequest("Race Provider", "race@provider.com", "StrongPassword123")
        );
        providerId = createdProvider.id();

        ProviderEntity provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new IllegalStateException("Seed provider missing"));

        ServiceEntity service = serviceRepository.save(
                new ServiceEntity(provider, "Math 60min", 60, new BigDecimal("25.00"))
        );
        serviceId = service.getId();

        // 2025-01-06 je Monday, availability mora da pokrije 10:00-11:00
        availabilityRepository.save(
                new ProviderAvailabilityEntity(
                        provider,
                        DayOfWeek.MONDAY,
                        LocalTime.of(9, 0),
                        LocalTime.of(17, 0)
                )
        );
    }

    @Test
    void onlyOneBookingShouldSucceedForSameSlot() throws Exception {
        CreateBookingRequest request = new CreateBookingRequest(
                providerId,
                serviceId,
                LocalDate.of(2025, 1, 6),
                LocalTime.of(10, 0),
                "John",
                "john@test.com"
        );

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startGate = new CountDownLatch(1);

        Callable<Boolean> task = () -> {
            startGate.await();
            try {
                bookingService.create(request);
                return true;
            } catch (ConflictException e) {
                return false;
            }
        };

        Future<Boolean> f1 = executor.submit(task);
        Future<Boolean> f2 = executor.submit(task);

        startGate.countDown();

        boolean r1 = f1.get(10, TimeUnit.SECONDS);
        boolean r2 = f2.get(10, TimeUnit.SECONDS);

        executor.shutdown();

        assertThat(List.of(r1, r2)).containsExactlyInAnyOrder(true, false);

        long confirmedCount = bookingRepository.findAll().stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED)
                .count();

        assertThat(confirmedCount).isEqualTo(1);
    }
}
