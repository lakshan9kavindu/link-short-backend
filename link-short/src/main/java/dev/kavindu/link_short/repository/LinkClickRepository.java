package dev.kavindu.link_short.repository;

import dev.kavindu.link_short.entity.LinkClick;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LinkClickRepository extends JpaRepository<LinkClick, Long> {

    List<LinkClick> findByLinkIdOrderByClickedAtDesc(Long linkId);

    long countByLinkId(Long linkId);

    @Query("SELECT COUNT(c) FROM LinkClick c "
            + "WHERE c.link.user.id = :userId AND c.clickedAt >= :since")
    long countClicksByUserIdSince(@Param("userId") Long userId, @Param("since") LocalDateTime since);

}
