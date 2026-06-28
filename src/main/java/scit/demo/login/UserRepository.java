package scit.demo.login;

import org.springframework.data.jpa.repository.JpaRepository;
import scit.demo.login.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
