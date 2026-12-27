# AI Hub test results

## Phase 2 QA, H2 repository & test coverage expansion, December 27, 2026

Verified inside an isolated development worktree (`feat/phase2-qa-coverage-20261227`) on Windows 11, OpenJDK `21.0.13.1`, Spring Boot `3.5.16`, Maven Wrapper `3.9.16`, test-scoped H2 (`MODE=MySQL`), and permanent `MySQL80` (`8.0.45`, port `3306`, `ai_hub_db`).

- **Maven (`.\mvnw.cmd clean verify`):** **`BUILD SUCCESS`** (`25.694 s`, **32 test suites**).
- **Automated Test Summary:** **107 tests total — 99 executed & passed, 0 failures, 0 errors, 8 skipped** (`MySqlCrudTests` opt-in skipped when `AIHUB_TEST_MYSQL` is unset):
  - **Repository Integration (`@DataJpaTest`, test-scoped H2 `MODE=MySQL`):** `TutorialRepositoryTests` (`3/3`), `AiDealRepositoryTests` (`2/2`), `UserAndAdminRepositoryTests` (`3/3`), `FavoriteTutorialRepositoryTests` (`2/2`).
  - **Live MySQL 8 Connectivity:** `AiHubDatabaseTests` (`1/1`, read-only against `localhost:3306/ai_hub_db`).
  - **Service, Model, Migration & Validation Unit Suites:** `TutorialServiceTests` (`2/2`), `AiDealServiceTests` (`2/2`), `ModelUnitTests` (`2/2`), `PrincipalAndEntityTests` (`2/2`), `FormValidationTests` (`2/2`), `EntityValidationTests` (`2/2`), `AdminInitializerTests` (`3/3`), `CatalogBackfillTests` (`3/3`), `CatalogAndMigrationTests` (`3/3`), `TutorialGuideCatalogTests` (`2/2`), `MediaLinksTests` (`11/11`), `ToolLogoRegistryTests` (`4/4`), `AuthSecurityTests` (`3/3`).
  - **MockMvc Controller, Auth, Error & Accessibility Suites:** `WebFlowTests` (`13/13`), `AdminDashboardTests` (`5/5`), `AdminCrudControllerTests` (`2/2`), `AuthControllerTests` (`2/2`), `ProfileAccountTests` (`6/6`), `ProfileControllerEdgeTests` (`2/2`), `FavoriteTutorialTests` (`4/4`), `SearchFilterPaginationTests` (`4/4`), `TutorialDetailNavigationTests` (`1/1`), `HomeControllerTests` (`1/1`), `ShopContactTests` (`3/3`), `ErrorHandlingTests` (`2/2`), `AccessibilityViewTests` (`2/2`).
- **Production JAR Isolation Check:** Verified `0` H2 entries inside repackaged `target/ai-hub-0.0.1-SNAPSHOT.jar` and `1` MySQL Connector/J driver entry.
- **MySQL 8 Live Browser Regression Verification:** Executed both `scripts/check-e2e-quality.cjs` (`28/28` passed) and updated `scripts/check-browser.cjs` against the freshly built JAR connected read-only to MySQL `8.0.45` `ai_hub_db`.

## Final clean-clone & submission readiness verification, December 27, 2026

Verified in an isolated temporary directory containing only the `145` GitHub-tracked files (`0` files from `target/`, `0` `.vscode/` files, `0` `.mp4` videos) on Windows 11, OpenJDK `21.0.13.1`, Spring Boot `3.5.16`, Maven Wrapper `3.9.16`, and permanent `MySQL80` (`8.0.45`, port `3306`, `ai_hub_db`).

- **Maven (`.\mvnw.cmd clean verify` in isolated clean copy):** `BUILD SUCCESS` (`34.760 s`, `41` main Java files + `10` test files compiled, clean `ai-hub-0.0.1-SNAPSHOT.jar` repackaged).
- **Automated Test Summary:** **58 tests total — 50 executed & passed, 0 failures, 0 errors, 8 skipped** (`MySqlCrudTests` opt-in skipped when `AIHUB_TEST_MYSQL` is unset):
  - `AdminDashboardTests`: 5/5 passed
  - `AiHubDatabaseTests`: 1/1 passed (live read-only JDBC connection to MySQL `8.0.45` `ai_hub_db`)
  - `FavoriteTutorialTests`: 4/4 passed
  - `MediaLinksTests`: 11/11 passed
  - `ProfileAccountTests`: 5/5 passed
  - `SearchFilterPaginationTests`: 4/4 passed
  - `ShopContactTests`: 3/3 passed
  - `ToolLogoRegistryTests`: 4/4 passed
  - `WebFlowTests`: 13/13 passed (including clean-clone missing-`.mp4` graceful fallback test)
  - `MySqlCrudTests`: 8 skipped (opt-in transactional CRUD suite on isolated `ai_hub_test`)
- **Clean-Clone Chrome Playwright Verification (`25/25` passed, `0` failed):**
  - Started the clean-clone JAR read-only (`--spring.jpa.hibernate.ddl-auto=none`, initializers/backfills disabled) against `ai_hub_db` without altering existing data (`1` admin, `7` tutorials, `12` deals).
  - Verified homepage (`34` decoded images, `Pinned #01` & `Pinned #02`, USD pricing, zero VND, zero console/HTTP errors), Light/Dark theme switch (`#theme-preference`), `/tutorials` search/case-insensitive filter/sort/pagination/empty state, clean-clone poster fallback on `/tutorials/8` and `/tutorials/9` with zero 404 requests, Tutorial #02 rich guide + `yue_xia_xiang_si.mp3` audio (`HTTP 200`), YouTube embed + Copy Prompt on `/tutorials/5`, `/deals` USD filters/sorting/pagination + `AI TOOLIFY` Contact Shop Telegram link and QR modal, `/login`, `/register`, `/admin/login`, guest redirects (`302`) on `/profile`, `/favorites`, `/admin`, `/admin/users`, and zero horizontal overflow at `1440px`, `768px`, and `390px`.

## USD Pricing Standardization verification, December 8, 2026

- **Maven (`.\mvnw.cmd clean verify`):** **30/30 passed, 0 failures, 0 errors, 0 skipped** (`AiHubDatabaseTests`: 1/1 on permanent `MySQL80` port `3306/ai_hub_db`, `MediaLinksTests`: 11/11, `MySqlCrudTests`: 7/7 on isolated `ai_hub_test` testing `DECIMAL(15,2)` USD CRUD, `Free · $0.00`, and ascending USD Cheapest Plans sort, `WebFlowTests`: 11/11).
- **Codebase & Database Audit:** `src/main/` and `ai_hub_db` (`ai_deals` + `tutorials`) verified to have **0** remaining references to `VND`, `VDN`, `VNĐ`, `₫`, or `Vietnamese Dong`. All `12` existing `ai_deals` records updated in-place (`DECIMAL(15,2)`) with verified Dec 8, 2026 USD pricing and preserved primary keys (`6` tutorials, `1` admin, `1` user intact; pre-migration backup saved outside workspace).
- **Chrome Playwright & Visual Verification:**
  - `scripts/check-browser.cjs`: **11/11 checks passed** across Light Mode, Dark Mode, and `390px`/`768px`/`1440px` layouts.
  - USD Playwright suite: verified `Free · $0.00`, `$19.99/month`, `$179.99/year`, `From $9.99/month`, `From $3.33/month`, `Dec 8, 2026`, zero VND on `/` and `/deals`, **Cheapest Plans** ascending USD order (`Vbee AIVoice $1.10 → Moises $3.33 → Google Flow $4.99 → ElevenLabs $5.00 → Pika $8.00 → Suno $8.00 → Adobe Firefly $9.99 → AIVA $11.95 → Runway $12.00 → CapCut $15.00 → Descript $16.00 → HeyGen $24.00`), Admin decimal USD CRUD (`2.49 → 4.50 → delete`), Light & Dark Mode rendering, and full persistence across `Stop-AI-Hub.bat` / `Start-AI-Hub.bat`.

## Free Access & AI Deals redesign verification, December 7, 2026

- **Maven (`.\mvnw.cmd clean verify`):** **25/25 passed, 0 failures, 0 errors, 0 skipped** (`AiHubDatabaseTests`: 1/1 on permanent `MySQL80` port `3306/ai_hub_db`, `MediaLinksTests`: 10/10 including logo validation, `MySqlCrudTests`: 5/5 on isolated `ai_hub_test` including new pricing fields, all 6 pricing filters, and free-first featured ordering, `WebFlowTests`: 9/9 including combined `search`/`category`/`pricing` forwarding).
- **Database upgrade (`ai_hub_db`, MySQL 8.0.45 on port 3306):** Safely added the new nullable pricing/verification columns to `ai_deals`, enriched all 10 existing tool records in-place (`id` 1–10), and added verified **Adobe Firefly** and **Descript** guides (12 tools total). Preserved all `5` tutorials, `1` admin, and `1` existing registered user.
- **Chrome Playwright verification (`scripts/check-browser.cjs` + deals upgrade checks):**
  - All existing `check-browser.cjs` scenarios passed in Light Mode and Dark Mode (`390px`, `768px`, `1440px` zero horizontal overflow).
  - Verified homepage **Free AI Tools & Best Deals** heading, free-first cards, decoded SVG logos (`12/12`), green **Get Free Access** buttons on free tools, neutral **Official Pricing** button on paid-only **Pika**, separate **Optional Paid Upgrade** blocks, **Free plan limitations**, **Student Offer** boxes, and `Last verified: Dec 7, 2026` dates.
  - Verified all 6 pricing filters (**All Tools**, **Free Forever**, **Free Credits**, **Free Trial**, **Student Offers**, **Cheapest Plans** sorted ascending `89,000 → 117,000 → 499,000 → 899,000 VND`), combined `pricing` + `category` (`Video AI` / `Music AI` / `Voice AI`) + `search` filtering, Light Mode & Dark Mode switching, and Admin AI Deal CRUD with new fields.

## Permanent installation verification, December 6, 2026

After a shutdown and restart, port 8080 refused HTTP connections because no process was serving the website. MySQL80 was still listening on port 3306. The initial configuration check found that the application schema and account had not yet been created on this service.

- `Start-AI-Hub.bat` launched the project JAR from `target` and confirmed HTTP 200 on the homepage. Starting again preserved the PID. Stop released port 8080 while MySQL80 kept running. Both batch files used the machine’s existing PowerShell execution policy.
- MySQL 8.0.45 confirmed that `aihub_user@localhost` connected to `ai_hub_db` on port 3306. It held five tutorials, ten deals, and one admin. The current version also includes the member `users` table.
- Chrome passed 10/10 UI scenarios. Home, deals, and admin sign-in returned HTTP 200. Authenticated requests to the admin dashboard and both lists returned 200. After sign-out, the dashboard redirected to sign-in.
- Maven Wrapper completed `clean verify` with **23/23 passed, zero failures, and zero skipped**. A source copy allowed the clean build to run while the site stayed online. All 222 unpacked JAR entries matched the running JAR. Write tests used a dedicated account and `ai_hub_test` on MySQL80.

To run the full suite in PowerShell from the project directory while the site is running:

```powershell
$env:DB_PASSWORD = [Environment]::GetEnvironmentVariable('DB_PASSWORD', 'User')
.\scripts\Setup-LocalMySql.ps1 -TestDatabase
$env:AIHUB_TEST_MYSQL = 'true'
$env:AIHUB_TEST_DB_PORT = '3306'
.\mvnw.cmd test
```

## Test run, December 5, 2026

**Updated December 5, 2026.** Windows 11, JDK 21.0.13.1, Spring Boot 3.5.16, Maven Wrapper 3.9.16, MySQL 8.0.45 (MySQL80 on port 3306).

**23/23 Maven tests passed with isolated CRUD enabled, 19/19 default tests passed on MySQL80, and Chrome passed 10/10 original scenarios and 13/13 member registration, sign-in, and authorization scenarios.** AiHubDatabaseTests used `aihub_user` and `DB_PASSWORD` for `localhost:3306/ai_hub_db`. MySqlCrudTests rolled transactions back on `ai_hub_test`.

## Maven results

| Suite | Passed | Coverage |
| --- | ---: | --- |
| AiHubDatabaseTests | 1 | Started Spring and obtained a real JDBC connection to MySQL 8 and `ai_hub_db` with DDL and both initializers disabled and read-only access. |
| MediaLinksTests | 9 | Accepted YouTube/TikTok embeds and legacy watch links, rejected invalid URLs, and checked HTTPS references. Each parameterized input counted once. |
| WebFlowTests | 9 | MockMvc covered public pages, filters and empty results, registration, sign-in, profile, HTTP 403 when members access admin routes, both roles’ sign-in/sign-out, CSRF, and form errors. |
| MySqlCrudTests | 4 | Used real repositories and MVC requests on `ai_hub_test` for tutorial/deal CRUD, member registration and sign-in, BCrypt, duplicate detection, and profiles. |
| **Total** | **23** | **0 failures · 0 errors · 0 skipped** |

Each CRUD test checks the database name, account, and MySQL version, then rolls back its transaction. Maven writes per-class reports to `target/surefire-reports/`.

## Chrome results

| # | Scenario | Observation |
| --- | --- | --- |
| 1 | Homepage | HTTP 200, at least five tutorial cards, featured deals, and decoded artwork. |
| 2 | Tutorial filters | Music AI combined with a title search, retained the category, and displayed the empty state for an unmatched term. |
| 3 | Detail and video | The detail page showed steps. Pressing play loaded a valid YouTube iframe and provided an original-source link. |
| 4 | Copy prompt | Chrome’s clipboard content matched the prompt exactly. |
| 5 | Copy fallback | The fallback worked without the Clipboard API. When both methods failed, text was selected and manual copy guidance appeared. |
| 6 | AI Deals | At least ten cards with HTTPS links. Voice combined with tool-name search and displayed the empty state correctly. |
| 7 | Layout | No horizontal overflow on home, deals, or details at 390 and 768 px. Desktop captures were 1440 × 960. |
| 8 | Guest admin access | Visiting `/admin` redirected to admin sign-in. |
| 9 | Admin session | Sign-in, dashboard, two lists, and two forms worked. Canceling deletion preserved the record count. Signing out protected the dashboard again. |
| 10 | Missing tutorial | An ID outside the dataset returned HTTP 404. |

Six browser screenshots show [desktop home](screenshots/home-desktop.png), [mobile home](screenshots/home-mobile.png), [tutorial detail](screenshots/tutorial-detail.png), [AI Deals](screenshots/deals-desktop.png), [sign-in](screenshots/login.png), and the [dashboard](screenshots/admin-dashboard.png).

**Chrome video playback.** After pressing **Watch demo video**, the CapCut player on `/tutorials/1` advanced from 3.24 to 7.56 seconds. Google Flow on `/tutorials/3` advanced from 3.86 to 8.17 seconds. Both players reported playback with sufficient buffered data. The source links matched the video IDs. All five videos returned oEmbed HTTP 200 with the expected IDs and channels. [Video sources](SAMPLE_SOURCES.md)

**Delivered JAR, December 5, 2026.** Maven clean verification passed 23/23 with isolated CRUD in 20.606 seconds. After changing `defaultSuccessUrl("/admin", true)` in SecurityConfig, the default run passed 19/19 enabled tests in 16.556 seconds, with four CRUD tests skipped because AIHUB_TEST_MYSQL was unset. This JAR passed all ten check-browser scenarios and thirteen checks for registration, duplicate usernames/emails, weak or mismatched passwords, failed and successful sign-in, profile, member access denied to admin (403), sign-out, admin CRUD, and member sign-in after a stop and restart.

## Data and restart checks, December 5, 2026 (MySQL80, port 3306)

Direct inspection found four tables in `ai_hub_db` and unique constraints on `admins.username`, `users.username`, and `users.email`. After testing member accounts and removing `qa_user_test`, the original five tutorials (3 Video AI, 2 Music AI), ten deals (5 Video, 3 Music, 2 Voice), and one admin (`admin`, 60-character BCrypt hash) remained. [Schema and count queries](DATABASE_DESIGN.md)

## Rerun Maven

**Default run.** Run the commands below in PowerShell from the project directory to test, compile, and package the JAR. With DB_PASSWORD available, JUnit checks the configured datasource. Without it, the connection test is skipped. Write tests require the separate opt-in flag.

```powershell
Set-Location '<path-to-ai-hub>'
.\mvnw.cmd clean verify
Get-ChildItem .\target\surefire-reports\*.txt | Get-Content
```

**Full integration run.** Use a dedicated MySQL 8 test database on loopback. Select the instance port, then prepare the test database and account on that instance. The SQL below is for first-time setup. Use the existing password for an existing account. MySQL displays a newly generated password in the local administrative session.

```sql
CREATE DATABASE IF NOT EXISTS ai_hub_db CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS ai_hub_test CHARACTER SET utf8mb4;
CREATE USER 'aihub_inspect_user'@'localhost' IDENTIFIED BY RANDOM PASSWORD;
CREATE USER 'aihub_test_user'@'localhost' IDENTIFIED BY RANDOM PASSWORD;
GRANT SELECT ON ai_hub_db.* TO 'aihub_inspect_user'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
  ON ai_hub_test.* TO 'aihub_test_user'@'localhost';
```

Leave the test schema’s admins table empty for the first-admin test. Open a new PowerShell session in `ai-hub` and run the following commands. Both password prompts mask input. The environment variables apply to that terminal and its Maven process.

```powershell
Set-Location '<path-to-ai-hub>'
function Read-QAPassword([string]$prompt) {
    $secret = Read-Host $prompt -AsSecureString
    try { return [Net.NetworkCredential]::new('', $secret).Password }
    finally { $secret.Dispose() }
}
$qaPort = [int](Read-Host 'Port of the dedicated MySQL instance')
$env:SPRING_DATASOURCE_URL = "jdbc:mysql://127.0.0.1:$qaPort/ai_hub_db"
$env:SPRING_DATASOURCE_USERNAME = 'aihub_inspect_user'
$env:DB_PASSWORD = Read-QAPassword 'Password for aihub_inspect_user'
$env:AIHUB_TEST_MYSQL = 'true'
$env:AIHUB_TEST_DB_PORT = [string]$qaPort
$env:AIHUB_TEST_DB_PASSWORD = Read-QAPassword 'Password for aihub_test_user'
try {
    .\mvnw.cmd clean verify
    if ($LASTEXITCODE -ne 0) { throw 'Maven verify failed.' }
    Get-ChildItem .\target\surefire-reports\*.txt | Get-Content
} finally {
    Remove-Item Env:AIHUB_TEST_DB_PASSWORD, Env:DB_PASSWORD, Env:AIHUB_TEST_MYSQL,
        Env:AIHUB_TEST_DB_PORT, Env:SPRING_DATASOURCE_URL, Env:SPRING_DATASOURCE_USERNAME -ErrorAction SilentlyContinue
}
```

## Rerun Chrome and capture screenshots

Start the demo JAR with five tutorials and ten deals on http://localhost:8080. Prepare an existing website administrator. Open a separate terminal in `ai-hub`. The script updates `docs/screenshots/`. This check requires Chrome and Playwright for Node.js.

On the project machine, use Playwright 1.62.1 from the verified runtime.

```powershell
Set-Location '<path-to-ai-hub>'
$qaRuntime = Join-Path $env:USERPROFILE '.cache\codex-runtimes\codex-primary-runtime\dependencies\node'
$env:NODE_PATH = Join-Path $qaRuntime 'node_modules'
$qaNode = Join-Path $qaRuntime 'bin\node.exe'
```

On another machine with Node.js, npm, and Chrome, the following commands can replace the three runtime configuration lines and install Playwright outside the project.

```powershell
$qaModules = Join-Path $env:TEMP ('aihub-browser-' + [guid]::NewGuid().ToString('N'))
npm.cmd install --prefix $qaModules --no-save --package-lock=false --ignore-scripts playwright@1.62.1
if ($LASTEXITCODE -ne 0) { throw 'Playwright installation failed.' }
$env:NODE_PATH = Join-Path $qaModules 'node_modules'
$qaNode = (Get-Command node.exe -ErrorAction Stop).Source
```

Supply existing website credentials in the test terminal and run the script. Leave both admin variables empty to run guest checks only.

```powershell
$env:AIHUB_ADMIN_USERNAME = Read-Host 'Demo website admin username'
$qaSecret = Read-Host 'Demo website admin password' -AsSecureString
try {
    $env:AIHUB_ADMIN_PASSWORD = [Net.NetworkCredential]::new('', $qaSecret).Password
    & $qaNode .\scripts\check-browser.cjs
    if ($LASTEXITCODE -ne 0) { throw 'Browser checks failed.' }
} finally {
    $qaSecret.Dispose()
    Remove-Item Env:AIHUB_ADMIN_USERNAME, Env:AIHUB_ADMIN_PASSWORD -ErrorAction SilentlyContinue
}
```
