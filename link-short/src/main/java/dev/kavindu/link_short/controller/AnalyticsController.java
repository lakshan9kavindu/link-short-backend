package dev.kavindu.link_short.controller;

import dev.kavindu.link_short.dto.AnalyticsSummaryResponse;
import dev.kavindu.link_short.entity.User;
import dev.kavindu.link_short.service.AnalyticsService;
import dev.kavindu.link_short.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Link click analytics for the authenticated user")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final UserService userService;

    @Operation(
            summary = "Get analytics summary",
            description = "Returns total links, total clicks, clicks today and the top 5 most-clicked links "
                    + "for the authenticated user."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Analytics summary retrieved successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AnalyticsSummaryResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/summary")
    public ResponseEntity<AnalyticsSummaryResponse> getSummary(Authentication authentication) {
        User user = userService.getByEmail(authentication.getName());
        return ResponseEntity.ok(analyticsService.getSummaryForUser(user));
    }

}
