package dev.kavindu.link_short.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create short link request payload")
public class CreateLinkRequest {

    @Schema(
            description = "Destination URL to shorten (must start with http:// or https://)",
            example = "https://www.example.com/blog/2026/12/how-to-build-a-link-shortener?utm_source=newsletter"
    )
    @NotBlank(message = "URL is required")
    @Size(max = 2048, message = "URL must not exceed 2048 characters")
    private String longUrl;

}
