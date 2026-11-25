package com.awd.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * PARTIE 3 - METHODE 1 : configuration DYNAMIQUE (Eureka) avec une classe Java.
 * Active avec le profil "dynamic-java".
 *
 * "lb://candidat" = le nom du service dans Eureka (spring.application.name).
 * La Gateway demande a Eureka la liste des instances, puis le LoadBalancer en choisit une.
 *
 * Acces :  http://localhost:8080/candidat/candidates
 *          http://localhost:8080/job/jobs
 */
@Configuration
@Profile("dynamic-java")
public class DynamicRoutesConfig {

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("CANDIDAT", r -> r.path("/candidat/**")
                        .filters(f -> f.stripPrefix(1).prefixPath("/mic1"))
                        .uri("lb://candidat"))
                .route("JOB", r -> r.path("/job/**")
                        .filters(f -> f.stripPrefix(1).prefixPath("/api"))
                        .uri("lb://job"))
                .build();
    }
}
