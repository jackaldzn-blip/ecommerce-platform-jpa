# E-commerce Platform JPA — Group 4

Spring Boot / Spring Data JPA workshop, Part 1. The workshop builds the customer, address and user profile persistence foundation with one-to-one relationships. 

- [Workshop requirements](docs/WORKSHOP.md)
- [Task assignments and checklist](docs/TASKS.md)
- [Contribution workflow](CONTRIBUTING.md)
- [Workshop report](docs/WORKSHOP_REPORT.md)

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

The default H2 in-memory database needs no installation. Data is temporary; the schema is recreated for each application lifecycle. Tests use an isolated H2 database. Part 1 is a persistence-layer foundation; it has no service layer, REST endpoints or application UI.

## MySQL development

Create a local database named `ecommerce_jpa` and grant your local development user privileges on that database. Do not use a production database. The mysql profile uses Hibernate schema update for development only.

Set environment variables in PowerShell. Use your own local database username and enter its password at the credential prompt:

```powershell
$env:DB_URL = "jdbc:mysql://127.0.0.1:3306/ecommerce_jpa"
$env:DB_USERNAME = "your_local_user"
$credential = Get-Credential -UserName $env:DB_USERNAME -Message "Enter MySQL password"
$env:DB_PASSWORD = $credential.GetNetworkCredential().Password
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

A successful startup shows the mysql profile, a HikariPool connection using MySQL Connector/J, MySQLDialect and the application startup message. Stop the application with Ctrl+C. Do not commit credentials; remove the session password with `Remove-Item Env:DB_PASSWORD` when finished. Tests should run using the default H2 configuration without activating mysql.

## Verification

Run `./mvnw clean verify` to test the application (or `.\mvnw.cmd clean verify` on Windows). Tests use H2. For MySQL schema verification and the workshop results, see the [workshop report](docs/WORKSHOP_REPORT.md).

## Git workflow

Start task branches from `feature/jpa-part1`, using `feature/jpa-part1-<task>` (for example, `feature/jpa-part1-customer`). Use the workshop part and task name, not a person's name. Future parts follow `feature/jpa-part<N>` for integration and `feature/jpa-part<N>-<task>` for task branches. Submit pull requests to that integration branch; the lead coordinates the final merge into main. See [CONTRIBUTING.md](CONTRIBUTING.md).

GitHub Actions runs the Maven verification build with Java 25 on relevant pushes and pull requests.
