package dev.kavindu.link_short.controller;

import dev.kavindu.link_short.service.LinkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequiredArgsConstructor
@Tag(name = "Redirect", description = "Public short link redirects")
public class RedirectController {

    private final LinkService linkService;

    @Operation(
            summary = "Redirect to the original URL",
            description = "Looks up the short code, increments its click count, records the click "
                    + "(IP address and user agent) and redirects the visitor with HTTP 302 Found."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "302",
                    description = "Redirects to the original destination URL",
                    headers = @Header(
                            name = "Location",
                            description = "The original long URL",
                            schema = @Schema(type = "string", example = "https://www.example.com/blog/post")
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Short link not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(example = "{\"message\":\"Link not found\"}")
                    )
            )
    })
    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(
            @Parameter(description = "7-character alphanumeric short code", example = "aB3xY9z")
            @PathVariable String shortCode,
            HttpServletRequest request) {
        String ipAddress = resolveClientIp(request);
        String userAgent = request.getHeader("User-Agent");

        String longUrl = linkService.resolveShortCodeAndRecordClick(shortCode, ipAddress, userAgent);

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(longUrl))
                .build();
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            String first = forwardedFor.split(",")[0].trim();
            if (!first.isEmpty()) {
                return first;
            }
        }

        String remoteAddress = request.getRemoteAddr();
        return remoteAddress == null || remoteAddress.isBlank() ? null : remoteAddress;
    }

}
