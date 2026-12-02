package esprit.canditature.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

@Schema(description = "Request payload to update an application's motivation or date")
public record ApplicationUpdateRequest(

        @NotBlank(message = "motivation is required")
        @Schema(description = "Updated motivation message", example = "Motivation mise à jour avec mon expérience microservices.")
        String motivation,

        @Schema(description = "Updated application date (cannot be in the future)", example = "2026-12-02", nullable = true)
        LocalDate applicationDate
) {
}
