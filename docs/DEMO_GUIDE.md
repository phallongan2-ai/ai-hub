# Six-minute AI Hub demonstration

**Preparation.** Start the JAR as described in the README. Open the homepage and MySQL Workbench in separate windows. Use a demo database for CRUD. Check connectivity for embedded videos. The JAR includes the interface, Bootstrap, images, and fonts.

| Time | Demonstration | Talking points |
| --- | --- | --- |
| 0:00–1:00 | Open the homepage, showcase `Pinned #01` and `Pinned #02`, filter by `Music AI`, search for a title or AI tool on `/tutorials`, and test pagination + `Clear Filters`. | One GET carries search, category, AI tool, sort, and page parameters. The repository queries MySQL and Thymeleaf renders the cards cleanly. |
| 1:00–2:00 | Open Tutorial #02 (`Using AI Combo to Create Chinese Music for Beginners`). Show the audio preview, bilingual lyrics + **Copy Lyrics**, **Copy Prompt**, completion checklist, and an embedded YouTube tutorial. | The server validates embed hosts and local media assets. JavaScript uses the Clipboard API with a fallback and saves checklist progress locally. |
| 2:00–3:00 | Browse `/deals`, test **Free Forever**, **Student Offers**, and **Cheapest Plans** (USD `$`), inspect `AI TOOLIFY` Contact Shop + Telegram QR modal, and sign in as a member to bookmark a tutorial into `/favorites` and edit `/profile`. | Prices are standardized in USD (`$`). `ROLE_USER` sessions are isolated from `/admin/**`, and bookmark saves are deduplicated via a MySQL unique constraint. |
| 3:00–5:00 | Visit `/admin` as a guest (redirected), sign in as `ROLE_ADMIN`, review live dashboard stats and `/admin/users`, create/edit/pin/delete a demo tutorial or AI Deal, and sign out. | Separate Spring Security filter chains protect `/admin/**`, BCrypt verifies passwords, CSRF tokens protect all POST actions, and delete confirmation guards records. |
| 5:00–6:00 | Run the SQL queries below in MySQL Workbench or VS Code SQLTools, and walk through `TutorialController`, `TutorialService`, `TutorialRepository`, and `Tutorial.java` in VS Code or IntelliJ IDEA. | Trace the full MVC flow from HTTP request → controller → service → JPA repository → MySQL → Thymeleaf HTML. |

```sql
USE ai_hub_db;
SHOW TABLES;
SELECT id, title, category, featured, pin_order, created_at FROM tutorials ORDER BY featured DESC, pin_order ASC, created_at DESC;
SELECT id, tool_name, category, free_access_type, cheapest_price FROM ai_deals ORDER BY tool_name;
SELECT COUNT(*) AS administrator_count FROM admins;
SELECT COUNT(*) AS member_count FROM users;
SELECT COUNT(*) AS favorite_count FROM favorite_tutorials;
```

**Demo records.** Reuse an embed URL from a sample tutorial. Enter one step per line, add a short prompt, and save. To demonstrate validation, enter an HTTPS URL from an unsupported video site. The form retains your input and shows the error beside the field.

**Possible examiner questions**

- *Why separate services and repositories?* Services define how to create and update content. Repositories query and persist entities, giving public and admin pages a common way to read records.
- *Do edits survive a restart?* Committed transactions stay in MySQL. Hibernate uses update mode. The sample loader requires an explicit flag and an empty target table.
- *Why validate twice?* Browser feedback catches mistakes early. Server-side checks also apply to direct HTTP requests before data reaches MySQL.
- *Are these the lowest market prices?* They are reference prices for the source, platform, and terms in each guide. Consult [sample sources](SAMPLE_SOURCES.md) for details.
