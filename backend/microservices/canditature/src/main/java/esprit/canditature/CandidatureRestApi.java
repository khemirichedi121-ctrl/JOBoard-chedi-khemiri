package esprit.canditature;

import esprit.canditature.dto.*;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/mic3/candidature")
@Tag(name = "Candidature", description = "Gestion des candidatures avec OpenFeign, Eureka et Resilience4j")
public class CandidatureRestApi {

    private final ApplicationService applicationService;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureRestApi(ApplicationService applicationService,
                              CandidatClient candidatClient,
                              JobClient jobClient) {
        this.applicationService = applicationService;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    @GetMapping("/hello")
    @Operation(summary = "Endpoint de test simple")
    public String sayHello() {
        return "Hello Im microservice 3!";
    }

    @GetMapping("/candidat/{id}")
    @Operation(summary = "Démonstration guidée : récupérer un candidat par son id via OpenFeign")
    @ApiResponse(responseCode = "200", description = "Candidat trouvé")
    @ApiResponse(responseCode = "404", description = "Candidat introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "Service CANDIDAT indisponible",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public Candidate getCandidat(@Parameter(description = "ID du candidat", example = "1") @PathVariable Long id) {
        return candidatClient.findById(id);
    }

    @GetMapping("/job/{id}")
    @Operation(summary = "Récupérer un job par son id via OpenFeign (avec fallback Resilience4j si JOB est arrêté)")
    @ApiResponse(responseCode = "200", description = "Job trouvé ou réponse fallback")
    @ApiResponse(responseCode = "404", description = "Job introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public JobDto getJob(@Parameter(description = "ID du job", example = "1") @PathVariable Long id) {
        return jobClient.findById(id);
    }

    @GetMapping("/applications")
    @Operation(summary = "Lister les candidatures", description = "Filtres optionnels par candidateId et/ou jobId.")
    @ApiResponse(responseCode = "200", description = "Liste des candidatures")
    public List<ApplicationResponse> findAll(
            @Parameter(description = "Filtrer par ID candidat") @RequestParam(required = false) Long candidateId,
            @Parameter(description = "Filtrer par ID job") @RequestParam(required = false) Long jobId) {
        return applicationService.findAll(candidateId, jobId);
    }

    @GetMapping("/applications/{id}")
    @Operation(summary = "Récupérer une candidature enrichie",
            description = "Effectue 2 appels OpenFeign vers CANDIDAT et JOB pour enrichir la candidature.")
    @ApiResponse(responseCode = "200", description = "Candidature enrichie trouvée")
    @ApiResponse(responseCode = "404", description = "Candidature, candidat ou job introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "Service distant indisponible",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public EnrichedApplicationResponse findById(
            @Parameter(description = "ID de la candidature", example = "1") @PathVariable Long id) {
        return applicationService.findByIdEnriched(id);
    }

    @PostMapping("/applications")
    @Operation(summary = "Postuler à un job",
            description = "Vérifie les règles métier 1 à 5 (existence candidat, existence & disponibilité job, unicité, date <= aujourd'hui).")
    @ApiResponse(responseCode = "201", description = "Candidature créée")
    @ApiResponse(responseCode = "400", description = "Date dans le futur ou champs invalides",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Candidat ou job introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Job fermé ou candidature déjà existante",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "Service CANDIDAT ou JOB indisponible",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<ApplicationResponse> create(@Valid @RequestBody ApplicationRequest request) {
        ApplicationResponse created = applicationService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/applications/{id}")
    @Operation(summary = "Modifier la motivation ou la date d'une candidature")
    @ApiResponse(responseCode = "200", description = "Candidature mise à jour")
    @ApiResponse(responseCode = "400", description = "Date dans le futur ou champs invalides",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Candidature introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ApplicationResponse update(
            @Parameter(description = "ID de la candidature", example = "1") @PathVariable Long id,
            @Valid @RequestBody ApplicationUpdateRequest request) {
        return applicationService.update(id, request);
    }

    @DeleteMapping("/applications/{id}")
    @Operation(summary = "Retirer une candidature")
    @ApiResponse(responseCode = "204", description = "Candidature supprimée")
    @ApiResponse(responseCode = "404", description = "Candidature introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID de la candidature", example = "1") @PathVariable Long id) {
        applicationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
