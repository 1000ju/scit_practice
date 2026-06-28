package scit.demo.refreshtoken;

import org.springframework.data.jpa.repository.JpaRepository;
import scit.demo.login.entity.User;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByUser(User user);

    Optional<RefreshToken> findByUserId(Long userId);

    void deleteByUserId(Long userId);
}
