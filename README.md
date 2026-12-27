# AI Hub — Project 1 (`IT3150`)

**Student:** Phal Longan · **Student ID (MSSV):** `202400159`  
**University:** Hanoi University of Science and Technology (HUST)  
**Course:** IT3150 – Project 1 · **Supervisor:** Nguyễn Thị Kim Anh  
**Contact:** `phallongan2@gmail.com` · **Repository:** https://github.com/phallongan2-ai/ai-hub

**AI Hub** is a custom-coded Java 21 and Spring Boot 3 web application that helps beginners discover practical AI tools, learn step-by-step multi-tool AI creative workflows (video and music production), access legitimate free AI plans and student offers, and compare affordable subscription upgrades in USD (`$`).

---

## Project Objectives

- Provide an English-language learning platform focused on **AI Combo Tutorials** that combine multiple AI tools (such as ChatGPT, Suno AI, Google Flow, Google Antigravity, Runway, Moises, and CapCut) into repeatable workflows with copyable prompts.
- Maintain a transparent **AI Deals & Free Access Directory** that prioritizes legitimate free tiers (`Free Forever`, `Free Credits`, `Free Trial`, and `Student Offers`), clearly discloses free-plan limitations, and separates optional paid upgrades in USD (`$`).
- Implement secure role-based user accounts (`ROLE_USER` members and `ROLE_ADMIN` administrators) with BCrypt password hashing, CSRF protection, server-side validation, member profile/bookmark management, and full Admin CRUD persisted in MySQL 8.
- Deliver a clean, responsive, accessible Light/Dark Mode interface reproducible by any evaluator from a clean Git clone.

---

## Main Features

- **AI Combination Tutorials (`/`, `/tutorials`, `/tutorials/{id}`):**
  - Pinned featured tutorials (`Pinned #01` and `Pinned #02`) alongside the full searchable tutorial library.
  - Case-insensitive search across title, description, category, and AI tools; category filters (`Video AI`, `Music AI`, `Music AI / Video AI`); AI tool filter; sorting (`Newest`, `Oldest`, `Title A–Z`); pagination (`3` per page); and Clear Filters.
  - Step-by-step workflows, visual AI tool badges and workflow diagrams, embedded YouTube/TikTok players (or local HTML5 MP4 playback when local media is present, with a graceful poster fallback when excluded from Git), one-click **Copy Prompt** with clipboard fallback, and interactive learning modules on Tutorial #02 (video chapters, localStorage completion checklist, bilingual Chinese/Pinyin/English lyrics with Copy Lyrics, audio preview `yue_xia_xiang_si.mp3`, Free vs. Paid comparison, Common Mistakes, and FAQ).
- **AI Deals & Free Access Directory (`/deals`):**
  - Curated catalog of 12 verified AI tools across `Video AI`, `Music AI`, and `Voice AI` with official brand logos and official HTTPS source links.
  - Combined keyword search, category filtering, pricing filters (`All Tools`, `Free Forever`, `Free Credits`, `Free Trial`, `Student Offers`, `Cheapest Plans`), sorting (`Recommended`, `Lowest Price`, `Name A–Z`), and pagination (`6` per page).
  - Consistent USD (`$`) pricing, verified dates, clear separation between free access and optional paid upgrades, and the **AI TOOLIFY** Contact Shop section with Telegram link (`@AITOOLIFY_BOT`) and interactive QR code modal.
- **Member Accounts & Bookmarks (`/register`, `/login`, `/profile`, `/favorites`):**
  - Open guest browsing for all tutorials and AI deals.
  - Member registration (`ROLE_USER`) with full validation, duplicate username/email prevention, password strength rules (8–72 UTF-8 bytes with upper/lower/digit/special), and BCrypt hashing.
  - Login via username or email, member profile editing, secure password change, and tutorial bookmarking synced to a dedicated **My Favorites** page with live navbar badge updates.
- **Administrator Portal (`/admin/login`, `/admin`, `/admin/tutorials`, `/admin/deals`, `/admin/users`):**
  - Dedicated Spring Security filter chain (`ROLE_ADMIN`) isolated from member accounts.
  - Live database statistics dashboard, searchable/filterable Tutorial & AI Deal CRUD with featured-tutorial pinning, and a read-only **Members** directory.
- **Security, Performance & UI:**
  - HTTP security headers (`X-Frame-Options: SAMEORIGIN`, `Referrer-Policy: strict-origin-when-cross-origin`, `X-Content-Type-Options: nosniff`, `Permissions-Policy: camera=(), microphone=(), geolocation=()`, `Cross-Origin-Opener-Policy: same-origin`), `HttpOnly` + `SameSite=Lax` session cookies, CSRF protection on all state-changing forms, strict `ROLE_USER` enforcement on `/favorites/**`, cleared password inputs on validation error, open-redirect blocking, and URL sanitization (`MediaLinks`).
  - Single-query member bookmark hydration, gzip compression, 7-day static resource caching, explicit image dimensions + `decoding="async"`, responsive desktop/tablet/mobile layouts, WCAG 2.1 AA accessibility (`aria-current`, `aria-invalid`/`aria-describedby`, modal focus trap), and persistent Light Mode / Dark Mode switching.

---

## Technology Stack & Verified Versions

| Layer | Technology & Version |
| --- | --- |
| **Language & Runtime** | Java 21 LTS (verified on OpenJDK `21.0.13.1`) |
| **Framework** | Spring Boot `3.5.16` (Spring Web MVC, Spring Security, Spring Data JPA, Hibernate, Jakarta Validation, Thymeleaf) |
| **Database** | MySQL `8.0.45` (`mysql-connector-j`, schema `ai_hub_db`, `utf8mb4`) |
| **Frontend** | Thymeleaf, Bootstrap `5.3.8` (local vendor bundle), Custom CSS (`DM Sans` local font), Vanilla JavaScript |
| **Build System** | Apache Maven Wrapper `3.9.16` (`mvnw.cmd` / `mvnw`) |
| **Testing** | JUnit 5, Spring Boot Test, Spring Security Test, MockMvc, Playwright + Google Chrome (UI verification) |

---

## System Architecture

AI Hub follows a layered **Spring MVC** architecture under `src/main/java/com/aicreator/aihub`:

- **Models & Form DTOs (`model/`):** JPA entities `Tutorial`, `AiDeal`, `Admin`, `User`, `FavoriteTutorial`, plus validated DTOs `RegistrationForm`, `ProfileUpdateForm`, and `PasswordChangeForm`.
- **Repositories (`repository/`):** `TutorialRepository`, `AiDealRepository`, `AdminRepository`, `UserRepository`, and `FavoriteTutorialRepository` extending `JpaRepository` with parameterized JPQL search, filter, sort, and pagination queries.
- **Services (`service/`):** `TutorialService`, `AiDealService`, `UserService`, `FavoriteTutorialService`, `MediaLinks` (strict URL/embed/media path sanitizer), and `ToolLogoRegistry`.
- **Controllers (`controller/`):** `HomeController`, `TutorialController`, `DealController`, `FavoriteController`, `AuthController`, `ProfileController`, `AdminController`, `NavigationModelAdvice`, `GlobalExceptionHandler`, and shared `PageMeta`.
- **Configuration & Data Bootstrapping (`config/`):** `SecurityConfig` (two ordered `SecurityFilterChain` beans separating `/admin/**` and public/member paths), `AiHubPrincipal`, `AdminInitializer`, `SampleDataInitializer`, `ShopContactConfig`, `TutorialSchemaMigration`, `DealCatalogBackfill`, `FeaturedTutorialBackfill`, `FeaturedTutorialCatalog`, `Tutorial02Backfill`, `Tutorial02Catalog`, `TutorialGuideCatalog`, and `VerifiedDealCatalog`.
- **Views (`src/main/resources/templates/`):** Server-rendered Thymeleaf templates (`index.html`, `tutorials.html`, `detail.html`, `deals.html`, `favorites.html`, `login.html`, `register.html`, `profile.html`, `fragments.html`, `error.html`, and `admin/*`).

For request flows and full route tables, see [docs/PROJECT_ARCHITECTURE.md](docs/PROJECT_ARCHITECTURE.md).

---

## Project Folder Structure

```text
ai-hub/
├── .mvn/wrapper/                    # Maven Wrapper properties (Maven 3.9.16)
├── docs/                            # Architecture, DB design, demo guide, test results, screenshots
│   └── screenshots/                 # Desktop, mobile, light/dark, and admin screenshots
├── scripts/                         # MySQL setup, local launcher, and Playwright verification scripts
├── src/
│   ├── main/
│   │   ├── java/com/aicreator/aihub/
│   │   │   ├── AiHubApplication.java
│   │   │   ├── config/              # Security, initializers, catalogs, migrations
│   │   │   ├── controller/          # Public, member, favorites, and admin MVC controllers
│   │   │   ├── model/               # JPA entities and form validation DTOs
│   │   │   ├── repository/          # Spring Data JPA repositories
│   │   │   └── service/             # Transactional services, media validation, logo registry
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application.properties.example
│   │       ├── messages.properties
│   │       ├── static/              # CSS, JS, Bootstrap 5.3.8, DM Sans font, images, logos, audio
│   │       └── templates/           # Thymeleaf views (public, member, and admin/)
│   └── test/
│       └── java/com/aicreator/aihub/# 15 JUnit 5 / MockMvc / MySQL test suites (72 test cases)
├── .gitignore                       # Excludes target/, IDE files, secrets, DB dumps, large .mp4 files
├── mvnw / mvnw.cmd                  # Cross-platform Maven Wrapper scripts
├── pom.xml                          # Maven dependencies and Spring Boot build configuration
├── Start-AI-Hub.bat                 # Windows one-click starter (uses target JAR & MySQL check)
├── Stop-AI-Hub.bat                  # Windows one-click stopper (stops managed JVM safely)
└── README.md
```

---

## Database Design & Setup

AI Hub persists data in **MySQL 8** (`ai_hub_db`) with Hibernate schema management (`spring.jpa.hibernate.ddl-auto=update`):

| Table | Purpose |
| --- | --- |
| `tutorials` | Stores AI combination tutorials (`title`, `category`, `description`, `difficulty`, `duration`, `estimated_time`, `thumbnail_url`, `video_embed_url`, `audio_preview_url`, `tools_used`, `prompt_text`, `steps_content`, `featured`, `pin_order`, `pinned_at`, `published_at`, `created_at`). |
| `ai_deals` | Stores verified AI tool access guides (`tool_name`, `category`, `logo_url`, `free_access_type`, `has_free_trial`, `has_student_offer`, `student_offer_details`, `free_limitations`, `free_method`, `cheapest_price` `DECIMAL(15,2)`, `optional_paid_price`, `deal_link`, `last_verified_date`). |
| `admins` | Stores administrator accounts (`username` UNIQUE, BCrypt `password_hash`) with `ROLE_ADMIN`. |
| `users` | Stores registered member accounts (`full_name`, `username` UNIQUE, `email` UNIQUE, BCrypt `password_hash`, `created_at`) with `ROLE_USER`. |
| `favorite_tutorials` | Stores member tutorial bookmarks (`user_id` FK → `users.id`, `tutorial_id` FK → `tutorials.id`, `created_at`) with unique constraint `uk_favorite_user_tutorial (user_id, tutorial_id)`. |

For complete column specifications and SQL verification queries, see [docs/DATABASE_DESIGN.md](docs/DATABASE_DESIGN.md).

### MySQL Initialization

Ensure MySQL Server 8.x is running on `localhost:3306`, then choose either method:

**Option A — Automated Windows Script:**

```powershell
.\scripts\Setup-LocalMySql.ps1 -Initialize
```

This creates `ai_hub_db` and `aihub_user@localhost` (if missing), grants the required privileges, and saves `DB_PASSWORD` to your Windows User environment.

**Option B — Manual SQL (Any OS):**

```sql
CREATE DATABASE IF NOT EXISTS ai_hub_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'aihub_user'@'localhost' IDENTIFIED BY '<your-strong-password>';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
  ON ai_hub_db.* TO 'aihub_user'@'localhost';
FLUSH PRIVILEGES;
```

Hibernate creates all five tables automatically on first startup. Enable `AIHUB_SEED_SAMPLES=true` on your first launch to populate the 7 sample tutorials and 12 verified AI deals.

---

## Installation & Configuration

### Prerequisites

- **JDK 21** (e.g., Eclipse Temurin JDK 21) on `PATH` / `JAVA_HOME`
- **MySQL Server 8.x** running on `localhost:3306`
- **Git** (to clone the repository)
- No global Maven installation is required — use the included Maven Wrapper (`.\mvnw.cmd` on Windows, `./mvnw` on macOS/Linux)

### Clone the Repository

```bash
git clone https://github.com/phallongan2-ai/ai-hub.git
cd ai-hub
```

### Environment Variables

No real passwords, API keys, or secrets are stored in this repository. Refer to [src/main/resources/application.properties.example](src/main/resources/application.properties.example) for a template. Configure these environment variables before starting the server:

| Variable | Required | Description |
| --- | --- | --- |
| `DB_PASSWORD` | **Yes** | Password for the MySQL `aihub_user@localhost` account (bound to `spring.datasource.password=${DB_PASSWORD}`). |
| `AIHUB_ADMIN_USERNAME` | First run only | Initial `ROLE_ADMIN` username created when the `admins` table is empty. |
| `AIHUB_ADMIN_PASSWORD` | First run only | Initial `ROLE_ADMIN` password (`12–72` UTF-8 bytes) when `admins` is empty. |
| `AIHUB_SEED_SAMPLES` | First run (`false` default) | Set to `true` once on an empty database to seed the 7 tutorials and 12 verified AI deals. |
| `AIHUB_TEST_MYSQL` | Optional (tests only) | Set to `true` to run the opt-in `MySqlCrudTests` integration suite against `ai_hub_test`. |
| `AIHUB_TEST_DB_PASSWORD` | Optional (tests only) | Password for `aihub_test_user@localhost` when `AIHUB_TEST_MYSQL=true`. |

**PowerShell example (first run on a fresh database):**

```powershell
$env:DB_PASSWORD = '<your-aihub_user-password>'
$env:AIHUB_ADMIN_USERNAME = 'admin'
$env:AIHUB_ADMIN_PASSWORD = '<StrongAdminPass!123>'
$env:AIHUB_SEED_SAMPLES = 'true'
```

**macOS / Linux bash example:**

```bash
export DB_PASSWORD='<your-aihub_user-password>'
export AIHUB_ADMIN_USERNAME='admin'
export AIHUB_ADMIN_PASSWORD='<StrongAdminPass!123>'
export AIHUB_SEED_SAMPLES='true'
```

---

## How to Run

### Option 1: Run Using Maven Wrapper (Recommended Cross-Platform)

```powershell
# 1. Verify JDK 21 and Maven Wrapper
java -version
.\mvnw.cmd -v

# 2. Clean build, run tests, and package executable JAR
.\mvnw.cmd clean verify

# 3. Start the application (Windows PowerShell)
java -jar .\target\ai-hub-0.0.1-SNAPSHOT.jar
# Or run directly with Spring Boot Maven plugin:
.\mvnw.cmd spring-boot:run
```

On macOS / Linux, replace `.\mvnw.cmd` with `./mvnw` and `.\target\...` with `./target/...`.

### Option 2: Run Using Visual Studio Code

1. Install the **Extension Pack for Java** (`vscjava.vscode-java-pack`) and **Spring Boot Extension Pack** (`vmware.vscode-boot-dev-pack`) in VS Code.
2. Open the cloned `ai-hub` folder in VS Code (`File → Open Folder...`) and verify that VS Code selects **Java 21** as the project JDK.
3. Ensure MySQL 8 is running and `DB_PASSWORD` is configured in your user environment (or integrated terminal).
4. Open [AiHubApplication.java](src/main/java/com/aicreator/aihub/AiHubApplication.java) and click **Run** / **Debug** above `main(String[] args)`, **or** open the VS Code Integrated Terminal (`Ctrl + ~`) and run:

```powershell
.\mvnw.cmd spring-boot:run
```

### Option 3: Windows One-Click Scripts

- **Start:** Double-click `Start-AI-Hub.bat` (or run `.\scripts\Start-LocalAiHub.ps1 -InitializeAdmin -SeedSamples` for first-time interactive setup).
- **Stop:** Double-click `Stop-AI-Hub.bat` to stop the managed Java server cleanly without stopping MySQL.

### Application URLs

Once `Started AiHubApplication` appears in the console, open:

- **Homepage:** `http://localhost:8080/`
- **Tutorials Library:** `http://localhost:8080/tutorials`
- **AI Deals & Contact Shop:** `http://localhost:8080/deals`
- **Member Registration / Sign-in:** `http://localhost:8080/register` · `http://localhost:8080/login`
- **Member Profile / My Favorites:** `http://localhost:8080/profile` · `http://localhost:8080/favorites`
- **Administrator Portal:** `http://localhost:8080/admin` (redirects to `/admin/login`)

---

## Automated Testing & Actual Test Results

### Executing Tests

```powershell
# Default suite (64 active tests + 8 opt-in MySqlCrudTests skipped unless enabled)
.\mvnw.cmd test

# Full clean build + test + JAR verification
.\mvnw.cmd clean verify
```

To also run the isolated transactional `MySqlCrudTests` suite against `ai_hub_test`, prepare the test schema with `.\scripts\Setup-LocalMySql.ps1 -TestDatabase` and set `AIHUB_TEST_MYSQL=true` and `AIHUB_TEST_DB_PASSWORD` (see [docs/TEST_RESULTS.md](docs/TEST_RESULTS.md)).

### Actual Verified Results (December 27, 2026 — Isolated Clean Build)

Verified via `.\mvnw.cmd clean verify` in an isolated clean worktree (JDK `21.0.13.1`, Spring Boot `3.5.16`, Maven `3.9.16`, MySQL `8.0.45`):

- **Build Result:** `BUILD SUCCESS` (`target/ai-hub-0.0.1-SNAPSHOT.jar` repackaged cleanly)
- **Test Summary:** **72 tests total — 64 executed & passed, 0 failures, 0 errors, 8 skipped** (`MySqlCrudTests` opt-in skipped when `AIHUB_TEST_MYSQL` is unset)

| Test Suite | Tests | Result | Scope Verified |
| --- | ---: | --- | --- |
| `AdminDashboardTests` | 5 | Passed | Dashboard stats, member directory, admin search/filter, `UserService` member sorting |
| `AdminInitializerTests` | 3 | Passed | First-admin bootstrap policy (12–72 UTF-8 bytes), skip rules, concurrent insert guard |
| `AiHubDatabaseTests` | 1 | Passed | Live read-only JDBC connection to MySQL 8 `ai_hub_db` |
| `AuthSecurityTests` | 3 | Passed | Password strength edge cases, admin/user username collision, `NavigationModelAdvice` states |
| `CatalogBackfillTests` | 3 | Passed | Startup backfill idempotency across tutorials and verified deals |
| `FavoriteTutorialTests` | 4 | Passed | Bookmark CRUD, duplicate prevention, `ROLE_USER` enforcement, single-query lookups, open-redirect blocking |
| `MediaLinksTests` | 11 | Passed | YouTube/TikTok embed normalization, HTTPS validation, local media/logo sanitization |
| `ModelUnitTests` | 2 | Passed | `AiDeal` USD pricing/badge helpers and `Tutorial.isNewRelease()` / tool list parsing |
| `ProfileAccountTests` | 6 | Passed | Profile updates, password change validation & field clearing, empty-name avatar guard |
| `SearchFilterPaginationTests` | 4 | Passed | Tutorial & AI Deal search, filters, sorting, pagination clamping, and `PageMeta` |
| `ShopContactTests` | 3 | Passed | `AI TOOLIFY` shop config, Telegram link validation, QR asset detection |
| `ToolLogoRegistryTests` | 4 | Passed | Tool badge & official logo resolution and fallback behavior |
| `TutorialGuideCatalogTests` | 2 | Passed | Tutorial #02 rich guide integrity (chapters, 9 steps, HTTPS links, bilingual lyrics, FAQ) |
| `WebFlowTests` | 13 | Passed | Public routes, security headers, 400 error handling, clean-clone video fallback, auth/CSRF/403 |
| `MySqlCrudTests` | 8 | Opt-in (`Skipped` by default) | Isolated transactional CRUD on `ai_hub_test` when `AIHUB_TEST_MYSQL=true` |

---

## Troubleshooting

| Symptom | Cause | Fix |
| --- | --- | --- |
| `Could not resolve placeholder 'DB_PASSWORD'` | `DB_PASSWORD` env var is not set in the current shell. | Set `$env:DB_PASSWORD` (PowerShell) or `export DB_PASSWORD=...` (macOS/Linux) before launching. |
| `Communications link failure` on port `3306` | MySQL 8 service is stopped. | Start `MySQL80` (`net start MySQL80` on Windows, `brew services start mysql` on macOS, `sudo systemctl start mysql` on Linux). |
| `Port 8080 was already in use` | Another server or previous AI Hub instance is running. | Run `Stop-AI-Hub.bat` or override the port with `--server.port=8081`. |
| `invalid target release: 21` | `JAVA_HOME` points to an older JDK. | Install JDK 21 and set `JAVA_HOME` / `PATH` to JDK 21 (`java -version` should report `21.x`). |

---

## Website Screenshots

| Homepage (Desktop Light) | Homepage (Desktop Dark) |
| --- | --- |
| ![Homepage Light](docs/screenshots/home-light.png) | ![Homepage Dark](docs/screenshots/home-dark.png) |

| AI Deals Directory | Tutorial Detail |
| --- | --- |
| ![AI Deals](docs/screenshots/deals-desktop.png) | ![Tutorial Detail](docs/screenshots/tutorial-detail.png) |

| Member / Login View | Admin Dashboard |
| --- | --- |
| ![Login](docs/screenshots/login.png) | ![Admin Dashboard](docs/screenshots/admin-dashboard.png) |

---

## Known Limitations

- **Large Local `.mp4` Tutorial Videos Excluded from Git:** Two locally recorded `.mp4` walkthrough videos (`AI_Combo_Music_Video_Beginners_Guide.mp4`, ~56.3 MB, and `Using_AI_Combo_to_Create_Chinese_Music_for_Beginners.mp4`, ~46.8 MB) are excluded via `*.mp4` in `.gitignore` to keep the Git repository lightweight and within GitHub storage best practices. In a clean clone without those files, Tutorial #01 and Tutorial #02 display a poster-backed fallback notice (with zero HTTP 404 errors) while preserving all workflow steps, prompts, audio preview (`yue_xia_xiang_si.mp3`), and interactive guides. Evaluators can either place local `.mp4` files in `src/main/resources/static/videos/` or assign YouTube/TikTok embed URLs via the Admin Dashboard.
- **Manually Curated AI Deal Pricing:** AI tool free tiers, student offers, and USD subscription prices are manually verified and updated via the Admin Dashboard rather than fetched from live vendor pricing APIs; each card shows its `Last verified` date and official source link.
- **Opt-In Write Integration Tests:** `MySqlCrudTests` requires a separate `ai_hub_test` database and `AIHUB_TEST_MYSQL=true` so default `mvnw test` runs never mutate the primary `ai_hub_db` schema.

---

## Future Improvements

- Host demo tutorial videos via **GitHub Releases** or **unlisted YouTube embeds** so every cloned instance plays video previews out of the box without bloating Git history.
- Add email verification and password-reset flows for member accounts.
- Add tutorial comments/ratings and user-submitted AI workflow proposals with admin moderation.
- Add Flyway or Liquibase versioned database migrations for production deployments.
- Add a Spring Boot Actuator health endpoint and Docker Compose setup (`app` + `mysql`) for single-command container evaluation.

---

## Additional Documentation

- [Project Architecture](docs/PROJECT_ARCHITECTURE.md)
- [Database Design](docs/DATABASE_DESIGN.md)
- [Sample Sources & Pricing Notes](docs/SAMPLE_SOURCES.md)
- [Test Results](docs/TEST_RESULTS.md)
- [Demo Guide](docs/DEMO_GUIDE.md)
- [Progress Report](docs/PROGRESS_REPORT.md)

---

## Third-Party Trademarks & License Notice

- **Bootstrap 5.3.8** is included under the MIT License ([bootstrap-LICENSE.txt](src/main/resources/static/vendor/bootstrap-LICENSE.txt)).
- **DM Sans** font is included under the SIL Open Font License ([OFL.txt](src/main/resources/static/fonts/OFL.txt)).
- **Third-Party Trademarks:** All third-party AI tool names, product names, and brand logos in `src/main/resources/static/images/logos/` are the trademarks and property of their respective owners. They are used solely for non-commercial educational identification in this university project, with no affiliation, sponsorship, or endorsement implied.
