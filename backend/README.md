# Service Booking API

A production-grade REST API for service booking with real-time slot management and race-condition-safe concurrent booking handling. Built with Spring Boot and PostgreSQL, this project demonstrates enterprise-level backend patterns for scheduling systems with strong data consistency guarantees.

### Description

This API provides a complete booking system where service providers can define their availability, services, and accept bookings from customers. The system automatically generates time slots based on provider availability and service duration, then manages bookings with database-level integrity constraints to prevent double-booking scenarios even under high concurrent load.
Key features include:

* Dynamic slot generation from provider working hours and service durations
* Real-time availability calculation that accounts for existing bookings
* Race condition prevention through PostgreSQL unique constraints and optimistic concurrency control
* JWT-based authentication for provider endpoints
* Database migrations managed with Flyway for version-controlled schema evolution
* Interactive API documentation via Swagger/OpenAPI

#### Interesting Techniques

* **Database-level concurrency control**: Uses PostgreSQL UNIQUE constraints on (provider_id, booking_date, start_time) to prevent double-booking at the database layer, catching DataIntegrityViolationException in the application layer
* **Transactional consistency**: Leverages Spring's @Transactional annotations to ensure ACID properties across booking operations
* **Optimistic locking pattern**: Check-then-act booking validation with database constraint as the ultimate arbiter
* **Time-based slot algorithm**: Generates sequential time slots by iterating through provider availability windows and service duration intervals
* **Testcontainers integration testing**: Spins up real PostgreSQL instances for integration tests, ensuring tests run against actual database behavior rather than mocks
* **Concurrent testing simulation**: Uses Java's ExecutorService and CountDownLatch to simulate real-world race conditions in tests
* **JWT stateless authentication**: Implements token-based auth with jjwt library for provider session management

### Technologies & Libraries

Spring Boot (3.x) - Application framework
Spring Data JPA - Database abstraction layer with Hibernate
Spring Security - Authentication and authorization framework
PostgreSQL - Primary relational database
Flyway - Database migration and version control
JJWT - Java JWT implementation for token generation and validation
SpringDoc OpenAPI - Automatic OpenAPI 3 documentation generation
Testcontainers - Docker-based integration testing with real database instances
JUnit 5 - Testing framework
Maven - Dependency management and build tool

### Technologies & Libraries

* **Spring Boot (3.x)** - Application framework
* **Spring Data JPA** - Database abstraction layer with Hibernate
* **Spring Security** - Authentication and authorization framework
* **PostgreSQL** - Primary relational database
* **Flyway** - Database migration and version control
* **JJWT** - Java JWT implementation for token generation and validation
* **SpringDoc OpenAPI** - Automatic OpenAPI 3 documentation generation
* **Testcontainers** - Docker-based integration testing with real database instances
* **JUnit 5** - Testing framework
* **Maven** - Dependency management and build tool

### Project Structure

```text
src/
├── main/
│   ├── java/com/maksim/servicebookingapi/
│   │   ├── api/
│   │   │   └── auth/
│   │   │   └── availability/
│   │   │   └── booking/
│   │   │   └── health/
│   │   │   └── provider/
│   │   │   └── service/
│   │   │   └── slots/
│   │   ├── common.excemption/
│   │   ├── config/
│   │   ├── persistence/
│   │   ├── dto/
│   │   ├── security/
│   │   └── service/
│   │       └── auth/
│   └── resources/
│       └── db/
│           └── migration/
└── test/
```

Notable Directories

* api/ - RESTful controllers organized by domain resource:

  * auth/ - Authentication endpoints for login and token management
  * availability/ - Provider availability CRUD operations
  * booking/ - Booking creation, cancellation, and retrieval endpoints
  * health/ - Health check endpoint for monitoring
  * provider/ - Provider registration and management
  * service/ - Service definition and configuration per provider
  * slots/ - Time slot generation and availability queries

* common/exception/ - Centralized exception handling with custom exception classes and global exception handlers for consistent error responses
* config/ - Application configuration including SecurityConfig.java (Spring Security filter chain) and SecurityBeansConfig.java (authentication beans)
* dto/ - Data Transfer Objects for request/response serialization across all API endpoints
* persistence/ - JPA entities, repositories, and database access layer organized by domain
* security/ - Security infrastructure with JwtAuthenticationFilter.java for request interception and JwtService.java for token operations
* service/auth/ - Business logic layer for authentication workflows and user management
* db/migration/ - Flyway SQL migration files (V1__create_providers.sql through V6__add_provider_password_hash.sql) for versioned schema management

### API Endpoints

The API is organized into several resource groups:

* Providers: POST /providers, GET /providers
* Services: POST /providers/{providerId}/services, GET /providers/{providerId}/services
* Availability: POST /providers/{providerId}/availability, GET /providers/{providerId}/availability
* Slots: GET /providers/{providerId}/services/{serviceId}/slots, GET /providers/{providerId}/services/{serviceId}/slots/free-slots?date=YYYY-MM-DD
* Bookings: POST /bookings, POST /bookings/{id}/cancel, GET /providers/{providerId}/bookings?date=YYYY-MM-DD
* Authentication: POST /auth/login, POST /auth/refresh

Full interactive documentation available at http://localhost:8080/swagger-ui/index.html when running locally.

### Architecture

The project follows a clean layered architecture with clear separation of concerns:

1. API Layer (api/) - REST controllers handling HTTP requests/responses
2. Service Layer (service/) - Business logic and orchestration
3. Persistence Layer (persistence/) - Data access with JPA entities and repositories
4. Security Layer (security/) - Authentication and authorization
5. Common Layer (common/exception/) - Cross-cutting concerns like exception handling

This structure enables independent testing of each layer and makes the codebase more maintainable as it scales.

### Race Condition Prevention

The system implements a multi-layered approach to prevent double-booking:

1. Application-layer validation: Checks for overlapping CONFIRMED bookings before attempting to create a new booking
2. Database constraint: UNIQUE (provider_id, booking_date, start_time) constraint acts as the final safety net
3. Exception handling: Catches DataIntegrityViolationException in common/exception/ handlers and returns 409 Conflict to the client

This design ensures that even under concurrent load with multiple simultaneous booking requests for the same slot, exactly one booking will succeed while others fail gracefully.

#### Concurrency Testing

The project includes dedicated integration tests that simulate real race conditions using multiple threads and CountDownLatch to synchronize parallel execution. These tests verify that:

* Two simultaneous booking requests for the same slot result in exactly one successful booking
* The database maintains consistency even under contention
* The API returns appropriate error responses for failed concurrent bookings

Tests run against real PostgreSQL instances via Testcontainers, ensuring production-like behavior.

#### Setup

#### Prerequisites

* Java 17 or higher
* PostgreSQL database
* Maven 3.6+

#### Database Configuration

Create a database:

```CREATE DATABASE service_booking;```

Configure in application.yml:

```
spring:
datasource:
url: jdbc:postgresql://localhost:5432/service_booking
username: postgres
password: postgres
```

### Running the Application

```
mvn spring-boot:run
```
The API will be available at http://localhost:8080

Flyway migrations execute automatically on startup, creating all necessary schema objects.

License: Not specified
Java Version: 17
Spring Boot Version: 3.x