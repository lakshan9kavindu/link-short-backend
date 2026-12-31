package dev.kavindu.link_short.repository;

import dev.kavindu.link_short.entity.LinkClick;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LinkClickRepository extends JpaRepository<LinkClick, Long> {

    List<LinkClick> findByLinkIdOrderByClickedAtDesc(Long linkId);

    long countByLinkId(Long linkId);

}
