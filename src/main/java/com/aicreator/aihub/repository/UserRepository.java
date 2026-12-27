package com.aicreator.aihub.repository;

import java.util.List;
import java.util.Optional;

import com.aicreator.aihub.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Spring Data JPA repository for {@link User} member lookups, case-insensitive uniqueness checks,
 * recent sign-up summaries, and administrator member directory searches.
 */
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsernameIgnoreCase(String username);

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);

    List<User> findTop5ByOrderByCreatedAtDescIdDesc();

    @Query("""
            select u from User u
            where (:search = ''
                   or locate(lower(:search), lower(u.fullName)) > 0
                   or locate(lower(:search), lower(u.username)) > 0
                   or locate(lower(:search), lower(u.email)) > 0)
            order by u.createdAt desc, u.id desc
            """)
    List<User> searchMembers(@Param("search") String search);
}
