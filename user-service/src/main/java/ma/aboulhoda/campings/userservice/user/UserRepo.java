package ma.aboulhoda.campings.userservice.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface UserRepo extends JpaRepository<User, String> {
    boolean existsByEmail(String email);

    List<User> findByIdIn(Collection<String> ids);
}
