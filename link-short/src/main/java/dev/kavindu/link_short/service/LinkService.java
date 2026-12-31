package dev.kavindu.link_short.service;

import dev.kavindu.link_short.entity.Link;
import dev.kavindu.link_short.entity.LinkClick;
import dev.kavindu.link_short.entity.User;
import dev.kavindu.link_short.exception.InvalidUrlException;
import dev.kavindu.link_short.exception.LinkNotFoundException;
import dev.kavindu.link_short.repository.LinkClickRepository;
import dev.kavindu.link_short.repository.LinkRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.URISyntaxException;
import java.security.SecureRandom;
import java.util.List;
import java.util.regex.Pattern;

@Slf4j
@Service
public class LinkService {

    private static final String BASE62_ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int SHORT_CODE_LENGTH = 7;
    private static final int MAX_CODE_ATTEMPTS = 5;
    private static final int MAX_URL_LENGTH = 2048;
    private static final int MAX_USER_AGENT_LENGTH = 512;
    private static final Pattern SHORT_CODE_PATTERN = Pattern.compile("^[A-Za-z0-9]{7}$");

    private final LinkRepository linkRepository;
    private final LinkClickRepository linkClickRepository;
    private final String baseUrl;
    private final SecureRandom secureRandom = new SecureRandom();

    public LinkService(
            LinkRepository linkRepository,
            LinkClickRepository linkClickRepository,
            @Value("${app.base-url:http://localhost:8080}") String baseUrl) {
        this.linkRepository = linkRepository;
        this.linkClickRepository = linkClickRepository;
        this.baseUrl = baseUrl.endsWith("/")
                ? baseUrl.substring(0, baseUrl.length() - 1)
                : baseUrl;
    }

    /**
     * Validates the long URL, generates a unique random 7-character Base62 short code
     * and saves the link owned by the given user. The save runs in its own repository
     * transaction so a rare unique-constraint race can be retried safely.
     */
    public Link createLink(User user, String longUrl) {
        if (user == null) {
            throw new IllegalArgumentException("User is required to create a link");
        }

        String normalizedUrl = validateAndNormalizeUrl(longUrl);

        for (int attempt = 1; attempt <= MAX_CODE_ATTEMPTS; attempt++) {
            String shortCode = generateUniqueShortCode();
            Link link = Link.builder()
                    .shortCode(shortCode)
                    .longUrl(normalizedUrl)
                    .user(user)
                    .build();

            try {
                return linkRepository.saveAndFlush(link);
            } catch (DataIntegrityViolationException ex) {
                log.warn("Short code collision for code {} (attempt {}/{})", shortCode, attempt, MAX_CODE_ATTEMPTS);
            }
        }

        throw new IllegalStateException("Could not generate a unique short code. Please try again.");
    }

    @Transactional(readOnly = true)
    public List<Link> getLinksForUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User is required to list links");
        }
        return linkRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    @Transactional
    public void deleteLink(User user, Long linkId) {
        if (user == null) {
            throw new IllegalArgumentException("User is required to delete a link");
        }
        if (linkId == null) {
            throw new LinkNotFoundException("Link not found");
        }

        Link link = linkRepository.findByIdAndUserId(linkId, user.getId())
                .orElseThrow(() -> new LinkNotFoundException("Link not found"));

        linkRepository.delete(link);
    }

    /**
     * Resolves a short code to its destination URL and records the click atomically.
     * The click count is incremented in the database so concurrent visits cannot lose updates.
     */
    @Transactional
    public String resolveShortCodeAndRecordClick(String shortCode, String ipAddress, String userAgent) {
        if (shortCode == null || !SHORT_CODE_PATTERN.matcher(shortCode).matches()) {
            throw new LinkNotFoundException("Link not found");
        }

        Link link = linkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new LinkNotFoundException("Link not found"));

        int updated = linkRepository.incrementClickCount(link.getId());
        if (updated == 0) {
            throw new LinkNotFoundException("Link not found");
        }

        LinkClick click = LinkClick.builder()
                .link(link)
                .ipAddress(ipAddress)
                .userAgent(truncate(userAgent, MAX_USER_AGENT_LENGTH))
                .build();
        linkClickRepository.save(click);

        return link.getLongUrl();
    }

    public String buildShortUrl(String shortCode) {
        return baseUrl + "/" + shortCode;
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }

    private String generateUniqueShortCode() {
        for (int attempts = 0; attempts < MAX_CODE_ATTEMPTS; attempts++) {
            String shortCode = generateShortCode();
            if (!linkRepository.existsByShortCode(shortCode)) {
                return shortCode;
            }
        }
        throw new IllegalStateException("Could not generate a unique short code. Please try again.");
    }

    private String generateShortCode() {
        StringBuilder code = new StringBuilder(SHORT_CODE_LENGTH);
        for (int i = 0; i < SHORT_CODE_LENGTH; i++) {
            code.append(BASE62_ALPHABET.charAt(secureRandom.nextInt(BASE62_ALPHABET.length())));
        }
        return code.toString();
    }

    private String validateAndNormalizeUrl(String longUrl) {
        if (longUrl == null || longUrl.isBlank()) {
            throw new InvalidUrlException("URL is required");
        }

        String trimmed = longUrl.trim();
        if (trimmed.length() > MAX_URL_LENGTH) {
            throw new InvalidUrlException("URL must not exceed " + MAX_URL_LENGTH + " characters");
        }

        URI uri;
        try {
            uri = new URI(trimmed);
        } catch (URISyntaxException ex) {
            throw new InvalidUrlException("Invalid URL format");
        }

        String scheme = uri.getScheme();
        if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
            throw new InvalidUrlException("URL must start with http:// or https://");
        }

        String host = uri.getHost();
        if (host == null || host.isBlank()) {
            throw new InvalidUrlException("URL must include a valid host");
        }

        return trimmed;
    }

}
