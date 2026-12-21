# Deployment Guide

No external account or paid infrastructure is created by this repository.

## Required Secrets

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `APP_JWT_SECRET` — at least 32 random characters
- `APP_CORS_ALLOWED_ORIGINS`
- `MYSQL_ROOT_PASSWORD`
- `MYSQL_PASSWORD`

Store production secrets in the platform secret manager. Never commit them.

## HTTPS

Terminate TLS at Nginx or the cloud load balancer. Set `APP_AUTH_COOKIE_SECURE=true` and allow only the production frontend origin in `APP_CORS_ALLOWED_ORIGINS`. Keep `APP_AUTH_COOKIE_SAME_SITE=Strict` for same-site frontend/API deployments; use `None` only for an intentional cross-site deployment (it requires secure cookies).

## Password reset email

Password reset emails are disabled by default. To enable them, set `APP_PASSWORD_RESET_EMAIL_ENABLED=true`, configure Spring Mail with `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT`, `SPRING_MAIL_USERNAME`, and `SPRING_MAIL_PASSWORD`, then set `APP_PASSWORD_RESET_FROM` and `APP_PASSWORD_RESET_FRONTEND_URL` to the verified sender address and public frontend URL. Existing accounts must have an email address on file. The forgot-password endpoint reports the required setup when email delivery is disabled or incomplete.

## Docker Compose

Create a private `.env` file and start:

```powershell
docker compose up --build -d
docker compose ps
```

Flyway runs during backend startup. Do not run destructive SQL. Back up MySQL before applying migrations.

## Backup

Use the MySQL account with backup privileges:

```powershell
mysqldump --single-transaction --routines --triggers --events aquasense > aquasense-backup.sql
```

## Restore

Restore into a verified staging database first:

```powershell
mysql -u <user> -p aquasense_staging < aquasense-backup.sql
```

## Health

- Liveness: `/actuator/health/liveness`
- Readiness: `/actuator/health/readiness`
- Detailed health is not exposed publicly; the Actuator configuration exposes health and info only.
