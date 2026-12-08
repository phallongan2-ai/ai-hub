# AI Hub architecture

AI Hub is a Spring MVC application in one Java 21 JVM. Tomcat receives HTTP requests, Thymeleaf renders HTML on the server, and MySQL 8 persists data across restarts. Browser JavaScript handles prompt copying and delete confirmation.

## Follow a search request

Searching for `Suno` with the `Music AI` filter sends `GET /?search=Suno&category=Music+AI`.

1. `HomeController.home` receives both parameters and calls `TutorialService.search`.
2. The service trims whitespace and passes the parameters to `TutorialRepository.search`. Spring Data JPA runs JPQL through Hibernate. It matches substrings in titles or tools, applies the category, and returns newest first. A percent sign in the search term is literal.
3. Hibernate maps the results to `Tutorial` objects, one per row in `tutorials`.
4. The controller adds `tutorials` and up to three featured deals to the MVC model and returns the `index` view.
5. Thymeleaf iterates with `th:each` and inserts escaped text with `th:text` in `templates/index.html`, then returns HTML.

An MVC `Model` serves the current rendering. A JPA `@Entity` describes persistent table data.

## Classes to inspect

Packages are under `src/main/java/com/aicreator/aihub`.

| Component | Responsibility |
| --- | --- |
| `AiHubApplication` | `@SpringBootApplication` enables auto-configuration and scans the root package and its children. The main method starts Tomcat. |
| HomeController, DealController, TutorialController, AuthController, ProfileController, NavigationModelAdvice | Handle public routes, member registration and sign-in, profiles, and role-aware navigation. GET displays pages. The registration POST uses `@Valid` and `BindingResult`. |
| `controller/AdminController` | Renders the dashboard and both sets of forms. POST handles writes. `@InitBinder` limits bound fields, `@Valid` runs Jakarta Validation, and `BindingResult` holds field errors. |
| TutorialService, AiDealService, UserService | Implement search, CRUD, and member registration, including password checks, duplicate detection, BCrypt hashing, and saving users. `@Transactional` groups writes. |
| Repositories | TutorialRepository, AiDealRepository, AdminRepository, and UserRepository extend `JpaRepository` for queries, duplicate checks, and persistence. |
| Tutorial, AiDeal, Admin, User, RegistrationForm | Entities map Java to SQL with `@Entity`, `@Table`, and `@Column`. The registration DTO validates form input. |
| `service/MediaLinks` | Validates URIs, builds iframe URLs from valid YouTube or TikTok IDs, and supplies external viewing links, including for legacy watch URLs. |
| SecurityConfig, AiHubPrincipal, AdminInitializer | Separate security chains protect admin and member routes, verify BCrypt credentials, enforce roles, and initialize the first administrator. |
| `config/SampleDataInitializer` | Seeds empty content tables when enabled. A transaction and database-specific named lock coordinate concurrent starts. |

## Route map

| HTTP | Route | Purpose |
| --- | --- | --- |
| GET | `/` | Search by tutorial title or tool, filter by Video AI or Music AI, and browse featured deals. |
| GET | `/tutorials/{id}` | View video, tools, steps, and prompt. Unknown IDs return HTTP 404. |
| GET | `/deals` | Search by tool name and filter by Video, Music, or Voice. |
| GET, POST | `/register` | Display the form and create a member account with `ROLE_USER`. |
| GET, POST | `/login` | Member sign-in with username or email. |
| POST | `/logout` | Sign out through the navigation or profile. |
| GET | `/profile` | View the signed-in account. |
| GET, POST | `/admin/login` | Display the administrator form and submit credentials. |
| GET | `/admin` | View tutorial and deal counts. |
| GET | `/admin/tutorials`, `/admin/deals` | View admin lists. |
| GET, POST | `/admin/tutorials/new`, `/admin/deals/new` | Display a blank form and create a record. |
| GET, POST | Either admin list path plus `/{id}/edit` | Load the record and save edits. |
| POST | Either admin list path plus `/{id}/delete` | Delete after UI confirmation. |
| POST | `/admin/logout` | End the administrator session. |

## Create a tutorial

1. Spring Security redirects guests visiting `/admin` to sign-in. Successful authentication is stored in the HTTP session.
2. Thymeleaf binds the form to `tutorial` with `th:field`, sets the submit URL with `th:action`, and includes a CSRF token in the POST.
3. Spring checks the token, authorization, field constraints, and embed URL. On failure, the controller renders the submitted values and field errors.
4. The service saves valid data in a transaction. The controller redirects to the list with a one-time success flash message. Refreshing the list issues a GET.
5. After commit, the homepage and detail page can read the record. `spring.jpa.open-in-view=false` keeps database reads in the service layer.

## Browser behavior

`src/main/resources/static/js/main.js` copies prompts with the Clipboard API. If unavailable or denied, it selects the text and tries a fallback. If that fails, it displays manual copy instructions. It also asks for confirmation before submitting a deletion. The server enforces authorization and validates the data.

For the demo, filter a tutorial and follow the same term through HomeController.java, TutorialService.java, TutorialRepository.java, and templates/index.html to trace HTTP handling, business logic, the query, and HTML rendering.
