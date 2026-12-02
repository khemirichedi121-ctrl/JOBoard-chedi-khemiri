package esprit.canditature.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Application summary returned by the API")
public record ApplicationResponse(
        @Schema(example = "1")
        Long id,

        @Schema(example = "1")
        Long candidateId,

        @Schema(example = "1")
        Long jobId,

        @Schema(example = "Très motivé pour rejoindre votre équipe.")
        String motivation,

        @Schema(example = "2026-12-02")
        LocalDate applicationDate
) {
}
