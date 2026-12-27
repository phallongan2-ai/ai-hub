# AI Hub Installation & Runtime Troubleshooting

Use this runbook to resolve common setup issues on Windows, macOS, Linux, and Visual Studio Code.

## 1. Java & Maven Issues

| Problem | Cause | Resolution |
| --- | --- | --- |
| `invalid target release: 21` or `UnsupportedClassVersionError` | `JAVA_HOME` points to an older JDK (e.g., Java 17). | Install JDK 21 LTS (e.g., Eclipse Temurin 21), update `JAVA_HOME` and `PATH`, then confirm `java -version` prints `21.x`. |
| `mvnw clean` fails with `AccessDeniedException` on Windows OneDrive | OneDrive marks generated directories inside `target/` as ReadOnly. | Clear the ReadOnly attribute on `target/` before cleaning (`Get-ChildItem .\target -Directory -Recurse -Force \| ForEach-Object { $_.Attributes = $_.Attributes -band (-bnot [IO.FileAttributes]::ReadOnly) }`) or build in a path outside OneDrive. |
| `./mvnw: Permission denied` on macOS/Linux | Executable bit not set after copying archives. | Run `chmod +x ./mvnw` from the `ai-hub` directory. |

## 2. MySQL & Configuration Issues

| Problem | Cause | Resolution |
| --- | --- | --- |
| `Could not resolve placeholder 'DB_PASSWORD'` | `DB_PASSWORD` environment variable is missing in the active terminal. | Set `$env:DB_PASSWORD = '<password>'` (PowerShell) or `export DB_PASSWORD='<password>'` (bash/zsh). On Windows, `.\scripts\Setup-LocalMySql.ps1 -Initialize` stores it in the User environment. |
| `Communications link failure` / `Connection refused` on `localhost:3306` | MySQL 8 Server service is stopped. | Start MySQL (`net start MySQL80` in an elevated Windows prompt, `brew services start mysql` on macOS, or `sudo systemctl start mysql` on Linux). |
| `Access denied for user 'aihub_user'@'localhost'` | Password mismatch or account not yet created. | Verify `DB_PASSWORD` matches the MySQL account password, or recreate the user and grant `SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON ai_hub_db.*`. |
| Empty homepage after first start | Sample data seeding is opt-in (`AIHUB_SEED_SAMPLES=false` by default) to avoid re-inserting deleted records. | Start once with `AIHUB_SEED_SAMPLES=true` (or `--aihub.seed-samples=true`) on an empty database, then reset to `false`. |
| Cannot sign in to `/admin` on a fresh database | No initial administrator exists yet. | Start once with `AIHUB_ADMIN_USERNAME` and `AIHUB_ADMIN_PASSWORD` (`12–72` UTF-8 bytes) set in the environment, then unset those variables. |

## 3. Port, Browser & Media Issues

| Problem | Cause | Resolution |
| --- | --- | --- |
| `Web server failed to start. Port 8080 was already in use.` | Another AI Hub instance or process holds port `8080`. | Run `Stop-AI-Hub.bat`, stop the conflicting process, or run with `--server.port=8081`. |
| Tutorial #01 / #02 shows a poster banner instead of an HTML5 `<video>` player | Large `.mp4` recordings (`46–56 MB`) are excluded from the public Git repository via `.gitignore`. | This is expected in a clean clone (zero HTTP 404 errors). To enable video playback, either copy the `.mp4` files into `src/main/resources/static/videos/` or edit the tutorial in `/admin/tutorials` to use a YouTube/TikTok embed URL. |
| VS Code cannot resolve Maven dependencies | Java Language Server uses an older workspace JDK. | Open VS Code Settings → confirm `java.configuration.runtimes` points to JDK 21 → run `Java: Clean Java Language Server Workspace`. |
