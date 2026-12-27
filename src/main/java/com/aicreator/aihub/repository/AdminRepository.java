package com.aicreator.aihub.repository;

import java.util.Optional;

import com.aicreator.aihub.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for {@link Admin} administrator authentication lookups
 * and cross-table username collision checks during member registration.
 */
public interface AdminRepository extends JpaRepository<Admin, Long> {
    Optional<Admin> findByUsername(String username);

    boolean existsByUsernameIgnoreCase(String username);
}
