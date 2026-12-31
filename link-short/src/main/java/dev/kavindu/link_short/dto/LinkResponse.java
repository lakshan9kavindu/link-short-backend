package dev.kavindu.link_short.dto;

import dev.kavindu.link_short.entity.Link;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Short link details")
public record LinkResponse(
        @Schema(description = "Link ID", example = "1")
        Long id,
        @Schema(description = "Unique short code", example = "aB3xY9z")
        String shortCode,
        @Schema(description = "Full short URL", example = "http://localhost:8080/aB3xY9z")
        String shortUrl,
        @Schema(
                description = "Original destination URL",
                example = "https://www.example.com/blog/2026/12/how-to-build-a-link-shortener"
        )
        String longUrl,
        @Schema(description = "Total number of clicks recorded", example = "0")
        long clickCount,
        @Schema(description = "Creation timestamp (ISO-8601)", example = "2026-12-31T10:15:30")
        LocalDateTime createdAt
) {

    public static LinkResponse from(Link link, String shortUrl) {
        return new LinkResponse(
                link.getId(),
                link.getShortCode(),
                shortUrl,
                link.getLongUrl(),
                link.getClickCount(),
                link.getCreatedAt()
        );
    }

}
