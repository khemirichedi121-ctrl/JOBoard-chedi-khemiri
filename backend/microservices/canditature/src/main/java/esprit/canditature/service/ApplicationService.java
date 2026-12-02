package esprit.canditature.service;

import esprit.canditature.dto.*;
import esprit.canditature.entity.Application;
import esprit.canditature.exception.BadRequestException;
import esprit.canditature.exception.BusinessConflictException;
import esprit.canditature.exception.ResourceNotFoundException;
import esprit.canditature.exception.ServiceUnavailableException;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.feignClient.JobClientFallbackFactory;
import esprit.canditature.repository.ApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public ApplicationService(ApplicationRepository applicationRepository,
                              CandidatClient candidatClient,
                              JobClient jobClient) {
        this.applicationRepository = applicationRepository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> findAll(Long candidateId, Long jobId) {
        List<Application> applications;
        if (candidateId != null && jobId != null) {
            applications = applicationRepository.findByCandidateIdAndJobId(candidateId, jobId);
        } else if (candidateId != null) {
            applications = applicationRepository.findByCandidateId(candidateId);
        } else if (jobId != null) {
            applications = applicationRepository.findByJobId(jobId);
        } else {
            applications = applicationRepository.findAll();
        }
        return applications.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EnrichedApplicationResponse findByIdEnriched(Long id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidature introuvable avec l'id " + id));

        Candidate candidate = candidatClient.findById(application.getCandidateId());
        JobDto job = jobClient.findById(application.getJobId());

        return new EnrichedApplicationResponse(
                application.getId(),
                application.getMotivation(),
                application.getApplicationDate(),
                candidate,
                job
        );
    }

    @Transactional
    public ApplicationResponse create(ApplicationRequest request) {
        // Règle 5 : applicationDate ne peut pas être dans le futur
        LocalDate appDate = request.applicationDate() != null ? request.applicationDate() : LocalDate.now();
        if (appDate.isAfter(LocalDate.now())) {
            throw new BadRequestException("La date de candidature ne peut pas être dans le futur.");
        }

        // Règle 1 : le candidat doit exister (sinon 404 via Feign / ErrorDecoder)
        candidatClient.findById(request.candidateId());

        // Règle 2 : le job doit exister (sinon 404 via Feign / ErrorDecoder)
        JobDto job = jobClient.findById(request.jobId());
        if (JobClientFallbackFactory.FALLBACK_JOB_NAME.equals(job.name())) {
            throw new ServiceUnavailableException("Le microservice JOB est temporairement indisponible (Fallback Resilience4j).");
        }

        // Règle 3 : le job doit être disponible (available = true), sinon 409 Conflict
        if (!job.available()) {
            throw new BusinessConflictException("L'offre d'emploi " + request.jobId() + " n'est plus disponible.");
        }

        // Règle 4 : un candidat ne peut postuler qu'une seule fois au même job, sinon 409 Conflict
        if (applicationRepository.existsByCandidateIdAndJobId(request.candidateId(), request.jobId())) {
            throw new BusinessConflictException(
                    "Le candidat " + request.candidateId() + " a déjà postulé à l'offre " + request.jobId() + "."
            );
        }

        Application application = new Application(
                request.candidateId(),
                request.jobId(),
                request.motivation(),
                appDate
        );

        return toResponse(applicationRepository.save(application));
    }

    @Transactional
    public ApplicationResponse update(Long id, ApplicationUpdateRequest request) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidature introuvable avec l'id " + id));

        if (request.applicationDate() != null) {
            if (request.applicationDate().isAfter(LocalDate.now())) {
                throw new BadRequestException("La date de candidature ne peut pas être dans le futur.");
            }
            application.setApplicationDate(request.applicationDate());
        }

        application.setMotivation(request.motivation());
        return toResponse(applicationRepository.save(application));
    }

    @Transactional
    public void delete(Long id) {
        if (!applicationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Candidature introuvable avec l'id " + id);
        }
        applicationRepository.deleteById(id);
    }

    private ApplicationResponse toResponse(Application application) {
        return new ApplicationResponse(
                application.getId(),
                application.getCandidateId(),
                application.getJobId(),
                application.getMotivation(),
                application.getApplicationDate()
        );
    }
}
