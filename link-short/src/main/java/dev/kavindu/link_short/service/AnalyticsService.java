package dev.kavindu.link_short.service;

import dev.kavindu.link_short.dto.AnalyticsSummaryResponse;
import dev.kavindu.link_short.dto.LinkResponse;
import dev.kavindu.link_short.entity.Link;
import dev.kavindu.link_short.entity.User;
import dev.kavindu.link_short.repository.LinkClickRepository;
import dev.kavindu.link_short.repository.LinkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private static final int TOP_LINKS_LIMIT = 5;

    private final LinkRepository linkRepository;
    private final LinkClickRepository linkClickRepository;
    private final LinkService linkService;

    /**
     * Builds the analytics summary (total links, total clicks, clicks today and top 5 links)
     * scoped to the given user.
     */
    @Transactional(readOnly = true)
    public AnalyticsSummaryResponse getSummaryForUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User is required to load analytics");
        }

        Long userId = user.getId();
        long totalLinks = linkRepository.countByUserId(userId);
        long totalClicks = linkRepository.sumClickCountByUserId(userId);

        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        long clicksToday = linkClickRepository.countClicksByUserIdSince(userId, startOfToday);

        List<LinkResponse> topLinks = linkRepository
                .findTopLinksByUserId(userId, PageRequest.of(0, TOP_LINKS_LIMIT))
                .stream()
                .map(link -> toLinkResponse(link))
                .toList();

        return new AnalyticsSummaryResponse(totalLinks, totalClicks, clicksToday, topLinks);
    }

    private LinkResponse toLinkResponse(Link link) {
        return LinkResponse.from(link, linkService.buildShortUrl(link.getShortCode()));
    }

}
