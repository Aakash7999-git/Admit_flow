# AdmitFlow – Database

PostgreSQL 16 database setup managed with Docker Compose.

## Start PostgreSQL
From the project root:

```bash
# 1. Create your local .env from the template (first time only)
cp .env.example .env          # macOS / Linux
# PowerShell: Copy-Item .env.example .env

# 2. Set a strong local password in .env, then start the database
docker compose up -d

# 3. Verify the container status is "healthy"
docker compose ps
```

## Init Scripts
Place future SQL schema or seed scripts in `database/init/` (for example, `01_schema.sql`).
Docker automatically executes scripts inside this folder once when the `admitflow_pgdata` volume is created for the first time.

## Stop / Reset
```bash
docker compose down          # Stops container, preserves data volume
docker compose down -v       # Stops container AND deletes stored data
```
