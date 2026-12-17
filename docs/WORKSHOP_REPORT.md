# Workshop report — E-commerce Platform JPA (Part 1)

**Group:** 4 
**Date:** 17 December 2026 
**Prepared by:** Anas, team lead 
**Repository:** [ecommerce-platform-jpa](https://github.com/jackaldzn-blip/ecommerce-platform-jpa)

## 1. Objective and scope

The aim was to build the persistence foundation of an e-commerce platform using Spring Boot and Spring Data JPA, focusing on one-to-one relationships between Customer, Address and UserProfile. Services, REST controllers and a user interface are outside the scope of Part 1.

## 2. Kick-off, discussion and task allocation

We started the workshop at 09:30. Our initial discussion focused on understanding the requirements, dividing responsibilities, managing dependencies between members' tasks and agreeing on a Git workflow that could be reused in future workshop parts. We wanted everyone to contribute actual implementation, automated tests and documentation rather than assigning separate development and documentation-only roles.

We agreed to keep the repository simple, use one central task checklist instead of individual GitHub issues, and coordinate shared entity changes before merging.

| Member | Assigned responsibility |
| --- | --- |
| Anas | Project setup, JPA relationships and lifecycle, integration, verification and reporting. |
| Jay | Customer entity, CustomerRepository, required and optional customer queries, and automated tests. |
| Tuku | UserProfile entity and repository, profile queries, inverse one-to-one mapping and automated tests. |
| Padma | Address entity and repository, address queries, customer count by zip code and automated tests. |
| Carl | Customer creation timestamp and lifecycle tests, persistence constraint verification and additional Bean Validation. |

The full allocation and completion checklist is maintained in [TASKS.md](TASKS.md).

## 3. Branching and collaborative development

We discussed using a separate integration branch for each workshop part and descriptive task branches rather than branches named after individual developers. This gives future parts a consistent structure and allows the group to develop in parallel without destabilizing the main branch.

- `main`: shared stable baseline and final integrated result.
- `feature/jpa-part1`: integration branch for the current workshop.
- `feature/jpa-part1-<task>`: focused task branches, targeting the integration branch through pull requests.
- Future parts: `feature/jpa-part<N>` and `feature/jpa-part<N>-<task>`.

```mermaid
flowchart TD
    M[main] --> I[feature/jpa-part1]
    I --> A[relationships]
    I --> J[customer]
    I --> T[user-profile]
    I --> P[address]
    I --> C[lifecycle-validation]
    A --> R[Review and Maven CI]
    J --> R
    T --> R
    P --> R
    C --> R
    R --> V[Integration and final verification]
    V --> F[PR #3 into main]
```

Some contributions used an earlier branch name or were pushed directly to the integration branch. Pull requests targeting main prematurely were corrected, and PR #3 became the final integration PR.

We integrated the base entities first, then the relationships and timestamp callback, followed by dependent queries and validation.

## 4. Implementation

The project was generated with Spring Initializr and uses Java 25, Spring Boot 4.2.0, Hibernate ORM 7.4.15, Maven Wrapper, Spring Data JPA, Jakarta Validation, Lombok, H2 for automated testing and MySQL for local development.

### Domain model

```mermaid
erDiagram
    ADDRESSES {
        BIGINT id PK
        VARCHAR street
        VARCHAR city
        VARCHAR zip_code
    }
    CUSTOMERS {
        BIGINT id PK
        VARCHAR first_name
        VARCHAR last_name
        VARCHAR email UK
        DATETIME created_at
        BIGINT address_id FK,UK
        BIGINT profile_id FK,UK
    }
    USER_PROFILES {
        BIGINT id PK
        VARCHAR nickname
        VARCHAR phone_number
        VARCHAR bio
    }
    ADDRESSES ||--o| CUSTOMERS : address_id
    USER_PROFILES o|--o| CUSTOMERS : profile_id
```

Customer owns both foreign keys. Every persisted Customer must reference exactly one Address; a UserProfile is optional. Unique foreign keys prevent two customers sharing the same address or profile. Address has no inverse reference. UserProfile provides the inverse navigation through `mappedBy = "profile"`, without another foreign key.

Both Customer associations use `CascadeType.ALL` and `orphanRemoval = true`. The chosen lifecycle treats associated records as exclusively owned when attached to a customer. JPA propagates persistence and deletion operations and removes replaced or detached orphans; this is ORM behavior, not a database ON DELETE CASCADE rule.

The creation timestamp is populated in `@PrePersist` and mapped as non-updatable and non-null. Bean Validation supplements database constraints with checks for blank mandatory values, supported lengths and valid customer email format.

### Repository requirements

| Repository | Required queries | Optional queries implemented |
| --- | --- | --- |
| CustomerRepository | Unique email, case-insensitive last name, address city | Email keyword, creation date after/between, count by city, email existence; customer count by zip code in coordination with Address |
| UserProfileRepository | Nickname, partial phone number | Non-null bio, nickname prefix, phone prefix count |
| AddressRepository | Zip code | City, street, zip prefix |

The customer count by zip code belongs in CustomerRepository because customers are the records being counted. The optional profile creation-date query is not applicable to the specified UserProfile model, which has no createdAt field.

## 5. Challenges and resolutions

| Challenge | Resolution |
| --- | --- |
| Relationship-dependent tests could not compile before the owning-side mapping was integrated. | Merge the owning mapping first, synchronize the dependent branch and rerun CI. |
| Adding a mandatory address changed valid Customer test fixtures. | Supply a new valid Address in each customer fixture and coordinate changes across repositories. |
| Pull requests occasionally targeted main rather than the integration branch. | Correct the target and reserve one PR for final integration. |
| Reloading a timestamp exposed Java/database precision differences. | Clear the persistence context and compare with a one-microsecond tolerance in the preservation test. |
| Bean Validation changes where invalid data is rejected. | Adapt relevant tests to expect Jakarta ConstraintViolationException while preserving database uniqueness tests. |
| Existing MySQL schema retained a nullable created_at column after the entity mapping changed. | Check for null rows, then explicitly correct the local column to NOT NULL and inspect the resulting DDL. |

## 6. Testing and verification

The final development build passed **60 automated tests**, with no failures, errors or skipped tests. Maven packaged the executable JAR, and the final integration CI passed. Tests cover repository queries, persistence, relationships, cascading, orphan removal, timestamps and validation using H2.

### MySQL verification

We also started the application using the MySQL profile and verified the connection to MySQL 8.4.9 and initialization of all three JPA repositories.

We inspected the actual schema using:

```sql
SHOW TABLES;
SHOW CREATE TABLE customers;
SHOW CREATE TABLE addresses;
SHOW CREATE TABLE user_profiles;
```

The generated tables matched the required identifiers, column lengths, foreign keys and uniqueness constraints.

The existing MySQL customers.created_at column was initially nullable, despite the final entity mapping. We checked that no rows had null timestamps, then ran:

```sql
SELECT COUNT(*) AS missing_timestamps FROM customers WHERE created_at IS NULL;
-- Verified result: 0
ALTER TABLE customers MODIFY COLUMN created_at DATETIME(6) NOT NULL;
```

The alteration succeeded. This was a local schema correction, not an automated migration.

## 7. Future development

We agreed to reuse the part-specific branching strategy and central task checklist for future workshop parts. Depending on the next requirements, the persistence foundation could be extended with services, REST controllers, additional entities and relationships, and eventually a user interface. Versioned database migrations and MySQL integration tests would also be useful.

## 8. Outcome

All required and applicable optional development tasks and the additional Bean Validation enhancement were integrated into main through [PR #3](https://github.com/jackaldzn-blip/ecommerce-platform-jpa/pull/3). The report and repository are ready for instructor submission.

## References

- [Original workshop requirements](WORKSHOP.md)
- [Task allocation and checklist](TASKS.md)
- [Contribution workflow](../CONTRIBUTING.md)
- [Application setup and verification](../README.md)
- [GitHub pull requests](https://github.com/jackaldzn-blip/ecommerce-platform-jpa/pulls?q=is%3Apr)
- [GitHub Actions](https://github.com/jackaldzn-blip/ecommerce-platform-jpa/actions)
