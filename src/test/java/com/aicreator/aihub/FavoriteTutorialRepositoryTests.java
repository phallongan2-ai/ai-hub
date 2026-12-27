package com.aicreator.aihub;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import com.aicreator.aihub.model.FavoriteTutorial;
import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.model.User;
import com.aicreator.aihub.repository.FavoriteTutorialRepository;
import com.aicreator.aihub.repository.TutorialRepository;
import com.aicreator.aihub.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:aihub_fav_repo;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class FavoriteTutorialRepositoryTests {

    @Autowired
    private FavoriteTutorialRepository favorites;

    @Autowired
    private UserRepository users;

    @Autowired
    private TutorialRepository tutorials;

    private User alice;
    private User bob;
    private Tutorial firstTutorial;
    private Tutorial secondTutorial;

    @BeforeEach
    void setUp() {
        favorites.deleteAll();
        tutorials.deleteAll();
        users.deleteAll();

        alice = saveUser("alice_fav", "alice_fav@example.com");
        bob = saveUser("bob_fav", "bob_fav@example.com");
        firstTutorial = saveTutorial("First AI Guide");
        secondTutorial = saveTutorial("Second AI Guide");
    }

    @Test
    void joinFetchUsernameQueriesGroupedCountsAndDeletesWork() {
        FavoriteTutorial fav1 = new FavoriteTutorial(alice, firstTutorial);
        fav1.setCreatedAt(LocalDateTime.of(2026, 12, 9, 9, 0));
        FavoriteTutorial fav2 = new FavoriteTutorial(alice, secondTutorial);
        fav2.setCreatedAt(LocalDateTime.of(2026, 12, 10, 9, 0));
        FavoriteTutorial bobFav = new FavoriteTutorial(bob, firstTutorial);
        bobFav.setCreatedAt(LocalDateTime.of(2026, 12, 11, 9, 0));
        favorites.saveAllAndFlush(List.of(fav1, fav2, bobFav));

        List<FavoriteTutorial> aliceList = favorites.findByUserIdWithTutorialOrderByCreatedAtDesc(alice.getId());
        assertThat(aliceList).extracting(f -> f.getTutorial().getTitle())
                .containsExactly("Second AI Guide", "First AI Guide");

        Set<Long> aliceIds = favorites.findTutorialIdsByUsernameIgnoreCase("ALICE_FAV");
        assertThat(aliceIds).containsExactlyInAnyOrder(firstTutorial.getId(), secondTutorial.getId());
        assertThat(favorites.countByUsernameIgnoreCase("ALICE_FAV")).isEqualTo(2L);
        assertThat(favorites.existsByUsernameIgnoreCaseAndTutorialId("alice_fav", firstTutorial.getId())).isTrue();
        assertThat(favorites.existsByUsernameIgnoreCaseAndTutorialId("bob_fav", secondTutorial.getId())).isFalse();

        List<Object[]> grouped = favorites.countGroupedByUserId();
        assertThat(grouped).hasSize(2);

        long removed = favorites.deleteByUserIdAndTutorialId(alice.getId(), firstTutorial.getId());
        assertThat(removed).isEqualTo(1L);
        assertThat(favorites.countByUsernameIgnoreCase("alice_fav")).isEqualTo(1L);

        favorites.deleteByTutorialId(secondTutorial.getId());
        assertThat(favorites.countByUsernameIgnoreCase("alice_fav")).isZero();
        assertThat(favorites.countByUsernameIgnoreCase("bob_fav")).isEqualTo(1L);
    }

    @Test
    void uniqueConstraintPreventsDuplicateUserTutorialBookmark() {
        favorites.saveAndFlush(new FavoriteTutorial(alice, firstTutorial));
        assertThatThrownBy(() -> favorites.saveAndFlush(new FavoriteTutorial(alice, firstTutorial)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private User saveUser(String username, String email) {
        User u = new User();
        u.setFullName(username);
        u.setUsername(username);
        u.setEmail(email);
        u.setPasswordHash("$2a$10$01234567890123456789012345678901234567890123456789012");
        return users.saveAndFlush(u);
    }

    private Tutorial saveTutorial(String title) {
        Tutorial t = new Tutorial();
        t.setTitle(title);
        t.setCategory("Video AI");
        t.setToolsUsed("ChatGPT, CapCut");
        t.setVideoEmbedUrl("https://www.youtube.com/embed/bUXcEHiaJ6M");
        t.setPromptText("Prompt");
        t.setStepsContent("Step 1");
        return tutorials.saveAndFlush(t);
    }
}
