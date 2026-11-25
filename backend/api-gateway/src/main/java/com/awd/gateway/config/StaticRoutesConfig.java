package com.awd.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * PARTIE 2 - METHODE 1 : configuration STATIQUE avec une classe Java.
 * Active avec le profil "static-java".
 *
 * La Gateway pointe directement vers l'adresse du microservice (sans Eureka) :
 * si le port change, il faut modifier ce code.
 *
 * Acces :  http://localhost:8080/candidat/candidates  ->  http://localhost:8081/mic1/candidates
 *          http://localhost:8080/job/jobs             ->  http://localhost:8082/api/jobs
 */
@Configuration
@Profile("static-java")
public class StaticRoutesConfig {

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("CANDIDAT", r -> r.path("/candidat/**")
                        .filters(f -> f.stripPrefix(1).prefixPath("/mic1"))
                        .uri("http://localhost:8081"))
                .route("JOB", r -> r.path("/job/**")
                        .filters(f -> f.stripPrefix(1).prefixPath("/api"))
                        .uri("http://localhost:8082"))
                .build();
    }
}
