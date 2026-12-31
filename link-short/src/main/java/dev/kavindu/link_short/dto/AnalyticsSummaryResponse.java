package dev.kavindu.link_short.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Analytics summary for the authenticated user")
public record AnalyticsSummaryResponse(
        @Schema(description = "Total number of short links owned by the user", example = "3")
        long totalLinks,
        @Schema(description = "Lifetime total number of clicks across all of the user's links", example = "12")
        long totalClicks,
        @Schema(description = "Number of clicks recorded today (server local time)", example = "5")
        long clicksToday,
        @Schema(description = "Top 5 most-clicked links, ordered by click count descending")
        List<LinkResponse> topLinks
) {

}
