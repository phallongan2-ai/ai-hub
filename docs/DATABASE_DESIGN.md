# Database design

AI Hub uses MySQL 8 and the `ai_hub_db` database. The original MVP has three tables: `tutorials`, `ai_deals`, and `admins`. The `users` table adds member accounts. Tutorials store tools and steps as text. Deals describe access conditions and reference prices. Administrators authenticate against `admins` with `ROLE_ADMIN`; members authenticate against `users` with `ROLE_USER`. These tables require no foreign keys between them.

Hibernate creates or updates the schema when `spring.jpa.hibernate.ddl-auto=update`. Java uses `Long` primary keys. `@Id` identifies the key and `@GeneratedValue(strategy = IDENTITY)` lets MySQL allocate it on insert.

## tutorials

| Column | MySQL type | Meaning |
| --- | --- | --- |
| `id` | BIGINT PRIMARY KEY AUTO_INCREMENT | ID in `/tutorials/{id}`. |
| `title` | VARCHAR(200) NOT NULL | Display and search title. |
| `category` | VARCHAR(32) NOT NULL | `Video AI`, `Music AI`, or `Music AI / Video AI`. |
| `description` | VARCHAR(600) NULL | Short tutorial summary shown on cards and detail pages. |
| `difficulty` | VARCHAR(24) NULL | `Beginner`, `Intermediate`, or `Advanced`. |
| `duration` | VARCHAR(24) NULL | Video duration label (e.g., `3:32`). |
| `estimated_time` | VARCHAR(64) NULL | Estimated workflow completion time (e.g., `25–35 minutes`). |
| `thumbnail_url` | VARCHAR(512) NULL | Curated local `/images/tutorials/*` path or validated HTTPS thumbnail URL. |
| `video_embed_url` | VARCHAR(512) NOT NULL | YouTube/TikTok embed URL or local `/videos/*.mp4` path validated by `MediaLinks`. |
| `audio_preview_url` | VARCHAR(512) NULL | Optional local `/audio/*.mp3` preview path (used by Tutorial #02). |
| `tools_used` | VARCHAR(500) NOT NULL | Searchable comma-separated list of tools. |
| `prompt_text` | TEXT NOT NULL | Prompt to read or copy. |
| `steps_content` | TEXT NOT NULL | Each nonblank line is one step. |
| `featured` | BIT(1) NULL | Marks pinned/featured tutorials displayed first. |
| `pin_order` | INT NULL | Explicit display order for pinned featured tutorials (`1`, `2`, ...). |
| `pinned_at` | DATETIME(6) NULL | Timestamp when pinned as featured. |
| `published_at` | DATETIME(6) NULL | Publication timestamp used for the `NEW` badge (14-day window). |
| `created_at` | DATETIME(6) NOT NULL | Maps to `LocalDateTime`. `@PrePersist` supplies a missing creation time. Editing preserves it. |

`TutorialRepository.search` combines a case-insensitive substring search with the category filter and sorts by `created_at DESC, id DESC`.

## ai_deals

| Column | MySQL type | Meaning |
| --- | --- | --- |
| `id` | BIGINT PRIMARY KEY AUTO_INCREMENT | Record ID. |
| `tool_name` | VARCHAR(120) NOT NULL | Display and search name. |
| `category` | VARCHAR(12) NOT NULL | Canonical category (`Video`, `Music`, `Voice`, displayed as `Video AI`, `Music AI`, `Voice AI`). |
| `logo_url` | VARCHAR(512) NULL | Curated local `/images/logos/*.svg` path or validated HTTPS logo URL. |
| `free_access_type` | VARCHAR(24) NULL | Primary free-access tier: `FREE_FOREVER`, `FREE_CREDITS`, `FREE_TRIAL`, or `PAID_ONLY`. |
| `has_free_trial` | BIT(1) NULL | Marks tools offering a time-limited free trial in addition to their primary tier. |
| `has_student_offer` | BIT(1) NULL | Marks tools with a verified student/educator offer. |
| `student_offer_details` | VARCHAR(500) NULL | Verified student eligibility, verification method (SheerID/`.edu`), region, and expiration notes. |
| `free_limitations` | TEXT NULL | Clear limitations of the free plan (watermarks, credit caps, resolution, non-commercial terms). |
| `free_method` | TEXT NOT NULL | Instructions for claiming or using free access. |
| `cheapest_price` | DECIMAL(15,2) NULL | Verified lowest monthly paid upgrade price in USD (used for Cheapest Plans sorting). |
| `optional_paid_price` | VARCHAR(255) NULL | Human-readable Optional Paid Upgrade description with billing period and region/platform. |
| `deal_link` | VARCHAR(1024) NOT NULL | Official HTTPS website or pricing link. |
| `last_verified_date` | DATE NULL | Date the tool's free access and pricing information was last verified. |

Free access is prioritized over paid subscriptions across the UI:

- Tools with `FREE_FOREVER`, `FREE_CREDITS`, or `FREE_TRIAL` prominently display **Free · $0.00** as their starting price and a green **Get Free Access** button, with paid prices separated under **Optional Paid Upgrade** in USD ($).
- `PAID_ONLY` tools (such as Pika, whose free account grants zero monthly credits) are labeled **Paid Only** and sorted after free-access tools.
- `AiDealRepository` supports combined `search`, `category` (`Video AI` / `Music AI` / `Voice AI`), and `pricing` (`All Tools`, `Free Forever`, `Free Credits`, `Free Trial`, `Student Offers`, `Cheapest Plans`) filters. Homepage `featured()` prioritizes free-access tools before paid-only tools across categories.

## admins

| Column | MySQL type | Meaning |
| --- | --- | --- |
| `id` | BIGINT PRIMARY KEY AUTO_INCREMENT | Internal ID. |
| `username` | VARCHAR(80) NOT NULL, UNIQUE | Sign-in name. MySQL enforces uniqueness. |
| `password_hash` | VARCHAR(60) NOT NULL | BCrypt hash with salt and work factor. |

When the table is empty, `AdminInitializer` creates an account using `AIHUB_ADMIN_USERNAME` and `AIHUB_ADMIN_PASSWORD`. The initial password must be at least 12 characters and at most 72 UTF-8 bytes. MySQL stores only its hash. Subsequent starts preserve the account. Spring Security uses `AdminRepository.findByUsername`, BCrypt, and `ROLE_ADMIN`.

## users (post-MVP extension)

The `users` table supports member registration and sign-in while preserving the three original MVP tables.

| Column | MySQL type | Meaning |
| --- | --- | --- |
| `id` | BIGINT PRIMARY KEY AUTO_INCREMENT | Internal member ID. |
| `full_name` | VARCHAR(120) NOT NULL | Name displayed in the navigation and on `/profile`. |
| `username` | VARCHAR(50) NOT NULL, UNIQUE | Unique sign-in name, also checked against `admins`. |
| `email` | VARCHAR(160) NOT NULL, UNIQUE | Unique lowercase email address, accepted at sign-in. |
| `password_hash` | VARCHAR(60) NOT NULL | BCrypt hash. The app never stores plaintext passwords. |
| `created_at` | DATETIME(6) NOT NULL | Account creation time (`@PrePersist`). |

Accounts created through `/register` receive only `ROLE_USER` and cannot access `/admin/**`.

## favorite_tutorials (member bookmarks)

Stores registered members' saved/bookmarked tutorials with a composite unique constraint preventing duplicates.

| Column | MySQL type | Meaning |
| --- | --- | --- |
| `id` | BIGINT PRIMARY KEY AUTO_INCREMENT | Bookmark record ID. |
| `user_id` | BIGINT NOT NULL, FK → `users(id)` | Owner member ID. |
| `tutorial_id` | BIGINT NOT NULL, FK → `tutorials(id)` | Bookmarked tutorial ID. |
| `created_at` | DATETIME(6) NOT NULL | Timestamp when saved (`@PrePersist`). |

Unique constraint `uk_favorite_user_tutorial (user_id, tutorial_id)` prevents duplicate bookmarks at the database level.

## Optional performance indexes

To avoid altering an existing personal database schema automatically, recommended secondary indexes for high-volume datasets are provided as an opt-in script in [scripts/Optional-Performance-Indexes.sql](../scripts/Optional-Performance-Indexes.sql):

- `idx_tutorials_category (category)` and `idx_tutorials_featured_pin_created (featured, pin_order, created_at)` on `tutorials`
- `idx_ai_deals_category_access (category, free_access_type)` and `idx_ai_deals_cheapest_price (cheapest_price)` on `ai_deals`
- `idx_favorite_tutorials_tutorial_id (tutorial_id)` on `favorite_tutorials`

## Inspect the schema and records

Open MySQL Workbench or the CLI with a read-capable account. The following queries read metadata and counts.

```sql
USE ai_hub_db;
SHOW TABLES;
DESCRIBE tutorials;
DESCRIBE ai_deals;
DESCRIBE admins;
DESCRIBE users;
SHOW INDEX FROM admins;
SHOW INDEX FROM users;
SELECT COUNT(*) AS tutorial_count FROM tutorials;
SELECT COUNT(*) AS deal_count FROM ai_deals;
SELECT COUNT(*) AS admin_count FROM admins;
SELECT COUNT(*) AS user_count FROM users;
SELECT category, COUNT(*) AS guide_count
FROM ai_deals GROUP BY category;
```

Compare a search result in the browser with the following query during the demo.

```sql
SELECT id, title, category
FROM tutorials
WHERE category = 'Music AI'
  AND (LOCATE('suno', LOWER(title)) > 0 OR LOCATE('suno', LOWER(tools_used)) > 0)
ORDER BY created_at DESC, id DESC;
```

Write tests use `ai_hub_test` and `aihub_test_user`. Each verifies the schema and account before writing and rolls its transaction back. The `ai_hub_db` connection test disables DDL and both initializers. See the [test results](TEST_RESULTS.md).
