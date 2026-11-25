# Rendu : réponses aux questions de la Partie 3 (2.b et 3)

## Question 2.b : quel algorithme de load balancing est utilisé ?

Par défaut, Spring Cloud LoadBalancer utilise l'algorithme **Round Robin**
(classe `RoundRobinLoadBalancer`).

Comment le constater dans la console de la Gateway (profil `dynamic-props`, 2 instances de Candidat
sur 8081 et 8091) : les requêtes successives vont **alternativement** vers chaque instance,
dans un ordre régulier :

```
>>> GATEWAY route=CANDIDAT  GET /candidat/candidates  ->  http://172.16.128.17:8081/mic1/candidates
>>> GATEWAY route=CANDIDAT  GET /candidat/candidates  ->  http://172.16.128.17:8091/mic1/candidates
>>> GATEWAY route=CANDIDAT  GET /candidat/candidates  ->  http://172.16.128.17:8081/mic1/candidates
>>> GATEWAY route=CANDIDAT  GET /candidat/candidates  ->  http://172.16.128.17:8091/mic1/candidates
```
(exemple : à remplacer par votre propre capture de console.)

Principe : chaque requête est envoyée à l'instance suivante de la liste fournie par Eureka,
en revenant à la première après la dernière.

## Question 3 : autres types de load balancing, et test de Random pour `candidat` seulement

Algorithmes existants :

- **Round Robin** : instances à tour de rôle (défaut de Spring Cloud LoadBalancer).
- **Random** : instance choisie au hasard (`RandomLoadBalancer`).
- Variantes obtenues en changeant la liste d'instances (`ServiceInstanceListSupplier`) :
  préférence de zone, instances « en bonne santé » (health-check), session collante (sticky session),
  instances pondérées (weighted).
- Ancienne génération (Netflix Ribbon, abandonnée) : `RoundRobinRule`, `RandomRule`,
  `WeightedResponseTimeRule`, `BestAvailableRule`, `ZoneAvoidanceRule`, `RetryRule`.

Configuration pour appliquer **Random uniquement à `candidat`** (déjà dans le projet, profil `random`) :

```java
// config/RandomLoadBalancerConfig.java  (SANS @Configuration)
public class RandomLoadBalancerConfig {
    @Bean
    ReactorLoadBalancer<ServiceInstance> randomLoadBalancer(Environment environment,
                                                            LoadBalancerClientFactory factory) {
        String name = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);
        return new RandomLoadBalancer(factory.getLazyProvider(name, ServiceInstanceListSupplier.class), name);
    }
}

// config/LoadBalancerConfiguration.java
@Configuration
@LoadBalancerClient(name = "candidat", configuration = RandomLoadBalancerConfig.class)
public class LoadBalancerConfiguration { }
```

- `name = "candidat"` limite la configuration à ce service : `job` reste en Round Robin.
- La classe de configuration ne doit pas porter `@Configuration`, sinon le scan de l'application
  l'appliquerait à tous les services.

Test : lancer la Gateway avec les profils `dynamic-props,random`, envoyer plusieurs requêtes vers
`http://localhost:8080/candidat/candidates` : l'ordre des instances dans les lignes `>>> GATEWAY`
n'est plus régulier.
