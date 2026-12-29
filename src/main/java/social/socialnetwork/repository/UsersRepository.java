package social.socialnetwork.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import social.socialnetwork.model.entity.Users;

import java.util.List;
import java.util.Optional;

public interface UsersRepository extends JpaRepository<Users, Long> {
    boolean existsByEmail(String email);
    Optional<Users> findByEmail(String email);
    List<Users> findAllByIsActiveTrue();
}
