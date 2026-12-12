# Task Management System (TMS)

A Spring Boot REST API to create, view, update and delete tasks. Every task endpoint is protected with JWT authentication.

## Tech stack

- Java 17
- Spring Boot 4.2 (Spring Framework 7, Spring Security 7, Spring Data JPA 4)
- Hibernate 7 / JPA
- PostgreSQL (JDBC driver 42.7)
- JWT via [jjwt](https://github.com/jwtk/jjwt) 0.13
- Embedded Tomcat 11

## Prerequisites

- JDK 17 or newer
- Maven 3.9+ (or the included `./mvnw`)
- PostgreSQL running on `localhost:5432`

## Setup

### 1. Create the database

Create a database named `MYDB`, then run the setup script with `psql`:

```bash
createdb -U postgres MYDB
psql -U postgres -f CreateTable_LoadData_postgres.sql
```

The script creates two tables:

| Table | Contents |
|---|---|
| `tms_tasks` | Tasks, with 15 sample rows |
| `tms_users` | Users who can log in; passwords are stored as BCrypt hashes |

It also adds one **local development user**. Its username and password are in the comment above the `INSERT INTO tms_users` line. Don't load that row into a shared or production database.

> The script drops and recreates both tables, so re-running it wipes existing data.

### 2. Set the environment variables

Secrets are not stored in `application.properties`; they are read from the environment:

| Variable | Used for | Notes |
|---|---|---|
| `DB_PASSWORD` | `spring.datasource.password` | Password of the `postgres` database user |
| `JWT_SECRET` | `jwt.secret`, the key used to sign tokens | **At least 32 bytes**, or the app refuses to start (`WeakKeyException`) |

For example, in `~/.zshrc`:

```bash
export DB_PASSWORD='your-postgres-password'
export JWT_SECRET='paste-a-generated-secret-here'
```

Generate a secret with:

```bash
openssl rand -base64 48
```

Changing `JWT_SECRET` invalidates every token issued with the old one.

**IntelliJ:** a run configuration doesn't read `~/.zshrc`. Add both variables under *Run → Edit Configurations → Environment variables*.

### 3. Other settings

Check these in `tms/src/main/resources/application.properties` for your machine:

- `spring.datasource.url` and `spring.datasource.username`, if your database or user differs
- `logging.application-log.file.location` and `logging.req-res-log.file.location`, the folders for the application log and the request/response log
- `cors.allowed-origins`: the web UI origins allowed to call the API from a browser. Set it with `CORS_ALLOWED_ORIGINS` (comma-separated). It defaults to `http://localhost:5173,http://localhost:4173`, the UI's dev and preview servers.

The web UI is a separate project, `task-manager-ui`, next to this repository. It runs on its own server, so it stays up when the backend is down. See its README.

## Running

```bash
cd tms
mvn spring-boot:run
```

The API listens on `http://localhost:8081`.

## Authentication

1. Register a user, if you don't have one yet.
2. Log in with the username and password to get a token.
3. Send the token on every `/api/**` request as `Authorization: Bearer <token>`.

Tokens are valid for **1 hour**. After that, log in again.

### Register

```bash
curl -X POST http://localhost:8081/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"username": "<username>", "password": "<password>"}'
```

- Username: 3 to 50 characters; letters, digits, `.`, `_` and `-` only.
- Password: 8 to 72 characters. BCrypt uses at most 72 bytes, so longer passwords are refused rather than silently cut.
- Every new user gets the role `USER`. A `role` field in the request is ignored.
- The password is stored as a BCrypt hash. Registering doesn't log you in; call `/auth/login` next.

Response (`201 Created`):

```json
{
  "code": "0",
  "status": "success",
  "data": {
    "username": "<username>",
    "message": "Registration successful. Please log in."
  }
}
```

### Log in

```bash
curl -X POST http://localhost:8081/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username": "<username>", "password": "<password>"}'
```

Response:

```json
{
  "code": "0",
  "status": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 3600,
    "message": "Login successful."
  }
}
```

### Call a protected endpoint

```bash
curl http://localhost:8081/api/tasks/getAllTasks \
  -H 'Authorization: Bearer <token>'
```

### Error responses

| Situation | HTTP status | `errorCode` |
|---|---|---|
| Login or register without username or password | 400 | `Username is required` / `Password is required` |
| Register with a username or password that breaks the rules above | 400 | The rule that failed, e.g. `Password must be 8 to 72 characters` |
| Register with a username that is taken | 409 | `Username is already taken.` |
| Request body missing or not valid JSON | 400 | `Request body is missing or is not valid JSON.` |
| Wrong username or password | 401 | `Invalid username or password.` |
| `/api/**` with no token, or an expired or invalid one | 401 | `Authentication required. Please provide a valid token.` |

## API endpoints

| Method | Path | Auth | Description |
|---|---|---|---|
| POST | `/auth/register` | No | Create a user with role `USER` |
| POST | `/auth/login` | No | Exchange username and password for a JWT |
| GET | `/api/tasks/getAllTasks` | Yes | Retrieve all tasks |
| GET | `/api/tasks/getTasks?page=0&size=10` | Yes | Retrieve tasks with pagination |
| POST | `/api/tasks/getTaskById` | Yes | Retrieve one task by the `id` in the request body |
| POST | `/api/tasks/saveTask` | Yes | Create a task |
| PATCH | `/api/tasks/updateTask` | Yes | Update a task |
| DELETE | `/api/tasks/deleteTask` | Yes | Delete the task with the `id` in the request body |
| GET | `/api/getExchangeRate` | Yes | Exchange rates from Bank Negara Malaysia's public API |

`task-manager.postman_collection.json` has a request for every endpoint. Set the `username` and `password` collection variables, run `register` once, then `login`. `login` saves the token, and the other requests send it automatically.

## Logging

- The request/response log hides credentials: `Authorization`, `Cookie`, `Set-Cookie` and `X-Api-Key` header values, and JSON fields whose name contains `password`, `token` or `secret`.
- Only the first 10 KB of a request body is logged.

## Tests

Tests are skipped by default (`maven.test.skip` is `true` in `pom.xml`). To run them:

```bash
cd tms
mvn test -Dmaven.test.skip=false
```

- `TmsApplicationTests` starts the whole app, so Postgres must be running and `DB_PASSWORD` and `JWT_SECRET` must be set (Hibernate reads the dialect from the database at startup).
- The other tests (`JwtUtilTest`, `AuthControllerTest`, `AuthServiceImplTest`, `RequestResponseLoggingFilterTest`) don't need a database.

## Improvement areas

1. **User management:** registration is open to anyone who can reach the API, and there is no rate limit on it. There is no endpoint to change a password or delete a user yet.
2. **HTTPS:** the API runs over plain HTTP, since no SSL certificate is configured. Put it behind TLS before using it outside your machine, because passwords and tokens travel in every request.
3. **Roles:** every authenticated user can reach every endpoint. The `role` column exists but isn't checked yet.
