# AI Hub progress report, December 5, 2026

**Phal Longan · Student ID 202400159 · Project 1 · Supervisor Nguyễn Thị Kim Anh · Due December 13, 2026**

The JAR ran on Java 21 with the permanent Windows MySQL80 service at `localhost:3306/ai_hub_db`, using `aihub_user@localhost` and `DB_PASSWORD`. Verification covered public pages, admin CRUD, the `Start-AI-Hub.bat` and `Stop-AI-Hub.bat` launchers, and the demonstration data.

## Comparison with the submitted report

The December 1 report selected two core features, Java 21, Spring Boot, MySQL, and MVC. Page 3 identified `tutorials`, `ai_deals`, and `admins`. Page 4 scheduled models and repositories for December 2–6, web and CRUD for December 7–10, and sample entry, testing, and rehearsal for December 11–13. Work on December 4 continued the Phase 1 Maven project. Submitted Week 1 Progress Report (pages 3–4)

## Results by phase

| Phase | Status | Verification |
| --- | --- | --- |
| 1. Environment and connection | **COMPLETED** | JDK 21.0.13.1, Maven Wrapper 3.9.16, Spring Boot 3.5.16. Tomcat served the JAR at `127.0.0.1:8080`. It connected to MySQL80 8.0.45 on port 3306 with `aihub_user@localhost`, `ai_hub_db`, and the Windows User `DB_PASSWORD`. |
| 2. Models and repositories | **COMPLETED** | Verified the three core tables in `ai_hub_db`, nullable whole-VND `DECIMAL(15,0)` prices, and unique `admins.username`. Create, read, update, and delete tests passed against isolated `ai_hub_test`. |
| 3. Public pages | **COMPLETED** | Home, deals, and tutorial detail returned HTTP 200. The repository handled search and category filters. Empty states, video URL checks, and external viewing links were present. |
| 4. Administration | **COMPLETED** | Verified sign-in, sign-out, authorization, CSRF, delete confirmation, forms for both content types, CRUD, and validation. The BCrypt hash survived restart. |
| 5. Interface | **COMPLETED** | The JAR included Bootstrap, fonts, images, and UI code. Layouts were checked on desktop, tablet, and mobile. Six Chrome screenshots covered desktop and mobile home, tutorial detail, deals, sign-in, and dashboard. |
| 6. Sample content | **COMPLETED** | MySQL on port 3306 held 5 tutorials (3 Video AI, 2 Music AI), 10 deals (5 Video, 3 Music, 2 Voice), and one admin with a 60-character BCrypt hash. Four Vietnamese iOS monthly prices had sources. Six VND prices were unverified. |
| 7. Testing | **COMPLETED** | Surefire passed 20/20 with isolated CRUD enabled and 17/17 default tests with `.\mvnw.cmd clean verify` on MySQL80 port 3306. Chrome passed 10/10 scenarios. Additional checks covered UI CRUD, **Free** for a zero price, and persistence across a stop and restart. [Test results](TEST_RESULTS.md) |

## Delivered files

Paths are relative to `ai-hub`. The build produces `target/ai-hub-0.0.1-SNAPSHOT.jar`.

| File group | Contents and purpose |
| --- | --- |
| Maven and configuration | `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`, `.gitignore`, `README.md`, and `src/main/resources/application.properties`. The project retains the Phase 1 wrapper and datasource. Security and Validation support sign-in and forms. |
| Entry point and data | `src/main/java/com/aicreator/aihub/AiHubApplication.java` starts the app. The model and repository packages include Tutorial, AiDeal, Admin, and their repositories. |
| Requests and application logic | Controllers include HomeController, TutorialController, DealController, and AdminController. Services include TutorialService, AiDealService, and MediaLinks. Configuration includes SecurityConfig, AdminInitializer, and SampleDataInitializer. |
| Templates | `src/main/resources/templates/` contains index, deals, detail, error, and shared fragments. The admin templates include sign-in, dashboard, two lists, and two forms. `messages.properties` provides validation messages. |
| Static assets | `src/main/resources/static/` includes `css/style.css`, `js/main.js`, images, fonts, and Bootstrap with its license. |
| Tests and tools | The test package contains AiHubDatabaseTests, MediaLinksTests, MySqlCrudTests, and WebFlowTests. The two batch launchers start and stop AI Hub. The scripts directory contains Manage-AIHub.ps1, Setup-LocalMySql.ps1, Start-LocalAiHub.ps1, Copy-AdminPassword.ps1, and check-browser.cjs for operation, credentials, and browser checks. |
| Documentation and screenshots | [MVC architecture](PROJECT_ARCHITECTURE.md), [database design](DATABASE_DESIGN.md), [sample sources](SAMPLE_SOURCES.md), [test results](TEST_RESULTS.md), [demo guide](DEMO_GUIDE.md), this report, and [screenshots](screenshots/). |

## Remaining work before submission

1. Rehearse the six-minute demo on the presentation network to check YouTube playback. Recheck sources for changes in prices or free-plan terms. [Demo guide](DEMO_GUIDE.md)
2. To reproduce the historical 20-test run on permanent MySQL80 port 3306, run `.\scripts\Setup-LocalMySql.ps1 -TestDatabase -Initialize` with a MySQL administrator to provision `ai_hub_test` and `aihub_test_user`. At this stage, default Maven verification passed 17/17 using `ai_hub_db` on port 3306.
