package com.aicreator.aihub;

import java.time.LocalDateTime;
import java.util.List;

import com.aicreator.aihub.model.Admin;
import com.aicreator.aihub.model.User;
import com.aicreator.aihub.repository.AdminRepository;
import com.aicreator.aihub.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:aihub_user_admin_repo;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserAndAdminRepositoryTests {

    @Autowired
    private UserRepository users;

    @Autowired
    private AdminRepository admins;

    @Test
    void userRepositorySupportsCaseInsensitiveLookupsMemberSearchAndTop5Ordering() {
        for (int i = 1; i <= 6; i++) {
            User u = new User();
            u.setFullName("Member " + i);
            u.setUsername("member_" + i);
            u.setEmail("member" + i + "@example.com");
            u.setPasswordHash("$2a$10$01234567890123456789012345678901234567890123456789012");
            u.setCreatedAt(LocalDateTime.of(2026, 12, i, 10, 0));
            users.save(u);
        }
        users.flush();

        assertThat(users.findByUsernameIgnoreCase("MEMBER_3")).isPresent();
        assertThat(users.findByEmailIgnoreCase("MEMBER4@EXAMPLE.COM")).isPresent();
        assertThat(users.existsByUsernameIgnoreCase("MEMBER_1")).isTrue();
        assertThat(users.existsByEmailIgnoreCase("member2@example.com")).isTrue();

        List<User> recent = users.findTop5ByOrderByCreatedAtDescIdDesc();
        assertThat(recent).hasSize(5);
        assertThat(recent.get(0).getUsername()).isEqualTo("member_6");
        assertThat(recent.get(4).getUsername()).isEqualTo("member_2");

        assertThat(users.searchMembers("member5@example.com"))
                .extracting(User::getUsername).containsExactly("member_5");
        assertThat(users.searchMembers("Member 2"))
                .extracting(User::getUsername).containsExactly("member_2");
    }

    @Test
    void databaseEnforcesUniqueConstraintOnUserEmail() {
        User first = new User();
        first.setFullName("Alice Nguyen");
        first.setUsername("alice_unique");
        first.setEmail("alice_unique@example.com");
        first.setPasswordHash("$2a$10$01234567890123456789012345678901234567890123456789012");
        users.saveAndFlush(first);

        User duplicateEmail = new User();
        duplicateEmail.setFullName("Other User");
        duplicateEmail.setUsername("other_unique");
        duplicateEmail.setEmail("alice_unique@example.com");
        duplicateEmail.setPasswordHash("$2a$10$01234567890123456789012345678901234567890123456789012");
        assertThatThrownBy(() -> users.saveAndFlush(duplicateEmail))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void databaseEnforcesUniqueConstraintOnAdminUsername() {
        Admin admin1 = new Admin();
        admin1.setUsername("root_admin");
        admin1.setPasswordHash("$2a$10$01234567890123456789012345678901234567890123456789012");
        admins.saveAndFlush(admin1);

        assertThat(admins.findByUsername("root_admin")).isPresent();
        assertThat(admins.existsByUsernameIgnoreCase("ROOT_ADMIN")).isTrue();

        Admin duplicateAdmin = new Admin();
        duplicateAdmin.setUsername("root_admin");
        duplicateAdmin.setPasswordHash("$2a$10$01234567890123456789012345678901234567890123456789012");
        assertThatThrownBy(() -> admins.saveAndFlush(duplicateAdmin))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
