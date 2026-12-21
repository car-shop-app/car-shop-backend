# Car Shop Backend

Java and Spring Boot backend for the Car Shop full-stack application.

## Overview

Car Shop is a full-stack application for managing vehicle inventory.

The backend provides REST APIs, business logic, database persistence, authentication, authorization, and security services consumed by the React frontend.

The application is maintained incrementally using GitHub Flow, dedicated development branches, automated testing, pull requests, and controlled releases.

## Repositories

Both applications belong to the [Car Shop GitHub organization](https://github.com/car-shop-app).

| Application | Repository |
|---|---|
| Backend | [car-shop-backend](https://github.com/car-shop-app/car-shop-backend) |
| Frontend | [car-shop-frontend](https://github.com/car-shop-app/car-shop-frontend) |

Each repository maintains independent Git history, branches, pull requests, and release versions.

## Features

- Vehicle inventory management.
- Vehicle creation, retrieval, updating, and deletion.
- Vehicle owner data model.
- REST API integration.
- User authentication.
- Role and authority-based authorization.
- JWT access token authentication.
- Refresh token management.
- Spring Security integration.
- MySQL database persistence.
- Automated backend testing.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Programming language |
| Spring Boot | Application framework |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database persistence |
| Spring Data REST | REST API exposure |
| Hibernate | Object-relational mapping |
| MySQL | Relational database |
| JWT | Access token authentication |
| Maven | Dependency management and build automation |
| JUnit | Automated testing |
| IntelliJ IDEA | Recommended development environment |

Refer to `pom.xml` for current dependency and Java versions.

## Application Architecture

```text
React Frontend
      |
      | HTTP / REST API
      |
Spring Security
      |
Controllers / Spring Data REST
      |
Service Layer
      |
Repository Layer
      |
MySQL Database
```

This diagram represents the logical application architecture. Individual Spring Data REST endpoints may access repositories without passing through a custom service.

## Workspace Setup

The Car Shop application consists of two independent Git repositories.

Developers may create a workspace directory in any location on their local machine.

For example, navigate to a directory of your choice and execute:

```bash
mkdir car-shop
cd car-shop

git clone https://github.com/car-shop-app/car-shop-backend.git
git clone https://github.com/car-shop-app/car-shop-frontend.git
```

Repository access and GitHub authentication may be required.

The resulting workspace structure should be similar to:

```text
car-shop/
├── car-shop-backend/
│   └── .git/
└── car-shop-frontend/
    └── .git/
```

The workspace name and location are determined by the developer.

The parent directory is not a Git repository. Each application is an independent Git repository.

Do not initialize Git in the parent workspace directory.

If both repositories have already been cloned, skip the cloning instructions.

From the parent workspace, enter the backend repository:

```bash
cd car-shop-backend
```

All subsequent backend commands in this document assume that the terminal is already open at the backend repository root.

Verify the repository location:

```bash
git rev-parse --show-toplevel
git remote -v
git status
```

## Project Structure

```text
car-shop-backend/
├── .mvn/
│   └── wrapper/
├── src/
│   ├── main/
│   │   ├── java/com/packt/CarDatabase/
│   │   │   ├── controller/
│   │   │   ├── domain/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   ├── AuthEntryPoint.java
│   │   │   ├── AuthenticationFilter.java
│   │   │   ├── SecurityConfig.java
│   │   │   └── CarDatabaseApplication.java
│   │   └── resources/
│   │       └── application.yaml
│   └── test/
│       ├── java/
│       └── resources/
│           └── application-test.yaml
├── .gitattributes
├── .gitignore
├── AGENTS.md
├── README.md
├── mvnw
├── mvnw.cmd
└── pom.xml
```

The project structure may evolve as new features are introduced.

## Prerequisites

Install the following before running the application:

- Git.
- Java Development Kit matching the version specified in `pom.xml`.
- MySQL Server.
- IntelliJ IDEA or another compatible development environment.
- Internet access for downloading Maven dependencies.

A separate Maven installation is generally unnecessary because the project includes Maven Wrapper scripts.

Verify the Java installation:

```bash
java -version
```

Verify Maven Wrapper configuration on macOS or Linux:

```bash
./mvnw --version
```

On Windows PowerShell:

```powershell
.\mvnw.cmd --version
```

## Getting Started

### 1. Open the Project

Using IntelliJ IDEA:

1. Open IntelliJ IDEA.
2. Select File > Open.
3. Select the cloned `car-shop-backend` repository directory.
4. Import the Maven project.
5. Configure the appropriate Java SDK.
6. Allow Maven dependencies to resolve.

Developers may use another compatible IDE or editor.

### 2. Configure MySQL

Ensure that MySQL Server is installed and running.

Create or configure a local development database matching the datasource configuration required by the application.

Example:

```sql
CREATE DATABASE cardb;
```

The database name above is illustrative. Use the database name required by your local configuration.

Use an appropriately restricted database account.

Do not use production credentials or a production database for local development.

### 3. Configure Environment Variables

Review:

```text
src/main/resources/application.yaml
```

Configure every required environment variable referenced by the application.

Typical configuration includes:

| Variable | Purpose |
|---|---|
| `DB_HOST` | MySQL host |
| `DB_PORT` | MySQL port |
| `DB_NAME` | Database name |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET` | Secret used to sign access tokens (at least 32 random characters) |

Generate a signing secret with `openssl rand -base64 48`. Never commit it.

The exact environment variable names and required settings are defined by the current application configuration.

Do not hardcode confidential values in source code.

Using IntelliJ IDEA:

1. Navigate to Run > Edit Configurations.
2. Create or select the application run configuration.
3. Set the main class to `com.packt.CarDatabase.CarDatabaseApplication`.
4. Select the appropriate Java SDK and module.
5. Set the working directory to `$PROJECT_DIR$`.
6. Add the required environment variables.
7. Save the configuration.

The `$PROJECT_DIR$` variable resolves the project directory dynamically.

Local run configurations containing secrets must not be committed to GitHub.

Developers using another IDE or terminal must configure the equivalent environment variables in their own development environment.

### 4. Run the Application

Run `CarDatabaseApplication` using IntelliJ IDEA or your preferred development environment.

Alternatively, configure the required environment variables in your terminal and execute the following command.

On macOS or Linux:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

The default local backend URL is:

http://localhost:8080

The actual port may differ depending on local configuration.

## REST API

The application uses REST APIs to communicate with the frontend.

Known endpoints include:

| Method | Endpoint | Purpose | Access |
|---|---|---|---|
| POST | `/login` | Authenticate. Returns an access token and the user in the response body and sets the refresh token as an httpOnly cookie | Public |
| POST | `/auth/refresh` | Rotate the refresh token cookie and return a new access token | Refresh cookie and `X-Requested-With` header |
| POST | `/auth/logout` | Revoke the refresh token and clear the cookie | Refresh cookie and `X-Requested-With` header |
| POST | `/auth/logout-all` | Revoke every session of the authenticated user | Authenticated |
| GET | `/auth/me` | Return the current username and authorities | Authenticated |
| GET | `/api/cars` | Retrieve vehicle inventory | Authenticated |
| POST | `/api/cars` | Create a vehicle | Authenticated |
| PUT, PATCH, DELETE | `/api/cars/**` | Update or delete a vehicle | `ROLE_ADMIN` |

Refer to the current controllers, repositories, and Spring Security configuration for the complete API contract, authentication requirements, and supported operations.

Protected endpoints require valid authentication.

## Authentication and Security

The application uses Spring Security and JWT-based authentication.

The baseline authentication architecture includes:

- User credential validation.
- JWT access token generation.
- Access token validation.
- Refresh token management.
- User authorities.
- Authentication filters.
- Protected REST endpoints.

The frontend and backend must maintain compatible authentication and session management behavior.

### Token and session design

- The access token is a signed JWT that expires after 15 minutes. It carries the user's authorities and is sent in the `Authorization: Bearer` header.
- The refresh token is a random value returned only as an httpOnly cookie (`SameSite=Strict`, `Path=/auth`). It is never in the response body. The server stores only its SHA-256 hash.
- Every refresh rotates the token. Replaying an already-used token after a short grace window revokes all sessions of that user.
- The cookie endpoints (`/auth/refresh`, `/auth/logout`) require the `X-Requested-With` header as a CSRF defence.
- A user's role comes from `AppUser.role` and is mapped to a Spring authority, for example `ADMIN` becomes `ROLE_ADMIN`.
- Updating or deleting cars (`PUT`, `PATCH`, `DELETE` on `/api/**`) requires `ROLE_ADMIN`.

Session and CORS settings in `application.yaml`:

| Property | Purpose |
|---|---|
| `app.cors.allowed-origins` | Allowed frontend origins (comma-separated) |
| `app.auth.cookie-secure` | Sets the `Secure` cookie flag. Must be `true` in production (HTTPS) |
| `app.auth.refresh-idle-minutes` | Server-enforced idle timeout of a refresh token |
| `app.auth.session-max-hours` | Absolute session lifetime |
| `app.auth.refresh-grace-seconds` | Tolerated replay window for concurrent refreshes |

Sensitive credentials, signing secrets, tokens, and private keys must remain outside version control.

## Testing

Run automated tests from the backend repository root.

On macOS or Linux:

```bash
./mvnw clean test
```

On Windows PowerShell:

```powershell
.\mvnw.cmd clean test
```

Run the complete Maven verification lifecycle.

On macOS or Linux:

```bash
./mvnw clean verify
```

On Windows PowerShell:

```powershell
.\mvnw.cmd clean verify
```

Tests may require dedicated environment variables and test database configuration.

The tests run with the `test` profile against an in-memory H2 database and a test-only JWT secret defined in `src/test/resources/application-test.yaml`. No MySQL server or environment variables are needed to run `./mvnw clean test`.

Review:

```text
src/test/resources/application-test.yaml
```

Environment variables configured in an IDE application run configuration may not automatically be available to terminal commands or separate test configurations.

Do not execute destructive integration tests against production or important development data.

## Continuous Integration

![CI](https://github.com/car-shop-app/car-shop-backend/actions/workflows/ci.yml/badge.svg)

Every pull request and every push to `main` runs the **CI** workflow (`.github/workflows/ci.yml`) on GitHub Actions with Java 17:

```bash
./mvnw clean verify
```

The tests use an in-memory H2 database and a test-only JWT secret, so the workflow needs no secrets or external services. Run the same command locally before opening a pull request.

## Build

Create the application package.

On macOS or Linux:

```bash
./mvnw clean package
```

On Windows PowerShell:

```powershell
.\mvnw.cmd clean package
```

Build artifacts are generated under:

```text
target/
```

Generated build artifacts must not be committed to Git.

## Frontend Integration

The frontend repository is available at:

https://github.com/car-shop-app/car-shop-frontend

The default local development URLs are:

| Application | URL |
|---|---|
| Backend | http://localhost:8080 |
| Frontend | http://localhost:5173 |

Start the backend before testing integrated frontend functionality.

Ensure that frontend API configuration and backend CORS and security settings are compatible.

Refer to the frontend repository's README for frontend setup instructions.

## Development Workflow

This repository follows GitHub Flow.

The `main` branch represents the stable application.

All development changes must follow this workflow:

```text
Requirement
    |
Create development branch
    |
Implement changes incrementally
    |
Test and verify
    |
Commit and push
    |
Create pull request
    |
Project owner review and approval
    |
Merge into main
```

Before starting development, verify that the terminal is open at the backend repository root.

```bash
git status
git branch --show-current
git remote -v
```

After confirming there are no unrelated changes, synchronize `main` and create a development branch.

Example:

```bash
git switch main &&
git pull --ff-only origin main &&
git switch -c feature/user-registration
```

After implementing and testing the changes, review and stage the relevant files.

```bash
git status
git diff
git add src/main src/test
git diff --cached
```

Commit and push the development branch.

```bash
git commit -m "feat: implement user registration API"
git push -u origin feature/user-registration
```

Create a pull request targeting `main`.

Do not merge without explicit project owner approval.

Features affecting both frontend and backend require separate branches and pull requests in each repository.

For complete development policies and AI coding agent instructions, read [AGENTS.md](AGENTS.md).

## Versioning

The application follows Semantic Versioning.

| Version | Description |
|---|---|
| `v1.0.0` | Initial working backend baseline |

Frontend and backend versions may evolve independently.

Published release tags provide identifiable recovery points.

To inspect the initial baseline without changing `main`:

```bash
git switch -c recovery/v1.0.0 v1.0.0
```

Only create new release tags after the relevant changes have been merged, verified, and approved.

Do not overwrite existing published release tags.

## Portability

The application must remain independent of individual development environments.

- Use repository-relative filesystem paths.
- Do not hardcode developer-specific absolute paths.
- Use environment variables for environment-specific configuration.
- Do not assume a particular operating system or IDE.
- Keep local IDE configurations and confidential settings outside version control.
- Resolve repository locations dynamically when performing automated operations.

## Security

Never commit:

- Database credentials.
- JWT signing secrets.
- Authentication tokens.
- Private keys.
- Sensitive environment files.
- Authentication cookies.
- Local IDE configurations containing credentials.

Review staged changes before committing.

## Future Development

Potential improvements include:

- Database migrations using Flyway or another approved migration framework.
- Expanded API documentation.
- Additional business functionality.
- Improved validation and exception handling.
- Expanded unit and integration testing.
- GitHub Actions CI/CD.
- Containerization and deployment automation.
- Logging and monitoring improvements.

These are potential enhancements, not claims of existing functionality.

Each improvement must be implemented through the established branch and pull request workflow.

## Maintainer

Kevin Chemutai

GitHub organization: https://github.com/car-shop-app

## Project Status

Active incremental development.

The initial `v1.0.0` baseline was verified locally with the frontend before being committed and tagged.


#### Alternative: a local `.env` file

To run from the terminal or any IDE without exporting variables, copy the example file and fill in your own values:

```bash
cp .env.example .env
```

`.env` is ignored by Git and must never be committed. Do not put quotes around values. Environment variables that are set in your shell or IDE take priority over values in `.env`.