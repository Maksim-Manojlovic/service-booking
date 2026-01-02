package com.maksim.servicebookingapi.persistence.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "providers")
public class ProviderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    // 🔹 NOVO POLJE
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    // JPA zahteva prazan konstruktor
    public ProviderEntity() {}

    // Postojeći konstruktor (ako se i dalje koristi negde)
    public ProviderEntity(String name, String email) {
        this.name = name;
        this.email = email;
        this.createdAt = Instant.now();
    }

    // 🔹 NOVI KONSTRUKTOR ZA CREATE
    public ProviderEntity(String name, String email, String passwordHash) {
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.createdAt = Instant.now();
    }

    // GETTERI
    public Long getId() { return id; }

    public String getName() { return name; }

    public String getEmail() { return email; }

    public String getPasswordHash() { return passwordHash; }

    public Instant getCreatedAt() { return createdAt; }

    // SETTERI (namerno bez settera za passwordHash)
    public void setName(String name) { this.name = name; }

    public void setEmail(String email) { this.email = email; }
}
