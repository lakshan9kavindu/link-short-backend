package dev.kavindu.link_short.repository;

import dev.kavindu.link_short.entity.Link;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LinkRepository extends JpaRepository<Link, Long> {

    Optional<Link> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

    List<Link> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Link> findByIdAndUserId(Long id, Long userId);

    @Modifying
    @Query("UPDATE Link l SET l.clickCount = l.clickCount + 1 WHERE l.id = :id")
    int incrementClickCount(@Param("id") Long id);

    long countByUserId(Long userId);

    @Query("SELECT COALESCE(SUM(l.clickCount), 0) FROM Link l WHERE l.user.id = :userId")
    long sumClickCountByUserId(@Param("userId") Long userId);

    @Query("SELECT l FROM Link l WHERE l.user.id = :userId "
            + "ORDER BY l.clickCount DESC, l.createdAt DESC, l.id DESC")
    List<Link> findTopLinksByUserId(@Param("userId") Long userId, Pageable pageable);

}
