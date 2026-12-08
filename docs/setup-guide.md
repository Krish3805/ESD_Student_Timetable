# Project Packaging, Sharing & Fresh-PC Setup Notes

Step-by-step guide for sending the **1.4 Student TimeTable** project (`ESD_Krish_Student_TimeTable`) to another Linux or Windows PC and running it end-to-end.

---

## 1. Prerequisites on the Target PC

Verify these tools are installed before starting:

| Tool | Required Version | Check Command |
|---|---|---|
| **Java JDK** | 17 or newer (tested on JDK 18) | `java -version` |
| **Apache Maven** | 3.8+ (tested on 3.9.x) | `mvn -version` |
| **Node.js & npm** | Node 18+ (tested on v20.x) | `node -v` and `npm -v` |
| **MySQL / MariaDB** | MySQL 8.0 or MariaDB 10.6+ | `mysql --version` |

---

## 2. How to Package & Send the Project Safely

Do **not** include `.env`, `secrets.json`, `frontend/node_modules/`, `frontend/dist/`, or `backend/target/` — they contain private credentials or ~120+ MB of build/dependency artifacts that are restored cleanly on the target PC.

### Option A — Create a Clean Shareable ZIP (Linux / macOS)
Run this from inside the project root (`ESD_Krish_Student_TimeTable`):

```bash
zip -r ESD_Krish_Student_TimeTable_clean.zip . \
  -x ".env" ".git/*" "*/node_modules/*" "frontend/node_modules/*" "frontend/dist/*" \
     "backend/target/*" "*.zip" "secrets.json" "client_secret_*.json"
```

*(On Windows PowerShell, use `robocopy` excluding `node_modules target dist .git` and `.env`, then `Compress-Archive`.)*

### Option B — Share via GitHub
- `.gitignore` already excludes `.env`, `secrets.json`, `client_secret_*.json`, `node_modules/`, `target/`, and `dist/`.
- **Never commit `.env` or `secrets.json` to a public repository.** Send `.env` separately over a private channel, or let your friend create their own `.env` from `.env.example`.

---

## 3. Setup Steps on Your Friend's PC

### Step 1: Extract or Clone
Extract the ZIP (or clone the repo) into a clean folder, e.g., `~/Projects/ESD_Krish_Student_TimeTable` (or `C:\Projects\ESD_Krish_Student_TimeTable` on Windows).

### Step 2: Initialize MySQL 8.0 / MariaDB Database (`academic_erp_student`)
1. Open your MySQL/MariaDB client as `root` and run once:
   ```sql
   CREATE DATABASE IF NOT EXISTS academic_erp_student
       CHARACTER SET utf8mb4
       COLLATE utf8mb4_unicode_ci;
   CREATE USER IF NOT EXISTS 'ESD'@'localhost' IDENTIFIED BY 'ESD';
   GRANT ALL PRIVILEGES ON academic_erp_student.* TO 'ESD'@'localhost';
   FLUSH PRIVILEGES;
   ```
   *(Using `academic_erp_student` keeps any existing `academic_erp` database from another project completely untouched.)*
2. Run the three SQL scripts **in order** from the project root:
   ```bash
   # Linux / macOS
   ./scripts/init-db.sh
   ```
   *(On Windows PowerShell, run `.\scripts\init-db.ps1`.)*
   **Fallback:** Execute the three scripts inside `database/` manually in your DB client in this exact order:
   1. `database/create_student_timetable.sql`
   2. `database/alter_student_timetable.sql`
   3. `database/insert_student_timetable.sql`

### Step 3: Configure `.env` & Google OAuth Access
1. Copy `.env.example` to `.env` in the project root and fill in your credentials (`JWT_SECRET` **must** be set to a 32+ character secret — startup refuses to run without it):
   ```ini
   # MySQL 8.0: jdbc:mysql://localhost:3306/academic_erp_student?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
   # MariaDB:   jdbc:mariadb://localhost:3306/academic_erp_student?serverTimezone=Asia/Kolkata
   DB_URL=jdbc:mysql://localhost:3306/academic_erp_student?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
   DB_USERNAME=ESD
   DB_PASSWORD=ESD

   GOOGLE_CLIENT_ID=<your-google-client-id>
   GOOGLE_CLIENT_SECRET=<your-google-client-secret>

   FRONTEND_URL=http://localhost:5173
   JWT_SECRET=replace-with-your-own-strong-32plus-char-jwt-secret
   JWT_EXPIRATION_MS=28800000
   ```
2. **Choose how your friend will sign in with Google:**
   - **Using your existing OAuth client**: Only accounts listed under **Google Auth Platform → Audience → Test users** (`vaghasiyakrish63@gmail.com` and `kirshades@gmail.com`) can sign in unless you add your friend's Gmail under Test users too.
   - **Using your friend's own Google Cloud OAuth client**:
     1. In [Google Cloud Console](https://console.cloud.google.com/apis/credentials), create an **OAuth client ID → Web application**.
     2. Add Authorized JavaScript origins: `http://localhost:5173`, `http://localhost:8080`.
     3. Add Authorized redirect URI: `http://localhost:8080/login/oauth2/code/google`.
     4. Under **Audience → Test users**, add their Admin Gmail and Student Gmail.
     5. Put their `GOOGLE_CLIENT_ID` & `GOOGLE_CLIENT_SECRET` in `.env`, and update the two emails in MySQL `user_accounts` (or in `database/insert_student_timetable.sql` before seeding).

### Step 4: Install Dependencies & Run Both Servers
First time only (installs React/Vite dependencies):
```bash
cd frontend
npm install
```

Then open **two separate terminals** in the project root:
- **Terminal 1 — Spring Boot Backend (`http://localhost:8080`)**:
  ```bash
  ./scripts/run-backend.sh      # Linux / macOS  (or .\scripts\run-backend.ps1 on Windows)
  ```
- **Terminal 2 — React + Vite Frontend (`http://localhost:5173`)**:
  ```bash
  ./scripts/run-frontend.sh     # Linux / macOS  (or .\scripts\run-frontend.ps1 on Windows)
  ```

Open **http://localhost:5173/login** in the browser.

---

## 4. Verification Commands (Optional)
- **Run Backend Unit & Integration Tests** (uses isolated in-memory H2, safe anytime):
  ```bash
  cd backend
  mvn test
  ```
- **Verify Frontend TypeScript & Production Build**:
  ```bash
  cd frontend
  npm run build
  ```

---

## 5. Common Fresh-PC Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| Google shows **`Error 403: access_denied`** | Gmail account isn't listed as a Test User in Google Cloud Console | Add that Gmail under **Google Auth Platform → Audience → Test users** |
| Redirected to `/login?error=UNREGISTERED_EMAIL` | Signed-in Gmail is not in MySQL `user_accounts` | Add/update the email in `user_accounts` (via Admin UI or SQL) |
| Backend fails on startup with `Access denied` / `Unknown database` | `academic_erp_student` wasn't created or granted to `ESD` | Run the `root` `CREATE DATABASE` + `GRANT` SQL in Step 2 |
| `init-db.ps1` says `MySQL client not found` | MySQL 8.0 installed to a non-default folder | Run the 3 `.sql` files manually in MySQL Workbench in order (`create` → `alter` → `insert`) |
| Port `8080` or `5173` already in use | Another Spring Boot / Vite app is still running | Stop the other server (`Stop-Process`) before launching |
| Backend throws Hibernate validation error on startup | Only `create` was run without `alter` or old schema exists | Re-run all 3 SQL scripts in exact order (`create` → `alter` → `insert`) |
