
package com.teamflow.repository;

import com.teamflow.entity.Role;
import com.teamflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findAllByRoleAndEmailIn(Role role, List<String> emails);
}
