# Spring Boot + Flyway migration automation

Java 21, Maven, Spring Boot, PostgreSQL 16 and Flyway. PostgreSQL is the chosen database for this standalone implementation.

## Migrations
- V1__create_user_table.sql: creates users with primary key, unique email, required fields and a name check.
- V2__add_index.sql: creates an index on name.
- V3__seed_data.sql: inserts three sample users.

## Run locally (Windows PowerShell)
Install Java 21, Maven and Docker. From the project root:

```powershell
docker compose up -d --wait
$env:DB_URL='jdbc:postgresql://localhost:5432/migrationdb'
$env:DB_USER='app'
$env:DB_PASSWORD='app'
mvn flyway:migrate
mvn flyway:validate
mvn verify
```

Inspect database:
```powershell
docker compose exec postgres psql -U app -d migrationdb -c 'SELECT * FROM users;'
docker compose exec postgres psql -U app -d migrationdb -c 'SELECT version, success FROM flyway_schema_history;'
```
To reset this disposable local database only, run `docker compose down -v` and repeat setup. This deletes local database data.

## CI
Push to GitHub. The Actions workflow starts a fresh PostgreSQL service, checks that the public schema is empty, runs Flyway migrate and validate, repeats migrate to check idempotence, then runs integration tests. Automatic Spring Boot migration is disabled in tests so missing CI migrations cannot be hidden. Tests verify migration history, seed rows, index and constraints. Expected: all four tests pass.

## Versioning strategy
Use V<number>__<description>.sql, with increasing unique versions. Flyway records applied versions and checksums in flyway_schema_history. Never modify an applied migration; add V4 or later for changes. Keep migrations in Git and review them before merging. Validate in CI; use forward corrective migrations and backups for production recovery. Sample credentials and seed data are for local/CI use only; production credentials must come from secrets.
