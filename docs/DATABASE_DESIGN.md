# Database Design

**AdmitFlow** uses **PostgreSQL 16**, managed locally via Docker Compose.

## Current Status
This is the initial project skeleton. **No domain tables or migrations have been created yet.** Schema design will begin after the design document is approved.

## Connection Settings
Database credentials are supplied through environment variables (never hardcoded):

| Variable | Example Value |
|----------|---------------|
| `POSTGRES_DB` | `admit_flow` |
| `POSTGRES_USER` | `admit_user` |
| `POSTGRES_PASSWORD` | *(set locally in `.env`)* |
| `POSTGRES_PORT` | `5432` |

## Persistence
Docker Compose mounts a named volume (`admitflow_pgdata`) to `/var/lib/postgresql/data` so data persists across container restarts.

## Future Schema Scripts
Add ordered SQL initialization scripts inside `database/init/` (e.g., `01_schema.sql`) or adopt a migration tool such as Flyway when feature development begins.
