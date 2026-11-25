package com.awd.gateway.config;

import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * PARTIE 3 - question 3 : applique l'algorithme RANDOM uniquement au service "candidat".
 * Active avec le profil "random" (a combiner avec dynamic-props ou dynamic-java).
 *
 * Sans ce profil, tous les services utilisent l'algorithme par defaut : ROUND ROBIN.
 * Le service "job" reste en Round Robin meme avec le profil "random".
 */
@Configuration
@Profile("random")
@LoadBalancerClient(name = "candidat", configuration = RandomLoadBalancerConfig.class)
public class LoadBalancerConfiguration {
}
