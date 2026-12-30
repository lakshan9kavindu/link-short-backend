package dev.kavindu.link_short.repository;

import dev.kavindu.link_short.entity.User;
import dev.kavindu.link_short.entity.VerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {

    Optional<VerificationToken> findByToken(String token);

    void deleteAllByUser(User user);

}
