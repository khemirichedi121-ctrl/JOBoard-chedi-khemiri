package esprit.canditature.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI candidatureOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Candidature Microservice API")
                        .description("Microservice de gestion des candidatures avec Eureka, OpenFeign et Resilience4j")
                        .version("1.0.0"));
    }
}
