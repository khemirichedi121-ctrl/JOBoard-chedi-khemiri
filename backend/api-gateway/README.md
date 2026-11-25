# API Gateway (atelier « Implémentation API Gateway »)

Point d'entrée unique des microservices JobBoard. Port **8080**, nom dans Eureka : **API-GATEWAY**.
Spring Boot 3.2.5 + Spring Cloud 2023.0.4 (mêmes versions que Candidat et Job).

## Les routes

| Dans la Gateway | Est transmis à | Service |
|---|---|---|
| `http://localhost:8080/candidat/candidates` | `/mic1/candidates` | Candidat (8081) |
| `http://localhost:8080/candidat/addresses`  | `/mic1/addresses`  | Candidat (8081) |
| `http://localhost:8080/job/jobs`            | `/api/jobs`        | Job (8082, nécessite MySQL) |
| `http://localhost:8080/job/categories`      | `/api/categories`  | Job (8082, nécessite MySQL) |

Le préfixe `/candidat` ou `/job` est retiré (`StripPrefix=1`), puis remplacé par le vrai préfixe du contrôleur (`PrefixPath`).

## Un profil Spring par méthode de l'atelier

On change de méthode **sans modifier le code** : il suffit de changer le profil actif.

| Profil | Atelier | Fichier |
|---|---|---|
| `static-java` | Partie 2, méthode 1 (classe Java, sans Eureka) | `config/StaticRoutesConfig.java` |
| `static-props` | Partie 2, méthode 2 (properties, sans Eureka) | `application-static-props.properties` |
| `dynamic-java` | Partie 3, méthode 1 (classe Java, `lb://`) | `config/DynamicRoutesConfig.java` |
| `dynamic-props` | Partie 3, méthode 2 (properties, `lb://`) — **défaut** | `application-dynamic-props.properties` |
| `random` | Partie 3, question 3 : Random pour `candidat` seulement | `config/LoadBalancerConfiguration.java` |

`random` s'ajoute à un profil dynamique : `dynamic-props,random` ou `dynamic-java,random`.

### Choisir le profil

- **IntelliJ** : *Run → Edit Configurations → GatewayApplication → Modify options → Active profiles*, puis saisir par exemple `static-props`.
- **Terminal** (depuis ce dossier) :
  ```bash
  ./mvnw spring-boot:run -Dspring-boot.run.profiles=static-props
  ./mvnw spring-boot:run -Dspring-boot.run.profiles=dynamic-props,random
  ```

Pour vérifier les routes chargées : http://localhost:8080/actuator/gateway/routes

## Ordre de démarrage

1. Serveur Eureka (8761).
2. Candidat (8081). Job (8082) seulement si MySQL (LAMPP) est lancé.
3. API Gateway (8080).

## Test 1 : configuration statique (profils `static-java` puis `static-props`)

1. Lancez la Gateway avec le profil.
2. Ouvrez http://localhost:8080/candidat/candidates : la liste des candidats s'affiche (venant de `:8081`).
3. Pour montrer qu'Eureka n'est pas utilisé, arrêtez le serveur Eureka : l'URL fonctionne toujours.
4. Inconvénient à constater : si Candidat change de port, la route ne marche plus.

## Test 2 : configuration dynamique (profils `dynamic-props` puis `dynamic-java`)

1. Eureka et Candidat démarrés, puis la Gateway : API-GATEWAY apparaît dans http://localhost:8761.
2. Ouvrez http://localhost:8080/candidat/candidates : cela fonctionne via `lb://candidat`.
3. Changez le port de Candidat (par exemple 8091) : la route continue de fonctionner sans rien modifier dans la Gateway.

## Test 3 : load balancer (2 instances de Candidat)

1. Lancez Candidat sur 8081, puis une deuxième instance :
   - IntelliJ : dupliquer la configuration `CandidatApplication`, cocher *Allow multiple instances*, ajouter l'option VM `-Dserver.port=8091`.
   - Terminal : `mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8091` dans le dossier de Candidat.
2. Dans Eureka, `CANDIDAT` doit montrer 2 instances.
3. Lancez la Gateway en `dynamic-props`, puis envoyez 6 requêtes :
   ```bash
   for i in 1 2 3 4 5 6; do curl -s -o /dev/null http://localhost:8080/candidat/candidates; done
   ```
4. Dans la console de la Gateway, cherchez les lignes `>>> GATEWAY route=CANDIDAT ...` : les ports 8081 et 8091 **alternent un par un** → algorithme **Round Robin** (question 2.b).
5. Relancez avec `dynamic-props,random` et refaites les 6 requêtes : l'ordre devient **irrégulier** (parfois la même instance deux fois de suite) → algorithme **Random** (question 3).

Les logs détaillés de l'atelier (question 2.a) sont déjà activés dans `application.properties`
(`logging.level.org.springframework.cloud.gateway=DEBUG` et `logging.level.reactor.netty.http.client=DEBUG`).
La ligne `>>> GATEWAY` vient d'un petit filtre ajouté pour que le choix de l'instance soit lisible (`filter/RoutingLogFilter.java`).

Les réponses rédigées aux questions du rendu sont dans **REPONSES.md**.
