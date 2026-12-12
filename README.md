# AI Hub — Project 1

**Phal Longan · 202400159 · Hanoi University of Science and Technology**  
Supervisor: Nguyễn Thị Kim Anh · Contact: `phallongan2@gmail.com`

**AI Hub** is a Java Spring Boot web application that helps creators combine AI tools to build videos and music, discover verified free AI access options, and compare affordable AI subscription upgrades in USD (`$`).

---

## Latest Development Update

- **Date:** December 12, 2026
- **Milestone:** **Security Hardening, Performance Optimization & Documentation Polish** — Added HTTP security headers (`X-Frame-Options: SAMEORIGIN`, `Referrer-Policy: strict-origin-when-cross-origin`, `HttpOnly`/`SameSite=Lax` session cookies), gzip compression, 7-day static asset caching, disabled verbose SQL logging, and updated project documentation alongside the Dec 9–11 features (Tutorial Bookmarks & `/favorites`, Advanced Search/Filter/Sort/Pagination, and Admin Dashboard statistics + `/admin/users` member directory).
- **Commit History:** [View commits on `main`](https://github.com/phallongan2-ai/ai-hub/commits/main)

---

## Main Website Features

- **AI Combination Tutorials (`/`, `/tutorials`, `/tutorials/{id}`):** Searchable tutorial library with category & AI-tool filters, sorting, pagination (`3` per page), embedded YouTube/TikTok video previews, step-by-step workflows, one-click prompt copying, and member bookmarking.
- **AI Deals & Free Access Directory (`/deals`):** Verified directory of AI tools across `Video AI`, `Music AI`, and `Voice AI` with filters for `Free Forever`, `Free Credits`, `Free Trial`, `Student Offers`, and `Cheapest Plans`, price/name sorting, pagination (`6` per page), and `AI TOOLIFY` Contact Shop.
- **Member Accounts (`/register`, `/login`, `/profile`, `/favorites`):** Guest browsing for all public content, member registration (`ROLE_USER`) with validation and BCrypt password hashing, sign-in via username or email, profile editing, secure password change, and a dedicated **My Favorites** page.
- **Administrator Portal (`/admin`, `/admin/login`, `/admin/users`):** Role-protected (`ROLE_ADMIN`) dashboard with live database statistics, read-only **Members** directory, searchable/filterable Tutorials & AI Deals management, full CRUD, CSRF protection, and input validation.
- **Light / Dark Theme & Responsive UI:** Bootstrap 5 interface with persistent theme switching and mobile-ready navigation.

---

## Technology Stack

| Layer | Technology |
| --- | --- |
| **Language & Runtime** | Java 21 (JDK 21) |
| **Framework** | Spring Boot 3.5.16 (Web MVC, Thymeleaf, Spring Data JPA, Spring Security, Validation) |
| **Database** | MySQL 8.x (`ai_hub_db`, `utf8mb4`) |
| **Frontend** | Thymeleaf, Bootstrap 5, Custom CSS, Vanilla JavaScript |
| **Build Tool** | Maven Wrapper 3.9.16 (`mvnw` / `mvnw.cmd`) |
| **Testing** | JUnit 5, Spring Boot Test, Spring Security Test, MockMvc |

---

## MVC Architecture

AI Hub follows a standard Spring Boot layered MVC architecture under `src/main/java/com/aicreator/aihub`:

- **Models / Entities (`model/`):** `Tutorial`, `AiDeal`, `Admin`, `User`, and DTO `RegistrationForm`.
- **Repositories (`repository/`):** `TutorialRepository`, `AiDealRepository`, `AdminRepository`, and `UserRepository` extending `JpaRepository` with custom JPQL search and filter queries.
- **Services (`service/`):** `TutorialService`, `AiDealService`, `UserService`, and `MediaLinks` encapsulating transactional business logic, validation, and embed URL sanitization.
- **Controllers (`controller/`):** `HomeController`, `TutorialController`, `DealController`, `AuthController`, `ProfileController`, `AdminController`, and `NavigationModelAdvice`.
- **Security & Configuration (`config/`):** `SecurityConfig` (separate security filter chains for `/admin/**` and public/member routes), `AiHubPrincipal`, `AdminInitializer`, and `SampleDataInitializer`.
- **Views (`src/main/resources/templates/`):** Server-rendered Thymeleaf templates (`index.html`, `tutorials.html`, `detail.html`, `deals.html`, `login.html`, `register.html`, `profile.html`, and `admin/*`).

For more details, see [docs/PROJECT_ARCHITECTURE.md](docs/PROJECT_ARCHITECTURE.md).

---

## Database Design

AI Hub uses MySQL 8 (`ai_hub_db`) with Hibernate schema management (`spring.jpa.hibernate.ddl-auto=update`):

| Table | Purpose |
| --- | --- |
| `tutorials` | Stores AI combination tutorials (`title`, `category`, `video_embed_url`, `tools_used`, `prompt_text`, `steps_content`, `created_at`). |
| `ai_deals` | Stores AI tool access guides (`tool_name`, `category`, `logo_url`, `free_access_type`, `has_free_trial`, `has_student_offer`, `student_offer_details`, `free_limitations`, `free_method`, `cheapest_price`, `optional_paid_price`, `deal_link`, `last_verified_date`). |
| `admins` | Stores administrator accounts (`username`, BCrypt `password_hash`) with `ROLE_ADMIN`. |
| `users` | Stores registered member accounts (`full_name`, `username`, `email`, BCrypt `password_hash`, `created_at`) with `ROLE_USER`. |

For full column definitions and inspection queries, see [docs/DATABASE_DESIGN.md](docs/DATABASE_DESIGN.md).

---

## Installation Requirements

- **Java Development Kit:** JDK 21
- **Database:** MySQL Server 8.x & MySQL CLI client
- **Build Tool:** Included Maven Wrapper (`.\mvnw.cmd` on Windows, `./mvnw` on macOS/Linux)
- **IDE (optional):** IntelliJ IDEA (open `ai-hub` as a Maven project with Project SDK set to JDK 21)

---

## MySQL Configuration

1. Ensure MySQL Server 8.x is running on `localhost:3306`.
2. On Windows, run the included MySQL setup script from the `ai-hub` directory:

```powershell
.\scripts\Setup-LocalMySql.ps1 -Initialize
```

This creates the `ai_hub_db` database and `aihub_user@localhost` (if not already present), verifies required privileges, and configures the `DB_PASSWORD` user environment variable.

Alternatively, you can create the database and user manually in MySQL:

```sql
CREATE DATABASE IF NOT EXISTS ai_hub_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'aihub_user'@'localhost' IDENTIFIED BY '<your-strong-password>';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON ai_hub_db.* TO 'aihub_user'@'localhost';
```

---

## Environment Variable Configuration

Never hardcode passwords or secrets in `application.properties` or commit them to Git. See [src/main/resources/application.properties.example](src/main/resources/application.properties.example) for a safe placeholder template. Configure the following environment variables before running the application:

| Variable | Required | Description |
| --- | --- | --- |
| `DB_PASSWORD` | Yes | Password for the `aihub_user@localhost` MySQL account (read by `spring.datasource.password=${DB_PASSWORD}`). |
| `AIHUB_ADMIN_USERNAME` | First run only | Initial `ROLE_ADMIN` username when the `admins` table is empty. |
| `AIHUB_ADMIN_PASSWORD` | First run only | Initial `ROLE_ADMIN` password (12–72 UTF-8 bytes) when the `admins` table is empty. |
| `AIHUB_SEED_SAMPLES` | Optional (`false`) | Set to `true` on an empty database to seed sample tutorials and verified AI deals. |
| `AIHUB_TEST_MYSQL` | Testing only | Set to `true` to enable isolated write/CRUD integration tests against `ai_hub_test`. |
| `AIHUB_TEST_DB_PASSWORD` | Testing only | Password for `aihub_test_user@localhost` when `AIHUB_TEST_MYSQL=true`. |

---

## Application Startup Instructions

### Option 1: Windows One-Click Launchers

- **Start:** Double-click `Start-AI-Hub.bat` in `ai-hub`. It checks MySQL, builds the JAR if needed, starts the server on `http://localhost:8080`, and opens your browser.
- **Stop:** Double-click `Stop-AI-Hub.bat` to stop the managed Java process without stopping MySQL.

### Option 2: Manual Startup via PowerShell / CLI

From the `ai-hub` project root:

```powershell
# Verify Java & Maven Wrapper
java -version
.\mvnw.cmd -v

# Build and verify the JAR
.\mvnw.cmd clean verify

# First-time launch (creates initial admin and seeds sample content)
.\scripts\Start-LocalAiHub.ps1 -InitializeAdmin -SeedSamples

# Subsequent launches
.\scripts\Start-LocalAiHub.ps1
# Or directly with DB_PASSWORD set in your environment:
java -jar .\target\ai-hub-0.0.1-SNAPSHOT.jar
```

Once `Started AiHubApplication` appears, open:
- Homepage: `http://localhost:8080/`
- AI Deals: `http://localhost:8080/deals`
- Member Sign-in: `http://localhost:8080/login`
- Admin Dashboard: `http://localhost:8080/admin`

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

## Testing Instructions

Run the default JUnit test suite and packaging verification from `ai-hub`:

```powershell
.\mvnw.cmd test
# Or full verification build:
.\mvnw.cmd clean verify
```

To also run isolated MySQL CRUD integration tests (`MySqlCrudTests`) against `ai_hub_test`, set `AIHUB_TEST_MYSQL=true` and `AIHUB_TEST_DB_PASSWORD` (see [docs/TEST_RESULTS.md](docs/TEST_RESULTS.md) for full details and reproduction steps).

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
