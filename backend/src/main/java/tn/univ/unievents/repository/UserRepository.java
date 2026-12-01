package tn.univ.unievents.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.univ.unievents.entity.User;
import tn.univ.unievents.enums.Role;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    List<User> findByRoleOrderByLastNameAsc(Role role);

    long countByRole(Role role);
}
