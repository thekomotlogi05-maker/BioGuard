# BioGuard - Biometric Fintech & Risk Mitigation Engine

BioGuard is a biometric-assisted fintech security prototype designed to demonstrate how biometric risk assessment, transaction monitoring and duress detection can work together to improve the security of digital financial transactions.

The system combines a Spring Boot backend, a web-based interface and a PostgreSQL database. It provides separate user and administrator experiences, with security controls designed to identify potentially risky transactions and support administrative monitoring.

## Key Features

### Authentication and User Management
- User registration and login.
- JWT-based authentication.
- Role-based access control for users and administrators.
- BCrypt password hashing.
- Login rate limiting.
- Account locking and administrative unlocking.

### Biometric Risk Assessment
- Fingerprint verification status recorded as part of a biometric assessment.
- Heart-rate readings used as an additional risk indicator.
- Risk classification into LOW, ELEVATED, HIGH and CRITICAL levels.
- Transaction restrictions based on biometric risk assessments.
- Assessment expiry checks.

### Digital Wallet and Transactions
- ZAR wallet management.
- Deposits, withdrawals and transfers.
- Transaction history.
- Incoming and outgoing transaction tracking.
- Configurable per-transaction limits.
- Daily withdrawal and transfer limits.
- Biometric risk checks before sensitive transactions.

### Duress Detection
- Duress credential management.
- Duress verification requests.
- Duress event recording.
- Events flagged for administrative review.
- Administrative monitoring of reported events.

### Audit Logging and Administration
- Administrative dashboard.
- User management.
- Account unlocking.
- Duress event monitoring.
- Audit log access.
- Role-restricted administrative operations.

## Technology Stack

| Component | Technology |
|---|---|
| Backend | Java, Spring Boot 4.1.2 |
| Web layer | Spring MVC |
| Security | Spring Security, JWT |
| Password hashing | BCrypt |
| Database | PostgreSQL |
| Persistence | Spring Data JPA, Hibernate |
| Validation | Jakarta Bean Validation |
| Frontend | HTML, CSS, JavaScript |
| Build tool | Maven Wrapper |
| Development environment | IntelliJ IDEA |
| Cloud database | AWS RDS for PostgreSQL |

## Architecture

BioGuard follows a layered backend architecture:

- **Controller:** Handles HTTP requests and API endpoints.
- **DTO:** Defines request and response data structures.
- **Entity:** Represents database records.
- **Repository:** Provides database access through Spring Data JPA.
- **Service:** Contains business logic, transaction processing and risk assessment.
- **Security:** Handles JWT authentication, password configuration and authorization.
- **Exception:** Provides centralized exception handling.

The frontend is served from Spring Boot's static resources.

## Project Structure

```text
BioGuard/
â”œâ”€â”€ src/
â”‚   â””â”€â”€ main/
â”‚       â”œâ”€â”€ java/org/example/bioguard/
â”‚       â”‚   â”œâ”€â”€ controller/
â”‚       â”‚   â”œâ”€â”€ dto/
â”‚       â”‚   â”œâ”€â”€ entity/
â”‚       â”‚   â”œâ”€â”€ exception/
â”‚       â”‚   â”œâ”€â”€ repository/
â”‚       â”‚   â”œâ”€â”€ security/
â”‚       â”‚   â”œâ”€â”€ service/
â”‚       â”‚   â””â”€â”€ BioGuardApplication.java
â”‚       â””â”€â”€ resources/
â”‚           â””â”€â”€ static/
â”‚               â””â”€â”€ index.html
â”œâ”€â”€ pom.xml
â”œâ”€â”€ mvnw
â”œâ”€â”€ mvnw.cmd
â””â”€â”€ README.md
```

## Getting Started

### Prerequisites

- Java 25 or a compatible configured Java environment.
- PostgreSQL database.
- Git.
- IntelliJ IDEA or another Java IDE.

### Clone the Repository

```bash
git clone https://github.com/thekomotlogi05-maker/BioGuard.git
cd BioGuard
```

### Configure Environment Variables

BioGuard uses environment variables for database connectivity and JWT configuration.

Configure the following variables in your development environment:

| Variable | Description |
|---|---|
| `DB_URL` | PostgreSQL JDBC connection URL |
| `DB_USERNAME` | PostgreSQL username |
| `DB_PASSWORD` | PostgreSQL password |
| `JWT_SECRET` | Secret key used for JWT signing |

Example JDBC URL:

```text
jdbc:postgresql://localhost:5432/bioguard?sslmode=require
```

Use the appropriate connection URL for your database environment. Do not commit passwords, JWT secrets or other credentials to GitHub.

### Run the Application

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Ensure the required environment variables are available in the same process or configure them in your IDE's run configuration.

Alternatively, run `BioGuardApplication.java` from IntelliJ IDEA.

Open the application in your browser:

```text
http://localhost:8080/
```

## Core API Endpoints

The backend exposes REST endpoints under `/api/v1`.

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/users/register` | Register a user |
| POST | `/api/v1/users/login` | Authenticate a user |
| POST | `/api/v1/biometrics/record` | Record biometric assessment data |
| GET | `/api/v1/wallets/me` | Retrieve the authenticated user's wallet |
| POST | `/api/v1/wallets/withdraw` | Withdraw funds |
| POST | `/api/v1/wallets/transfer` | Transfer funds |
| GET | `/api/v1/wallets/transactions` | Retrieve wallet transaction history |
| GET | `/api/v1/admin/users` | Administrative user management |
| GET | `/api/v1/admin/audit-logs` | Retrieve audit logs |

Authenticated endpoints require a valid JWT bearer token. Administrative endpoints require the appropriate administrator role.

## Testing

Run the automated test suite using the Maven Wrapper:

```powershell
.\mvnw.cmd test
```

The project has previously completed a test run with **68 tests passing and zero failures or errors**.

## Security Considerations

BioGuard demonstrates several security-oriented practices:

- JWT-based authentication.
- BCrypt password hashing.
- Role-based access restrictions.
- Login rate limiting.
- Transaction limits.
- Biometric risk-based transaction restrictions.
- Audit logging.
- Environment-based secret configuration.

This is a portfolio prototype and should not be treated as a production banking platform. A production deployment would require additional security testing, operational monitoring, compliance reviews and integration with certified biometric hardware.

## Current Limitations

- Fingerprint verification is represented by application-provided verification data; no physical fingerprint scanner is integrated.
- Heart-rate readings are supplied to the application; no physical heart-rate sensor is integrated.
- The project demonstrates risk mitigation and duress-event workflows but is not a replacement for a regulated banking security platform.
- Production deployment would require further infrastructure hardening and independent security assessment.

## Project Objective

BioGuard explores how biometric signals, transaction monitoring and duress detection can be combined to support safer digital financial services.

The project demonstrates practical software engineering concepts including REST API development, authentication, database design, transaction processing, risk-based decision-making and cloud database integration.

## Author

**Theko Motlogi**

BSc Computer Science and Mathematics
North-West University

GitHub: [thekomotlogi05-maker](https://github.com/thekomotlogi05-maker)

## Application Screenshots

### Security Dashboard

![BioGuard Security Dashboard](docs/screenshots/security-dashboard.png)

### Security Dashboard - Additional View

![BioGuard Security Dashboard Additional View](docs/screenshots/security-dashboard2.png)
