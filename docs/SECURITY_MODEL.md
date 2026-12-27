# AI Hub Security Model

This document summarizes the security controls implemented across Spring Security, MVC controllers, persistence, and browser headers.

## 1. Dual Ordered Security Filter Chains

`SecurityConfig` configures two isolated `SecurityFilterChain` beans:

1. **Administrator Chain (`@Order(1)`, `/admin`, `/admin/**`):**
   - Authenticates exclusively against `AdminRepository` (`admins` table) using `ROLE_ADMIN`.
   - Member accounts (`ROLE_USER`) cannot sign in via `/admin/login` and receive `HTTP 403 Forbidden` if accessing `/admin/**`.
   - Login: `/admin/login` → `/admin`; Logout: `POST /admin/logout` (session invalidation) → `/admin/login?logout`.
2. **Public & Member Chain (`@Order(2)`, all other routes):**
   - Public browsing permitted for `/`, `/tutorials/**`, `/deals`, `/register`, `/login`, and static assets.
   - `/profile`, `/profile/**`: requires `.authenticated()`.
   - `/favorites`, `/favorites/**`: strictly enforces `.hasRole("USER")` at the filter layer (blocking `ROLE_ADMIN` before reaching controller/service code).
   - Login supports member username or email (case-insensitive) via `/login`; Logout: `POST /logout` → `/login?logout`.

## 2. Password Hashing & Credential Handling

- **Hashing:** `BCryptPasswordEncoder` with per-password random salt. Plaintext passwords are never stored in MySQL (`users.password_hash` and `admins.password_hash` store 60-character BCrypt hashes).
- **Member Password Policy (`UserService.validatePasswordStrength`):** `8–72` UTF-8 bytes (respecting BCrypt's 72-byte limit), requiring uppercase, lowercase, digit, and non-whitespace special character.
- **Bootstrap Admin Policy (`AdminInitializer`):** Requires `12–72` UTF-8 bytes and executes only when `admins` is empty.
- **Validation Error Hygiene:** Both `AuthController.register()` and `ProfileController.changePassword()` clear submitted password fields on validation or conflict errors so plaintext passwords are never re-rendered in HTML responses.
- **Environment-Based Secrets:** Database credentials (`DB_PASSWORD`) and optional first-admin bootstrap credentials (`AIHUB_ADMIN_USERNAME`, `AIHUB_ADMIN_PASSWORD`) are injected via environment variables and never committed to Git.

## 3. CSRF, Session Cookies & HTTP Security Headers

- **CSRF Protection:** Enabled globally on all state-changing `POST` forms (login, registration, logout, profile updates, password change, favorites toggle/save/remove, and all Admin CRUD/pin/delete endpoints).
- **Session Cookies (`application.properties`):** `HttpOnly=true`, `SameSite=Lax`.
- **HTTP Security Headers (both filter chains):**
  - `X-Frame-Options: SAMEORIGIN`
  - `X-Content-Type-Options: nosniff`
  - `Referrer-Policy: strict-origin-when-cross-origin`
  - `Permissions-Policy: camera=(), microphone=(), geolocation=()`
  - `Cross-Origin-Opener-Policy: same-origin`

## 4. Input Binding, Open-Redirect & Media Sanitization

- **Mass-Assignment Protection:** Explicit `@InitBinder` `setAllowedFields(...)` allowlists on `AdminController`, `AuthController`, and `ProfileController`.
- **Open-Redirect Prevention:** `FavoriteController.safeReturnUrl()` permits only relative `/` paths and blocks `//`, backslashes (`\`), and ISO control characters (`\r`, `\n`, `\t`).
- **Media & External URL Sanitization (`MediaLinks`):**
  - External links (`dealLink`, Telegram URL): strict `https://` only, no user-info, standard port 443.
  - Video embeds: normalized allowlist of YouTube (`youtube-nocookie.com/embed/{id}`) and TikTok (`tiktok.com/player/v1/{id}`) embeds only.
  - Local assets: strict regex patterns under `/videos/*.mp4|webm`, `/audio/*.mp3|wav|ogg`, `/images/logos/*`, `/images/tutorials/*`, and `/images/contact/*`, rejecting `..` path traversal.
- **SQL Injection & XSS:** Parameterized JPQL queries via Spring Data JPA (no string-concatenated SQL) and auto-escaped Thymeleaf `th:text` output.
