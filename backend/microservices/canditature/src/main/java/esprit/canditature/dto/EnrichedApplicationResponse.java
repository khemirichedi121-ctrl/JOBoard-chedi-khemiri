package esprit.canditature.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Application enriched with remote Candidate and Job details")
public record EnrichedApplicationResponse(
        @Schema(example = "1")
        Long id,

        @Schema(example = "Très motivé pour rejoindre votre équipe.")
        String motivation,

        @Schema(example = "2026-12-02")
        LocalDate applicationDate,

        Candidate candidate,

        JobDto job
) {
}
