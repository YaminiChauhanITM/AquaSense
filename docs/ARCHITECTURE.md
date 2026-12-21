# AquaSense Architecture

```text
Browser / React SPA
        |
        | HTTPS + JSON
        v
Nginx / API proxy
        |
        v
Spring Boot REST API
Controller -> Service -> Repository -> MySQL
        |
        +-> JWT / Refresh / CSRF
        +-> Flyway migrations
        +-> OpenAPI / Actuator
```

## Backend Packages

- `controller` — HTTP and authorization boundaries.
- `service` — transactional business logic.
- `repository` — Spring Data JPA persistence.
- `entity` — database mappings.
- `dto` — API request and response models.
- `mapper` — entity/DTO conversion.
- `security` — JWT, CSRF and rate limiting.
- `exception` — global API errors.
- `enums` — roles, categories, priorities and statuses.

## Principal Relationships

```text
USER 1 ──< COMPLAINT (submitted_by)
USER 1 ──< COMPLAINT (assigned_officer)
COMPLAINT 1 ──< COMPLAINT_STATUS_HISTORY
COMPLAINT 1 ──< COMPLAINT_ATTACHMENT
COMPLAINT 1 ──< COMPLAINT_FEEDBACK
USER 1 ──< NOTIFICATION
USER 1 ──< AUDIT_LOG
USER 1 ──< REFRESH_TOKEN
USER 1 ──< PASSWORD_RESET_TOKEN
```
