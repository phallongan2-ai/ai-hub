package com.aicreator.aihub.service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import com.aicreator.aihub.model.Admin;
import com.aicreator.aihub.model.RegistrationForm;
import com.aicreator.aihub.model.User;
import com.aicreator.aihub.repository.AdminRepository;
import com.aicreator.aihub.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class UserService {
    private static final Pattern HAS_UPPER = Pattern.compile("[A-Z]");
    private static final Pattern HAS_LOWER = Pattern.compile("[a-z]");
    private static final Pattern HAS_DIGIT = Pattern.compile("[0-9]");
    private static final Pattern HAS_SPECIAL = Pattern.compile("[^A-Za-z0-9\\s]");

    public static final Map<String, String> MEMBER_SORT_OPTIONS;

    static {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("newest", "Newest members");
        sorts.put("oldest", "Oldest members");
        sorts.put("name-asc", "Full name (A–Z)");
        sorts.put("username-asc", "Username (A–Z)");
        MEMBER_SORT_OPTIONS = Map.copyOf(sorts);
    }

    private final UserRepository users;
    private final AdminRepository admins;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, AdminRepository admins, PasswordEncoder encoder) {
        this.users = users;
        this.admins = admins;
        this.encoder = encoder;
    }

    public String validatePasswordStrength(String password) {
        if (password == null || password.isBlank()) {
            return "Enter your password.";
        }
        if (password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            return "Use at least 8 characters and at most 72 UTF-8 bytes for your password.";
        }
        if (!HAS_UPPER.matcher(password).find() || !HAS_LOWER.matcher(password).find()
                || !HAS_DIGIT.matcher(password).find() || !HAS_SPECIAL.matcher(password).find()) {
            return "Include A–Z, a–z, 0–9, and a character outside those ranges other than a space, tab, or line break.";
        }
        return null;
    }

    public boolean isUsernameTaken(String username) {
        if (username == null) {
            return false;
        }
        String normalized = username.strip();
        if (normalized.isEmpty()) {
            return false;
        }
        return users.existsByUsernameIgnoreCase(normalized) || admins.existsByUsernameIgnoreCase(normalized);
    }

    public boolean isEmailTaken(String email) {
        if (email == null) {
            return false;
        }
        String normalized = email.strip();
        return !normalized.isEmpty() && users.existsByEmailIgnoreCase(normalized);
    }

    @Transactional
    public User register(RegistrationForm form) {
        User user = new User();
        user.setFullName(form.getFullName().strip());
        user.setUsername(form.getUsername().strip());
        user.setEmail(form.getEmail().strip().toLowerCase(Locale.ROOT));
        user.setPasswordHash(encoder.encode(form.getPassword()));
        return users.saveAndFlush(user);
    }

    public Optional<User> findByUsername(String username) {
        if (username == null || username.isBlank()) {
            return Optional.empty();
        }
        return users.findByUsernameIgnoreCase(username.strip());
    }

    public Optional<Admin> findAdminByUsername(String username) {
        if (username == null || username.isBlank()) {
            return Optional.empty();
        }
        return admins.findByUsername(username.strip());
    }

    public boolean isEmailTakenByAnotherUser(String email, Long currentUserId) {
        if (email == null) {
            return false;
        }
        String normalized = email.strip();
        if (normalized.isEmpty()) {
            return false;
        }
        return users.findByEmailIgnoreCase(normalized)
                .map(existing -> !Objects.equals(existing.getId(), currentUserId))
                .orElse(false);
    }

    public boolean verifyPassword(User user, String rawPassword) {
        return user != null && rawPassword != null && encoder.matches(rawPassword, user.getPasswordHash());
    }

    @Transactional
    public User updateProfile(String username, String fullName, String email) {
        User user = findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        user.setFullName(fullName.strip());
        user.setEmail(email.strip().toLowerCase(Locale.ROOT));
        return users.saveAndFlush(user);
    }

    @Transactional
    public User changePassword(String username, String newPassword) {
        User user = findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        user.setPasswordHash(encoder.encode(newPassword));
        return users.saveAndFlush(user);
    }

    public long countMembers() {
        return users.count();
    }

    public List<User> searchMembers(String search) {
        String normalized = TutorialService.normalizeQuery(search);
        return users.searchMembers(normalized);
    }

    public List<User> findRecentMembers() {
        return users.findTop5ByOrderByCreatedAtDescIdDesc();
    }

    public static String normalizeMemberFilter(String filter) {
        return "with-favorites".equalsIgnoreCase(filter == null ? "" : filter.strip())
                ? "with-favorites"
                : "";
    }

    public static String normalizeMemberSort(String sort) {
        if (sort == null) {
            return "newest";
        }
        String key = sort.strip().toLowerCase(Locale.ROOT);
        return MEMBER_SORT_OPTIONS.containsKey(key) ? key : "newest";
    }

    public static List<MemberSummary> summarizeAndSort(List<User> rawMembers,
                                                       Map<Long, Long> savedCounts,
                                                       String filter,
                                                       String sort) {
        Map<Long, Long> safeCounts = savedCounts == null ? Map.of() : savedCounts;
        String normalizedFilter = normalizeMemberFilter(filter);
        String normalizedSort = normalizeMemberSort(sort);
        return (rawMembers == null ? List.<User>of() : rawMembers).stream()
                .map(u -> MemberSummary.from(u, safeCounts.getOrDefault(u.getId(), 0L)))
                .filter(m -> normalizedFilter.isEmpty() || m.savedCount() > 0)
                .sorted(memberComparator(normalizedSort))
                .toList();
    }

    private static Comparator<MemberSummary> memberComparator(String sort) {
        return switch (sort) {
            case "oldest" -> Comparator.comparing(
                    MemberSummary::createdAt, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(MemberSummary::id, Comparator.nullsLast(Comparator.naturalOrder()));
            case "name-asc" -> Comparator.comparing(
                    m -> m.fullName() == null ? "" : m.fullName().toLowerCase(Locale.ROOT));
            case "username-asc" -> Comparator.comparing(
                    m -> m.username() == null ? "" : m.username().toLowerCase(Locale.ROOT));
            default -> Comparator.comparing(
                    MemberSummary::createdAt, Comparator.nullsFirst(Comparator.reverseOrder()))
                    .thenComparing(MemberSummary::id, Comparator.nullsFirst(Comparator.reverseOrder()));
        };
    }

    /**
     * Read-only projection of a registered member excluding sensitive credential hashes.
     */
    public record MemberSummary(
            Long id,
            String fullName,
            String username,
            String email,
            LocalDateTime createdAt,
            long savedCount) {
        public static MemberSummary from(User user, long savedCount) {
            return new MemberSummary(
                    user.getId(),
                    user.getFullName(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getCreatedAt(),
                    savedCount
            );
        }
    }
}
