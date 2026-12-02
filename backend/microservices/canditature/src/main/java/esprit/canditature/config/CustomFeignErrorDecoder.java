package esprit.canditature.config;

import esprit.canditature.exception.BadRequestException;
import esprit.canditature.exception.BusinessConflictException;
import esprit.canditature.exception.RemoteDecodeException;
import esprit.canditature.exception.RemoteNotFoundException;
import esprit.canditature.exception.ServiceUnavailableException;
import feign.Response;
import feign.codec.ErrorDecoder;

/**
 * Bonus: Custom Feign ErrorDecoder that translates remote HTTP error statuses
 * into domain-specific business exceptions.
 */
public class CustomFeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        return switch (response.status()) {
            case 400 -> new BadRequestException("Requête invalide vers le service distant (" + methodKey + ")");
            case 404 -> new RemoteNotFoundException("Ressource introuvable sur le service distant (" + methodKey + ")");
            case 409 -> new BusinessConflictException("Conflit métier sur le service distant (" + methodKey + ")");
            case 502 -> new RemoteDecodeException("Réponse invalide (502) du service distant (" + methodKey + ")");
            case 503 -> new ServiceUnavailableException("Service distant indisponible (" + methodKey + ")");
            default -> defaultDecoder.decode(methodKey, response);
        };
    }
}
