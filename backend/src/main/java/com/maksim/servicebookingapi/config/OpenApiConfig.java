package com.maksim.servicebookingapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI serviceBookingOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Service Booking API")
                        .description("API for providers, services, availability, slots and bookings")
                        .version("1.0"));
    }
}
