package esprit.canditature.feignClient;

import esprit.canditature.dto.JobDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "JOB", fallbackFactory = JobClientFallbackFactory.class)
public interface JobClient {

    @GetMapping("/api/jobs/{id}")
    JobDto findById(@PathVariable("id") Long id);
}
