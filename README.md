# AquaSense - Smart Water Quality & Complaint Management

AquaSense is a Java full-stack complaint management platform for citizens, administrators and water officers, with manual water-quality reading entry and history. No physical sensors are connected.

## Architecture

```text
React SPA -> Nginx -> Spring Boot REST API -> Spring Security + JWT
                         |                    HttpOnly refresh cookie + CSRF
                         |                    OpenAPI / Actuator
                         +-> Spring Data JPA -> MySQL (normal profile, Flyway enabled)
                                            \-> isolated H2 (local demo profile, Flyway disabled)
```

See [architecture documentation](docs/ARCHITECTURE.md) and [deployment guide](docs/DEPLOYMENT.md).

## Technology Stack

- Java 21 (the Maven compiler targets Java 21).
- Spring Boot 3.3, Spring Security, JWT, JPA/Hibernate and Flyway.
- React 18, JavaScript/gradual TypeScript support, Axios and React Router.
- MySQL 8.
- JUnit 5, Mockito, Spring Boot Test and React Testing Library.
- Docker, Docker Compose and GitHub Actions.

## Main Features

- CITIZEN, ADMIN and WATER_OFFICER roles.
- Registration, login, logout, refresh rotation and password reset.
- Citizen complaint ownership and status history.
- Complaint assignment and validated workflow transitions.
- Complaint attachment upload and feedback APIs, plus database notifications.
- Analytics, priority rules, SLA deadlines and breach detection.
- CSV and PDF reports.
- Filtered, sorted, paginated complaint search.
- Admin-created Water Officer accounts and complaint status history in the citizen dashboard.
- Manually entered water-quality readings, stored with their sampling location and recorder.
- Actuator health monitoring.
- A water-quality dashboard with reading history and illustrative reference indicators; it does not connect to sensors.

## Database

Flyway migrations are stored in `backend/src/main/resources/db/migration`:

- V1: additive redesign of users and complaints plus supporting tables.
- V2: refresh/reset tokens and complaint investigation/resolution fields.
- V3: priority input fields, SLA policies and analytics indexes.
- V4: manually recorded water-quality readings.

Principal relationships:

- User submitted_by 1:N complaints.
- User assigned_officer 1:N complaints.
- User recorded_by 1:N water-quality readings.
- Complaint 1:N status history.
- Complaint 1:N attachments.
- Complaint 1:0..1 feedback.
- User 1:N notifications, audit logs, refresh tokens and reset tokens.

The normal application profile has Flyway enabled. **Do not start it against the existing `wqm` database until its migrations have been reviewed and explicitly approved.** The isolated `demo` profile below uses an in-memory H2 database and disables Flyway; it does not connect to MySQL.

## API Documentation

Start the backend, then open:

- Swagger UI: `http://localhost:8081/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8081/v3/api-docs`
- Health: `http://localhost:8081/actuator/health`

## API Overview

- Authentication: `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/refresh`, `POST /api/auth/logout`, `GET /api/auth/me`.
- Citizen complaints: `POST /api/complaints/add`, `GET /api/complaints/my`, `GET /api/complaints/my/{id}/history`.
- Administration: `GET /api/complaints/getAll`, `GET /api/admin/analytics`, `PUT /api/admin/complaints/{id}/assign`, and `PUT /api/admin/complaints/{id}/status`.
- Officer workflow: `GET /api/officer/complaints` and `PUT /api/officer/complaints/{id}/{accept|investigation|resolve}`.
- Water readings: public `GET /api/water-quality/readings`; Admin/Water Officer `POST /api/water-quality/readings`.

## Local Prerequisites

- JDK 21 (JDK 27 is not the configured compiler target).
- Maven Wrapper included in `backend`.
- Node.js 20.
- npm dependencies already present or installed from the lockfile.

## Safe Local Demo (H2)

The demo profile creates its schema in an isolated in-memory H2 database, with Hibernate `create-drop` and Flyway disabled. Startup verifies the effective demo datasource and schema settings and refuses unsafe overrides. The demo backend binds to `127.0.0.1` only. H2 is test-scoped, so the Maven run command explicitly includes the test classpath; H2 is not added to the packaged production application. Demo records disappear when the backend process stops. There are no pre-seeded accounts; register a citizen account in the UI or create your own Admin account using the one-time setup below. Both use the existing BCrypt encoder.

In a PowerShell terminal, start the backend:

```powershell
cd C:\path\to\Water-Quality-Monitoring-master\backend

$secretBytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($secretBytes)
$env:APP_JWT_SECRET = [Convert]::ToBase64String($secretBytes)
[Array]::Clear($secretBytes, 0, $secretBytes.Length)
$rng.Dispose()
$env:APP_CORS_ALLOWED_ORIGINS = "http://localhost:3000"
$env:APP_AUTH_COOKIE_SECURE = "false"

$secureSetupToken = Read-Host "Enter a unique random setup token (at least 32 characters)" -AsSecureString
$setupTokenPtr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secureSetupToken)
try {
    $env:APP_DEMO_ADMIN_SETUP_TOKEN = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($setupTokenPtr)
}
finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($setupTokenPtr)
    $secureSetupToken.Dispose()
}

.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo" "-Dspring-boot.run.useTestClasspath=true"
```

Generate the setup token with a password manager or another trusted local generator. Enter it at the masked prompt, then enter the same token in the setup form; it is not printed or saved in project files. Keep it private and do not reuse it. The startup guard requires a setup token of at least 32 characters and refuses non-loopback binding or unsafe datasource/schema overrides.

The JWT secret is generated into the current terminal environment and is not printed or saved by these commands. Do not reuse this development secret in production.

In a second PowerShell terminal, start the frontend:

```powershell
cd C:\path\to\Water-Quality-Monitoring-master
$env:REACT_APP_API_URL="http://localhost:8081"
npm start
```

Open `http://localhost:3000`. To create your local Admin, open **Sign in** → **Set up the local demo Admin**. The username is fixed to `admin`; enter the setup token, your email, and your chosen password privately in the form, then submit once. The endpoint rejects incorrect tokens and becomes unavailable as soon as an Admin exists. Sign in with username `admin` and the password you entered. Clear the setup token from the backend terminal after stopping it with `$env:APP_DEMO_ADMIN_SETUP_TOKEN = $null`. Since the database is in memory, the Admin and all demo data are removed when the backend stops; create the Admin again after restarting it.

You can also register a local citizen account to exercise citizen authentication and complaint submission/tracking. No Admin or officer credentials are pre-seeded.

## MySQL Profile

The default profile requires `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` and `APP_JWT_SECRET`; it targets the configured MySQL datasource and has Flyway enabled. The example values default to a database named `aquasense`, not the existing `wqm` database. Verify the target carefully, and obtain explicit migration approval before starting the default profile against `wqm`. Never use the MySQL root account for the application.

## Frontend Setup

For frontend-only development, set `REACT_APP_API_URL` to the backend origin (for example `http://localhost:8081`) and run `npm start`.

## Docker Setup

Docker Compose provisions a MySQL container and uses Flyway through the backend; it is **not** the isolated H2 demo. Do not point it at or attach it to `wqm`. For a disposable environment only, create a private `.env` from `.env.example`, review every database and secret setting, then run:

```powershell
docker compose up --build -d
docker compose ps
```

Docker is not available on every workstation. The Compose file requires Docker Engine/Compose and all secret placeholders.

## Tests

Backend:

```powershell
cd backend
.\mvnw.cmd test
```

Frontend:

```powershell
npm test
npm run lint
npm run build
```

## Security Configuration

- Access tokens are held in memory.
- Refresh tokens are SHA-256 hashed in MySQL and sent as HttpOnly cookies.
- Refresh/logout use double-submit CSRF checks.
- Production must use HTTPS and `APP_AUTH_COOKIE_SECURE=true`.
- Set `APP_CORS_ALLOWED_ORIGINS` to the exact production frontend origin.
- Set `APP_JWT_SECRET` in the platform secret manager.
- Never commit database credentials or JWT secrets.

## Water-Quality Limitations

- Water-quality readings are entered manually; no physical sensors or IoT integrations are connected.
- Reference indicators are illustrative and are not a water-safety certification or substitute for laboratory testing.
- The demo H2 database is process-local and is not a backup or replacement for MySQL.
- Admin bootstrap is available only in the isolated local demo profile, requires a private setup token, and is one-time per demo database.
- Admins can create Water Officer accounts from the administration dashboard; no officer accounts are seeded.
- Email-based password reset requires separate SMTP configuration.
- Complaint attachment upload is available through the backend, but a complete upload/download interface is not implemented; no attachment download API is provided.
- Feedback submission is available through the backend API, but the frontend does not yet provide a complete feedback form.
- Audit-log tables and repository code exist, but application actions are not currently recorded as audit events.
- The isolated demo profile does not seed SLA policy rows; SLA deadlines and breach reporting are not fully representative in demo mode.
- MySQL migration execution and live MySQL integration were not part of the H2 demo.

## Database Backup

```powershell
mysqldump --single-transaction --routines --triggers --events wqm > wqm-backup.sql
```

Restore only into a verified staging database before production approval:

```powershell
mysql -u <user> -p wqm_staging < wqm-backup.sql
```

## Troubleshooting

- `Access denied for user`: supply a valid MySQL application account.
- `APP_JWT_SECRET must contain at least 32 characters`: set a strong secret.
- CORS failure: add the exact frontend origin.
- Flyway migration failure: stop, preserve data, restore the backup and verify MySQL 8 migration compatibility.
- Port conflict: change `SERVER_PORT` or `FRONTEND_PORT`.
- Docker unavailable: use local Java/Node/MySQL until Docker Desktop or Engine is installed.
