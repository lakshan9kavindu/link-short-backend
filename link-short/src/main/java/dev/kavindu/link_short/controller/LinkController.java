package dev.kavindu.link_short.controller;

import dev.kavindu.link_short.dto.CreateLinkRequest;
import dev.kavindu.link_short.dto.LinkResponse;
import dev.kavindu.link_short.entity.Link;
import dev.kavindu.link_short.entity.User;
import dev.kavindu.link_short.service.LinkService;
import dev.kavindu.link_short.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/links")
@RequiredArgsConstructor
@Tag(name = "Links", description = "Create and manage short links")
public class LinkController {

    private final LinkService linkService;
    private final UserService userService;

    @Operation(
            summary = "List my short links",
            description = "Returns all short links owned by the authenticated user, ordered from newest to oldest."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Links retrieved successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = LinkResponse.class))
                    )
            ),
            @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public ResponseEntity<List<LinkResponse>> getMyLinks(Authentication authentication) {
        User user = userService.getByEmail(authentication.getName());
        List<LinkResponse> links = linkService.getLinksForUser(user).stream()
                .map(link -> LinkResponse.from(link, linkService.buildShortUrl(link.getShortCode())))
                .toList();
        return ResponseEntity.ok(links);
    }

    @Operation(
            summary = "Create a short link",
            description = "Shortens the given destination URL and assigns it to the authenticated user."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Short link created",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = LinkResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request body, validation failed, or invalid URL"),
            @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<LinkResponse> createLink(
            @Valid @RequestBody CreateLinkRequest request,
            Authentication authentication) {
        User user = userService.getByEmail(authentication.getName());
        Link link = linkService.createLink(user, request.getLongUrl());
        String shortUrl = linkService.buildShortUrl(link.getShortCode());
        return ResponseEntity.status(HttpStatus.CREATED).body(LinkResponse.from(link, shortUrl));
    }

}
