# AgriSense
A software-only agricultural monitoring and decision-support college prototype for fictional farmers and FPOs in the Belagavi region, Karnataka. It connects simulated/user-entered soil readings, persisted Open-Meteo forecast data, transparent irrigation calculations and a plot-aware Gemini explanation assistant.

**Demo only:** all seeded people, farms, locations-of-plots, soil readings and irrigation events are fictional. Geographic town names are real. Weather from Open-Meteo is external model data, not measurements from an on-farm station. Never treat the prototype as a field-validated irrigation prescription. No IoT or hardware is involved.

## Problem and approach
Small agricultural teams need to consolidate plot records and interpret moisture, crop stage and weather without switching between tools. AgriSense keeps one database-backed view per plot and an aggregated FPO view. Deterministic rules remain separate from the optional AI.

## Repository
```
AgriSense/
├── backend/               # Java 21, Spring Boot, Web, JPA and Validation
│   ├── pom.xml
│   └── src/{main,test}/
├── frontend/              # React, Vite, Router, Context, Recharts, Tailwind
│   ├── package.json
│   └── src/
├── database/
│   ├── schema.sql         # PostgreSQL tables, constraints and indexes
│   └── seed.sql           # Fictional Belagavi dataset
├── docs/AgriSense.postman_collection.json
├── .github/workflows/ci.yml
├── compose.yaml           # Optional local PostgreSQL service
├── .env.example          # Copy locally; never commit real secrets
├── .gitignore
└── README.md
```

## Architecture
```mermaid
flowchart LR
    Browser[Farmer / FPO UI] --> React[React Router and Context]
    React --> Client[Central Fetch API]
    Client --> REST[Spring Web Controllers]
    REST --> Access[Demo access and validation]
    Access --> Domain[Farm and directory services]
    Access --> Decision[Deterministic decision service]
    Decision --> Weather[Open-Meteo adapter]
    Decision --> AI[Gemini assistant service]
    Weather --> OM[Open-Meteo API]
    AI --> G[Gemini API]
    Domain --> JPA[JPA repositories]
    Decision --> JPA
    Weather --> JPA
    JPA --> PG[(PostgreSQL)]
```
## Relational design
```mermaid
erDiagram
    FPOS ||--o{ USERS : includes
    FPOS ||--o{ FARMERS : represents
    USERS ||--o| FARMERS : has_profile
    FARMERS ||--o{ FARMS : manages
    FARMS ||--o{ PLOTS : contains
    CROPS ||--o{ CROP_CYCLES : planted
    CROPS ||--o{ KC_REFERENCES : defines
    PLOTS ||--o{ CROP_CYCLES : has
    PLOTS ||--o| SOIL_PROFILES : has
    PLOTS ||--o{ SENSOR_READINGS : logs
    PLOTS ||--o{ WEATHER_RECORDS : caches
    PLOTS ||--o{ IRRIGATION_EVENTS : logs
    PLOTS ||--o{ ADVISORIES : generates
    PLOTS o|--o{ NOTIFICATIONS : references
    USERS ||--o{ NOTIFICATIONS : receives
```
14 PostgreSQL tables. The database enforces role, numeric range, FK and uniqueness constraints, including one active crop cycle per plot and one weather record per plot/date/source; related plot records cascade on confirmed deletion.

## Run locally

Install **JDK 21** (not just JRE), Maven 3.9+, Node.js 22 LTS or newer, Git, and PostgreSQL 16+ (or Docker Desktop/Compose). Check `java -version`, `javac -version`, `mvn -v`, `node -v`, `npm -v`, `git --version`.

### 1. Database
From the repository root, copy `.env.example` to `.env`. Set matching local DB/POSTGRES passwords.

macOS/Linux:
```bash
cp .env.example .env
docker compose up -d postgres
docker compose ps
```
PowerShell:
```powershell
Copy-Item .env.example .env
docker compose up -d postgres
docker compose ps
```
Compose initializes schema and seed on the first empty volume. To use native PostgreSQL instead, create user/database with pgAdmin or psql and connect as the user:
```sql
CREATE USER agrisense WITH PASSWORD 'your-local-password';
CREATE DATABASE agrisense OWNER agrisense;
```
Then run from the root:
```bash
psql -h localhost -U agrisense -d agrisense -v ON_ERROR_STOP=1 -f database/schema.sql
psql -h localhost -U agrisense -d agrisense -v ON_ERROR_STOP=1 -f database/seed.sql
```
Scripts can be reapplied to a clean or compatible schema. Seed is for initial demo setup, not a migration system; reapplying can restore deleted seeded identities. To deliberately erase all local demo records with Docker: `docker compose down -v` then `docker compose up -d postgres`.

### 2. Backend
Set the environment from the root `.env`. Spring Boot does not automatically load arbitrary .env files. Keep the terminal at the repository root until loading it.

macOS/Linux:
```bash
set -a
source .env
set +a
cd backend
mvn test
mvn spring-boot:run
```
PowerShell:
```powershell
Get-Content .env | ForEach-Object {
  if ($_ -match '^([^#=]+)=(.*)$') {
    [Environment]::SetEnvironmentVariable($matches[1], $matches[2], 'Process')
  }
}
Set-Location backend
mvn test
mvn spring-boot:run
```
Check `http://localhost:8080/api/health`. Default binding is loopback for the demo. No real authentication is implemented—never expose this server publicly without replacing the demo access mechanism.

### 3. Frontend
Open a separate terminal from the root:
```bash
cd frontend
npm ci
npm run dev
```
Visit `http://localhost:5173`. The client defaults to `http://localhost:8080/api`. If changed, create `frontend/.env.local` with `VITE_API_URL=http://localhost:8080/api` (or your appropriate API URL).

Choose a fictional farmer or FPO coordinator from the demo account selector. Farmers see their own farms/plots; FPOs see their organisation. Select a plot, generate a simulated reading, refresh live weather, inspect the calculation, generate advisories, log an irrigation event and ask the AI assistant. An AI API key is optional; absence shows a deterministic fallback.

### Configuration
| Name | Purpose |
|---|---|
| DB_URL | JDBC PostgreSQL URL |
| DB_USER, DB_PASSWORD | Backend DB credentials |
| POSTGRES_DB, POSTGRES_USER, POSTGRES_PASSWORD | Compose database initialization |
| GEMINI_API_KEY | Optional private backend credential; never a VITE variable |
| GEMINI_MODEL | Configurable model available to your Gemini account |
| FRONTEND_ORIGIN | Allowed CORS origin, exact URL |
| VITE_API_URL | Browser API base URL |
| SERVER_ADDRESS, SERVER_PORT | Backend binding, defaults local/8080 |
| WEATHER_URL, GEMINI_URL | Backend provider overrides for testing; defaults in application.yml |

For Gemini, obtain a key in [Google AI Studio](https://aistudio.google.com/apikey), put it in the root .env, and restart the backend. Only the backend sends the question and selected plot data to Gemini. Questions should not contain private personal data. Model availability and quota depend on your account.

## Calculation
Daily estimated crop evapotranspiration: **ETc = Kc × ET0** (mm/day). Kc references are stored in PostgreSQL with their sources. Source: [FAO Irrigation and Drainage Paper 56, chapter 6, table 12](https://www.fao.org/4/x0490e/x0490e0b.htm). Profiles are simplified demo values for sugarcane, dry onion and field maize. Development uses the midpoint of initial and mid-stage values; late uses the end-stage approximation. This is not a full stage-length interpolation or local calibration.

Net illustrative demand = max(0, ETc − 0.8 × today's modeled rainfall). Gross illustrative litres = net mm × hectares × 10,000 ÷ assumed efficiency (drip .90, sprinkler .75, flood .60). The 80% effective rain and efficiencies are demo assumptions, not agronomic measurements. Recent simulated/user-entered readings, soil profile thresholds, preceding 2 days' modeled rainfall (low moisture after substantial recent rain triggers review), forecast rainfall, irrigation history and data freshness determine WAIT, IRRIGATE or REVIEW. Missing essential data yields REVIEW, never invented inputs. Gross litres is a modeled water-demand estimate, not a recommended application dose. New plots need their own soil profile and readings before recommendation.

Open-Meteo requests current temperature/precipitation, daily maximum temperature, precipitation sums and FAO reference ET0, including previous 2 days and forecast 5 days; successful data persists by plot/date/source. [Open-Meteo API](https://open-meteo.com/en/docs). Demo weather is separated from external data, stale records trigger review, and an unavailable provider leaves cached or clearly labelled demo records intact.

AI sends server-assembled plot details, recent soil history, weather, irrigation events, deterministic results and advisories to a modular provider. Gemini returns structured explanation, next steps and limitations; the backend validates the shape, length and types and keeps the authoritative calculation separate. Model output is advisory, not fact-verified; check it against the source context. No key, invalid JSON, network error or quota exhaustion produce fallback.

## API overview
Base URL: /api. Identity header: `X-Demo-User: 1` (FPO) or 2–6 (seeded farmers). Demo identity list is intentionally public.
| Endpoint | Method |
|---|---|
| /health, /demo-users | GET |
| /users, /users/me, /fpos, /farmers, /farms, /plots, /crops, /kc-references | GET |
| /users/{id} | PUT (account updates) |
| /farmers, /fpos, /farms, /plots, /crops, /kc-references | POST |
| /farmers/{id}, /fpos/{id}, /farms/{id}, /plots/{id}, /crops/{id}, /kc-references/{id} | PUT, DELETE |
| /plots/{id} | GET |
| /plots/{id}/crop-cycles | GET, POST (new cycle archives previous active cycle) |
| /plots/{id}/soil-profile | GET, PUT |
| /plots/{id}/readings?from=&to= | GET, POST (ISO instants) |
| /plots/{id}/readings/simulate | POST |
| /plots/{id}/weather | GET |
| /plots/{id}/weather/refresh | POST |
| /plots/{id}/dashboard, /plots/{id}/recommendation, /overview | GET |
| /plots/{id}/irrigation-events, /plots/{id}/advisories | GET, POST |
| /notifications | GET |
| /notifications/{id}/read | PUT |
| /plots/{id}/assistant | POST with {"question":"..."} |

User accounts are created/deleted alongside farmer/FPO records so profile ownership remains consistent. Directory and catalog mutations are coordinator-only. Import docs/AgriSense.postman_collection.json into Postman or use curl. Example:
```bash
curl -H "X-Demo-User: 2" http://localhost:8080/api/plots/1/dashboard
curl -X POST -H "X-Demo-User: 2" -H "Content-Type: application/json" -d '{"question":"What should I review before irrigating?"}' http://localhost:8080/api/plots/1/assistant
```

## React learning outcomes
AppContext holds demo user, user-visible plot/farm list, selected plot, shared filters and global toast notification state. Local form values, loading/error state, charts, date range and assistant question/history stay within the relevant pages. The central api client handles JSON requests and error normalization; components receive props, use controlled form fields, render lists with stable ID keys, and use conditional rendering. React Router separates routes and nested navigation; Recharts reads backend data.

## Test
```bash
cd backend && mvn test
# separate terminal, from repository root:
cd frontend && npm ci && npm test && npm run build
```
Backend integration tests start an embedded real PostgreSQL server (Linux/macOS supported by embedded binaries; on Windows, WSL is recommended for these tests). JUnit/MockMvc exercise seed setup, role scope, API CRUD, validation, deterministic calculation and provider fallbacks. GitHub Actions runs both suites on pushes and pull requests.

## Limitations and safety
- Demo identities deliberately switch via an HTTP header, not secure authentication; the API is localhost-bound. Add authentication, authorization, audit logs, rate limiting, privacy review and deployment hardening before use outside a local demonstration.
- Soil thresholds are demo configuration, not calibrated volumetric water content targets. Real recommendations require field data, soil characterization, agronomic expertise, crop-stage dates and local calibration.
- No monetization, hardware, pesticide prescriptions, offline sync or real farmer records.
- Weather/AI providers can be unavailable; live success requires internet and Gemini additionally needs an eligible key. No live API key is included.
- This is a modular monolith, not a production-ready agricultural system.

## Upload this project to GitHub

1. Extract the ZIP. Open the extracted **AgriSense** directory (the one containing README.md, backend, frontend and database) in VS Code.
2. Create an empty repository named `AgriSense` at [github.com/new](https://github.com/new). Choose Private or Public. Do not initialize it with a README, license or .gitignore because the project already has files.
3. In VS Code, open Terminal → New Terminal. Verify you're at the project root.
4. If this is your first Git setup, run:
   ```bash
   git config --global user.name "Your Name"
   git config --global user.email "you@example.com"
   ```
5. Initialize a local repository and preview what will be committed:
   ```bash
   git init
   git branch -M main
   git add .
   git status
   ```
   Ensure real .env, node_modules and target are absent from the staged files. The empty .env.example must be tracked.
6. Commit and push:
   ```bash
   git commit -m "Initial AgriSense agricultural intelligence prototype"
   git remote add origin https://github.com/YOUR_USERNAME/AgriSense.git
   git push -u origin main
   ```
   Replace YOUR_USERNAME with your GitHub username. Sign in via Git Credential Manager if asked, or use GitHub's supported token/SSH authentication. Do not put a credential in the remote URL.
7. Refresh your GitHub repository. Check the files, README diagrams and Actions page. Push future updates with:
   ```bash
   git add .
   git commit -m "Describe the changes"
   git push
   ```
GitHub stores your source and CI runs its tests; it does not automatically host a Spring Boot/PostgreSQL application. GitHub Pages alone cannot run this backend. Use a separate backend/database deployment if needed, with real authentication and production hardening before exposing any data.
