# Workshop report — E-commerce Platform JPA (Part 1)

**Group:** 4  
**Date:** 17 December 2026  
**Workshop start:** 09:30 (local time)  
**Prepared by:** Anas, team lead  
**Repository:** [ecommerce-platform-jpa](https://github.com/jackaldzn-blip/ecommerce-platform-jpa)

## 1. Objective and scope

The objective of Part 1 was to build the persistence foundation of an e-commerce platform using Spring Boot, Spring Data JPA and Hibernate, with particular emphasis on mandatory and optional one-to-one relationships. The group implemented the Customer, Address and UserProfile entities, their repository interfaces, persistence constraints and automated tests. We also implemented all applicable optional requirements and agreed on additional Jakarta Bean Validation as a team enhancement.

Part 1 deliberately focuses on the persistence layer. Services, REST controllers and a user interface are outside the current workshop scope.

## 2. Kick-off, discussion and task allocation

We started the workshop at 09:30. Our initial discussion focused on understanding the requirements, dividing responsibilities, managing dependencies between members' tasks and agreeing on a Git workflow that could be reused in future workshop parts. We wanted everyone to contribute actual implementation, automated tests and documentation rather than assigning separate development and documentation-only roles.

We agreed to keep the repository simple, use one central task checklist instead of individual GitHub issues, and coordinate shared entity changes before merging.

| Member | Assigned responsibility |
| --- | --- |
| Anas (team lead) | Project initialization, Java/Maven configuration, H2 and MySQL setup, CI, owning-side relationships, cascading and orphan removal, integration, final verification and workshop report. |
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

This diagram represents the agreed workflow. In practice, Tuku retained an earlier branch name as a legacy exception, and Padma integrated some commits directly into the integration branch. We preserved their contributions and clarified the agreed process for future work. Pull requests that mistakenly targeted main were redirected or closed, and PR #3 was reserved for final integration. The team used CI and peer feedback to identify issues before integration.

| Contribution | Integration record |
| --- | --- |
| Base Customer and UserProfile implementations | PRs #2 and #1 |
| Address implementation and follow-up | Direct integration commits, including e0eecd3 and 9703c28 |
| Owning-side relationships and lifecycle | PR #4 |
| Inverse profile relationship | PR #5 |
| Timestamp and database constraint tests | PR #7 |
| Remaining customer queries | PR #8 |
| Bean Validation and timestamp precision fix | PR #9 |

The sequence mattered: the base entities had to exist before the owning-side mappings, the inverse mapping depended on Customer.profile, address-dependent queries required Customer.address, and creation-date queries required the timestamp callback. We synchronized task branches as those dependencies became available.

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

The customer count by zip code belongs in CustomerRepository because customers are the records being counted. The optional profile creation-date query is not applicable to the specified UserProfile model, which has no createdAt field. All other applicable optional queries are implemented.

## 5. Challenges and resolutions

| Challenge | Resolution |
| --- | --- |
| Relationship-dependent tests could not compile before the owning-side mapping was integrated. | Merge the owning mapping first, synchronize the dependent branch and rerun CI. |
| Adding a mandatory address changed valid Customer test fixtures. | Supply a new valid Address in each customer fixture and coordinate changes across repositories. |
| Pull requests occasionally targeted main rather than the integration branch. | Correct the target and reserve one PR for final integration. |
| Reloading a timestamp exposed Java/database precision differences. | Clear the persistence context and compare with a one-microsecond tolerance in the preservation test. |
| Bean Validation changes where invalid data is rejected. | Adapt relevant tests to expect Jakarta ConstraintViolationException while preserving database uniqueness tests. |
| Existing MySQL schema retained a nullable created_at column after the entity mapping changed. | Check for null rows, then explicitly correct the local column to NOT NULL and inspect the resulting DDL. |

An initial CI run also failed while downloading Maven; subsequent runs succeeded. These experiences reinforced the importance of small, coordinated contributions, synchronized branches and repeatable testing.

## 6. Testing and verification

On 17 December 2026 at 14:17:51, the local integrated development build completed successfully using `./mvnw clean verify` (Windows command: `.\mvnw.cmd clean verify`).

| Verification | Result |
| --- | --- |
| Automated tests (H2) | 60 passed |
| Failures / errors / skipped | 0 / 0 / 0 |
| Build duration | 15.882 seconds |
| Executable JAR | Packaged successfully |
| Integrated development CI | [Run 50061831297 — passed](https://github.com/jackaldzn-blip/ecommerce-platform-jpa/actions/runs/50061831297) |
| Verified development commit | `9be5758` |

Tests cover entity persistence, generated identifiers, all applicable query methods, association navigation, mandatory address and optional profile, one-to-one uniqueness, cascading, orphan removal, timestamps and validation. The H2 tests are distinct from the manual MySQL startup/schema checks.

### MySQL verification

The application started using the mysql profile with Java 25.0.4.1 and MySQL 8.4.9 at 14:20 on 17 December 2026. Hikari connected to the ecommerce_jpa database, Hibernate initialized the persistence unit, Spring Data discovered three repository interfaces, and Tomcat started on port 8080. Application startup took 4.108 seconds.

We inspected the actual schema using:

```sql
SHOW TABLES;
SHOW CREATE TABLE customers;
SHOW CREATE TABLE addresses;
SHOW CREATE TABLE user_profiles;
```

The three expected tables were present. All identifiers use BIGINT AUTO_INCREMENT. Customer names are VARCHAR(100), email is VARCHAR(150) NOT NULL UNIQUE, address_id is NOT NULL UNIQUE and profile_id is nullable UNIQUE; both foreign keys reference the expected primary keys. Profile nickname and phone number are VARCHAR(100) NOT NULL, bio is nullable VARCHAR(500), and all address fields are NOT NULL.

The existing MySQL customers.created_at column was initially nullable, despite the final entity mapping. We checked that no rows had null timestamps, then ran:

```sql
SELECT COUNT(*) AS missing_timestamps FROM customers WHERE created_at IS NULL;
-- Verified result: 0
ALTER TABLE customers MODIFY COLUMN created_at DATETIME(6) NOT NULL;
```

The alteration completed without warnings or affected records, and a second SHOW CREATE TABLE confirmed the corrected non-null timestamp. This was a local development schema correction, not an automated migration. New installations can generate the schema directly from the final mappings. The MySQL profile uses ddl-auto=update only for local development; production schema changes should use explicit versioned migrations.

## 7. Future development

Our initial branching and allocation discussion also considered how this foundation could support future workshop parts. We intend to reuse the part-specific branch naming, common integration branch and centralized task checklist while allocating work according to the next instructor requirements.

Possible subsequent development includes service-layer business logic and transactions, REST controllers and DTOs, additional domain entities and relationships, centralized error handling, API tests, and eventually a presentation layer if needed. These are possible directions, not additional Part 1 deliverables. Versioned database migrations and broader MySQL integration tests would also strengthen a future production-oriented implementation.

## 8. Outcome and submission

The group completed the required persistence foundation, all applicable optional requirements and the additional Bean Validation enhancement. All five members contributed implementation and tests. The integrated development baseline passed 60 automated tests and the local MySQL startup and schema verification. The final configuration and documentation cleanup includes disabling the unnecessary H2 console in the MySQL profile.

The final integration is tracked in [PR #3](https://github.com/jackaldzn-blip/ecommerce-platform-jpa/pull/3), with final cleanup CI and merge status visible on GitHub. Instructor submission is a separate step and is not claimed complete in this report.

## References

- [Original workshop requirements](WORKSHOP.md)
- [Task allocation and checklist](TASKS.md)
- [Contribution workflow](../CONTRIBUTING.md)
- [Application setup and verification](../README.md)
- [GitHub pull requests](https://github.com/jackaldzn-blip/ecommerce-platform-jpa/pulls?q=is%3Apr)
- [GitHub Actions](https://github.com/jackaldzn-blip/ecommerce-platform-jpa/actions)
