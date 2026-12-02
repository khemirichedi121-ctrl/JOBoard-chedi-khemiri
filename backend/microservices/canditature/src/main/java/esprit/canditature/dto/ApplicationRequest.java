package esprit.canditature.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Schema(description = "Request payload to submit a job application")
public record ApplicationRequest(

        @NotNull(message = "candidateId is required")
        @Schema(description = "ID of the candidate in CANDIDAT service", example = "1")
        Long candidateId,

        @NotNull(message = "jobId is required")
        @Schema(description = "ID of the job in JOB service", example = "1")
        Long jobId,

        @NotBlank(message = "motivation is required")
        @Schema(description = "Candidate's motivation message", example = "Très motivé pour rejoindre votre équipe Spring Boot.")
        String motivation,

        @Schema(description = "Application date (defaults to today; cannot be in the future)", example = "2026-12-02", nullable = true)
        LocalDate applicationDate
) {
}
