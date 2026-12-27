# AI Hub Testing Guide

AI Hub uses four complementary verification layers to ensure correctness without modifying your primary `ai_hub_db` MySQL database during test runs.

## 1. Default Maven Verification Suite (Recommended)

Run from the `ai-hub` root directory:

```powershell
.\mvnw.cmd test
# Or full clean compile + test + JAR repackaging:
.\mvnw.cmd clean verify
```

On macOS / Linux, replace `.\mvnw.cmd` with `./mvnw`.

### What Runs Automatically (`32` Test Suites, `107` Test Cases)
- **Unit & Validation Tests:** `TutorialServiceTests`, `AiDealServiceTests`, `ModelUnitTests`, `PrincipalAndEntityTests`, `MediaLinksTests`, `ToolLogoRegistryTests`, `AdminInitializerTests`, `CatalogBackfillTests`, `CatalogAndMigrationTests`, `TutorialGuideCatalogTests`, `AuthSecurityTests`, `FormValidationTests`, `EntityValidationTests`.
- **MockMvc Web, Auth, Error & Accessibility Tests:** `WebFlowTests`, `AdminDashboardTests`, `AdminCrudControllerTests`, `AuthControllerTests`, `ProfileAccountTests`, `ProfileControllerEdgeTests`, `FavoriteTutorialTests`, `SearchFilterPaginationTests`, `TutorialDetailNavigationTests`, `HomeControllerTests`, `ShopContactTests`, `ErrorHandlingTests`, `AccessibilityViewTests`.
- **Isolated H2 Repository Integration Tests (`@DataJpaTest` in `MODE=MySQL`):** `TutorialRepositoryTests`, `AiDealRepositoryTests`, `UserAndAdminRepositoryTests`, `FavoriteTutorialRepositoryTests`. H2 is configured strictly with `<scope>test</scope>` and is never packaged in the production JAR.
- **Live MySQL 8 Read-Only Connectivity Test:** `AiHubDatabaseTests` runs when `DB_PASSWORD` is set in your environment, opening a read-only connection (`ddl-auto=none`, all initializers disabled) to verify MySQL 8 and `ai_hub_db`.

## 2. Opt-In MySQL Write/CRUD Integration Suite (`MySqlCrudTests`)

The 8 transactional tests in `MySqlCrudTests` target a dedicated `ai_hub_test` schema so primary `ai_hub_db` records are never touched:

```powershell
.\scripts\Setup-LocalMySql.ps1 -TestDatabase
$env:AIHUB_TEST_MYSQL = 'true'
$env:AIHUB_TEST_DB_PORT = '3306'
$env:AIHUB_TEST_DB_PASSWORD = '<aihub_test_user-password>'
.\mvnw.cmd test '-Dtest=MySqlCrudTests'
```

## 3. End-to-End Chrome Browser QA Scripts (Playwright)

With AI Hub running locally on `http://localhost:8080` (or another port via `BASE_URL`), run the Playwright suites using Node.js and locally installed Google Chrome:

- **Comprehensive Read-Only Quality, Security Header, Accessibility & Responsive Suite:**

```powershell
$env:BASE_URL = 'http://127.0.0.1:8080'
node .\scripts\check-e2e-quality.cjs
```

- **Interactive Browser & Screenshot Regression Suite (set `SKIP_SCREENSHOTS=true` to avoid modifying `docs/screenshots/`):**

```powershell
$env:BASE_URL = 'http://localhost:8080'
$env:SKIP_SCREENSHOTS = 'true'
node .\scripts\check-browser.cjs
```

- **Theme First-Paint & Persistence Check (`Light`, `Dark`, `System`):**

```powershell
node .\scripts\check-theme.cjs
```
