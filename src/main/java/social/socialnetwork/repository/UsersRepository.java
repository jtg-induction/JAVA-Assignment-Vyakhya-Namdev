package social.socialnetwork.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import social.socialnetwork.model.entity.Users;

public interface UsersRepository extends JpaRepository<Users, Long> {
    boolean existsByEmail(String email);
}
