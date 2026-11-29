package backend.JalsahApplication.Reposotiry;


import backend.JalsahApplication.Entity.User;
import backend.JalsahApplication.comon.Enum.Role;
import backend.JalsahApplication.comon.Enum.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);

    List<User> findAllByRoleAndStatus(Role role, UserStatus status);
}