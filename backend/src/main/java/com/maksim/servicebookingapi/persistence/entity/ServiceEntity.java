package com.maksim.servicebookingapi.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "services")
public class ServiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // vise usluga pripada jednom provider-u
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id", nullable = false)
    private ProviderEntity provider;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public ServiceEntity() {}

    public ServiceEntity(ProviderEntity provider, String name, Integer durationMinutes, BigDecimal price) {
        this.provider = provider;
        this.name = name;
        this.durationMinutes = durationMinutes;
        this.price = price;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public ProviderEntity getProvider() { return provider; }
    public String getName() { return name; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public BigDecimal getPrice() { return price; }
    public Instant getCreatedAt() { return createdAt; }

    public void setProvider(ProviderEntity provider) { this.provider = provider; }
    public void setName(String name) { this.name = name; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
    public void setPrice(BigDecimal price) { this.price = price; }
}
