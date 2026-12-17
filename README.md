# E-commerce Platform JPA — Group 4

Spring Boot / Spring Data JPA workshop, Part 1. This project implements the customer, address and user profile persistence foundation with one-to-one relationships.

- [Workshop requirements](docs/WORKSHOP.md)
- [Task assignments and checklist](docs/TASKS.md)
- [Contribution workflow](CONTRIBUTING.md)

## Team

| Member | GitHub |
| --- | --- |
| Anas (team lead) | [@jackaldzn-blip](https://github.com/jackaldzn-blip) |
| Jay | [@JayB111](https://github.com/JayB111) |
| Tuku | [@tukue](https://github.com/tukue) |
| Carl | [@Matojotam](https://github.com/Matojotam) |
| Padma | [@Padmaqaauto](https://github.com/Padmaqaauto) |

## Setup

JDK **25** (Temurin recommended), Git and optionally MySQL. Spring Boot 4.2.0 and Maven Wrapper are supplied by the project generated with Spring Initializr.

```powershell
git clone https://github.com/jackaldzn-blip/ecommerce-platform-jpa.git
cd ecommerce-platform-jpa
java -version
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```

On Linux/macOS, use `bash ./mvnw` instead of `.\mvnw.cmd`.

The default H2 in-memory database needs no installation. Data is temporary; the schema is recreated for each application lifecycle. Tests use an isolated H2 database. The application currently has no REST endpoints.

## MySQL development (optional locally; verify before submission)

Create a local database named `ecommerce_jpa` and grant your local development user privileges on that database. Do not use a production database. The mysql profile uses Hibernate schema update for development only.

Set environment variables in PowerShell (replace placeholders with your own local credentials):

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/ecommerce_jpa"
$env:DB_USERNAME = "your_local_user"
$env:DB_PASSWORD = "your_local_password"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

Stop the application with Ctrl+C. Do not commit credentials. Tests should run using the default H2 configuration without activating mysql.

## Git workflow

Start individual branches from `feature/jpa-part1`. Submit pull requests to that integration branch; the lead coordinates the final merge into main. See [CONTRIBUTING.md](CONTRIBUTING.md).

GitHub Actions runs the Maven verification build with Java 25 on relevant pushes and pull requests.
