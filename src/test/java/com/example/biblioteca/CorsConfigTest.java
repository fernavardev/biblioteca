package com.example.biblioteca;

import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CorsConfigTest {

    @Test
    void debeConfigurarOrigenesYMetodosPermitidos() {
        CorsRegistry registry = mock(CorsRegistry.class);
        CorsRegistration registration = mock(CorsRegistration.class);

        when(registry.addMapping("/libros/**"))
                .thenReturn(registration);

        when(registration.allowedOrigins(
                "http://localhost:4200",
                "http://localhost:4000"))
                .thenReturn(registration);

        WebMvcConfigurer configurer =
                new CorsConfig().corsConfigurer();

        assertNotNull(configurer);

        configurer.addCorsMappings(registry);

        verify(registry).addMapping("/libros/**");

        verify(registration).allowedOrigins(
                "http://localhost:4200",
                "http://localhost:4000");

        verify(registration).allowedMethods(
                "GET", "POST", "PUT", "DELETE", "OPTIONS");
    }
}