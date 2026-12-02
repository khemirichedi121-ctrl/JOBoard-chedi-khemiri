package esprit.canditature.feignClient;

import esprit.canditature.dto.JobDto;
import esprit.canditature.exception.RemoteDecodeException;
import esprit.canditature.exception.RemoteNotFoundException;
import feign.FeignException;
import feign.codec.DecodeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * Bonus: Resilience4j FallbackFactory for JobClient when JOB service is unavailable.
 * Preserves 404 (NotFound) and 502 (DecodeException) errors without masking them.
 */
@Component
public class JobClientFallbackFactory implements FallbackFactory<JobClient> {

    private static final Logger log = LoggerFactory.getLogger(JobClientFallbackFactory.class);
    public static final String FALLBACK_JOB_NAME = "Service Job indisponible (Fallback)";

    @Override
    public JobClient create(Throwable cause) {
        return id -> {
            if (cause instanceof RemoteNotFoundException ex) {
                throw ex;
            }
            if (cause instanceof FeignException.NotFound ex) {
                throw ex;
            }
            if (cause instanceof RemoteDecodeException ex) {
                throw ex;
            }
            if (cause instanceof DecodeException ex) {
                throw ex;
            }

            log.warn("Fallback Resilience4j déclenché pour JOB id={} : {}", id, cause.getMessage());
            return new JobDto(
                    id,
                    FALLBACK_JOB_NAME,
                    "Fallback Resilience4j : le microservice JOB est temporairement indisponible.",
                    false,
                    null
            );
        };
    }
}
