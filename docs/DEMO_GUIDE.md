# Six-minute AI Hub demonstration

**Preparation.** Start the JAR as described in the README. Open the homepage and MySQL Workbench in separate windows. Use a demo database for CRUD. Check connectivity for embedded videos. The JAR includes the interface, Bootstrap, images, and fonts.

| Time | Demonstration | Talking points |
| --- | --- | --- |
| 0:00–1:00 | Open the homepage, filter by Music AI, search for part of a title, then try an unmatched term. | One GET carries both filters. The repository queries MySQL and Thymeleaf renders the resulting cards. |
| 1:00–2:00 | Open a tutorial. Show its steps, tools, video, and original source link. Click **Copy prompt** and paste into an editor. | The server validates the video host and path. JavaScript uses the Clipboard API with a fallback. |
| 2:00–3:00 | Find CapCut in AI Deals and inspect its free-access terms and optional paid upgrade. Compare it with a paid-only tool (such as Pika), then filter by Voice. | Prices are in USD ($). Unknown prices use NULL. Each guide explains free-plan terms and cites an official source. |
| 3:00–5:00 | Visit /admin as a guest. Sign in, create a tutorial called “Demo”, edit its prompt, and find it in the public library. Add a deal with a blank price, then edit the price. Delete both demo records and sign out. | Spring Security protects the routes, BCrypt verifies the password, and POST forms carry CSRF tokens. Cancel the first delete confirmation to demonstrate the safeguard. |
| 5:00–6:00 | Run the query below in Workbench. Open the corresponding controller, service, repository, and entity in IntelliJ. | Trace the data from Java to SQL and back to HTML. |

```sql
USE ai_hub_db;
SHOW TABLES;
SELECT title, category, created_at FROM tutorials ORDER BY created_at DESC;
SELECT tool_name, category, cheapest_price FROM ai_deals ORDER BY tool_name;
SELECT COUNT(*) AS administrator_count FROM admins;
```

**Demo records.** Reuse an embed URL from a sample tutorial. Enter one step per line, add a short prompt, and save. To demonstrate validation, enter an HTTPS URL from an unsupported video site. The form retains your input and shows the error beside the field.

**Possible examiner questions**

- *Why separate services and repositories?* Services define how to create and update content. Repositories query and persist entities, giving public and admin pages a common way to read records.
- *Do edits survive a restart?* Committed transactions stay in MySQL. Hibernate uses update mode. The sample loader requires an explicit flag and an empty target table.
- *Why validate twice?* Browser feedback catches mistakes early. Server-side checks also apply to direct HTTP requests before data reaches MySQL.
- *Are these the lowest market prices?* They are reference prices for the source, platform, and terms in each guide. Consult [sample sources](SAMPLE_SOURCES.md) for details.
