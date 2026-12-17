# Group 4 — Part 1 task assignments

Team lead: Anas (@jackaldzn-blip). Original requirements: [WORKSHOP.md](WORKSHOP.md).

This is the single task checklist. Everyone implements and tests their own work, documents decisions in their pull requests and reviews another member's code. Optional workshop tasks and additional team enhancements are identified separately.

| Member | GitHub | Branch | Responsibility |
| --- | --- | --- | --- |
| Anas | @jackaldzn-blip | feature/jpa-part1-relationships | Setup, owning-side mappings, association lifecycle, integration |
| Jay | @JayB111 | feature/jpa-part1-customer | Customer entity and repository |
| Tuku | @tukue | feature/jpa-part1-user-profile | UserProfile entity and repository |
| Padma | @Padmaqaauto | feature/jpa-part1-address | Address entity and repository |
| Carl | @Matojotam | feature/jpa-part1-lifecycle-validation | Customer creation timestamp and entity validation |

Branch naming: `feature/jpa-part1-<task>` for Part 1 work. All task branches start from and target `feature/jpa-part1`. Use descriptive task names, not member names. Future workshop parts follow the same convention.

## Anas — Project setup and relationships

Required:
- [x] Generate Maven project with Spring Initializr and workshop dependencies; commit and push starter.
- [x] Verify Java 25 baseline: local Maven clean verify passed (1 test, 0 failures/errors/skips; executable JAR packaged).
- [x] Verify H2 application-context test.
- [x] Verify MySQL 8.4.9 connection and application startup using the mysql profile (17 December 2026).
- [x] Configure CI and verify a successful build on feature/jpa-part1.
- [x] Verify a successful subsequent main CI build (initial Maven download failure resolved in later runs).
- [x] Confirm all four collaborators can contribute to the shared repository (contributions recorded in Git history).
- [ ] Share the repository link with the instructor (submission confirmation pending).
- [x] Map Customer.address as mandatory unidirectional One-to-One using address_id.
- [x] Map Customer.profile as optional owning-side One-to-One using profile_id; coordinate inverse mapping with Tuku.
- [x] Test persistence, foreign keys, mandatory address and optional profile; verify one-to-one uniqueness.
- [x] Coordinate integration and peer feedback; review the final MySQL schema and correct the existing created_at nullability.
- [x] Verify integrated development commit 9be5758 locally: 60 tests passed, zero failures/errors/skips; executable JAR packaged. CI run 50061831297 passed.
- [x] Prepare the final workshop report and documentation; disable the H2 console in the MySQL profile.
- [ ] Confirm final cleanup CI and merge PR #3 into main.

Optional:
- [x] Automatically save and delete associated records with the customer, and delete records when their association is removed; cover both associations with automated tests.

Relationship implementation: Customer stores both unique foreign keys. Address is mandatory; profile is optional. Saving or deleting a customer also saves or deletes its associated records. Removing or replacing an association deletes the previous associated record, since each address and profile belongs to one customer in this workshop. Nine persistence tests cover foreign keys, optional associations, uniqueness and automatic deletion. Java 25 Maven CI passed for the implementation (GitHub Actions run 50032302857); PR #4 was approved and merged; combined integration CI passed (run 50035440484). Tuku implemented the inverse mapping (PR #5); Carl implemented timestamps and validation (PRs #7 and #9).

## Jay — Customer

Required:
- [x] Map customers table, IDENTITY primary key, firstName and lastName mandatory (100), email mandatory and unique (150), and Instant createdAt. Carl owns timestamp callback; Anas owns relationship fields.
- [x] Implement CustomerRepository extending JpaRepository<Customer, Long>.
- [x] Query by unique email and case-insensitive last name.
- [x] Query by address city after Customer.address is mapped.
- [x] Write initial automated customer persistence and repository tests (4 tests in PR #2).
- [x] Extend tests to cover remaining queries. The relationship contribution supplies a mandatory address in the existing customer test fixture.

Optional:
- [x] Query by email keyword, creation date after/between, count by address city, exists by email.
- [x] Test all implemented optional queries.

## Tuku — UserProfile

Required:
- [x] Map user_profiles table, IDENTITY primary key, mandatory nickname and phoneNumber (100), optional bio (500).
- [x] Implement UserProfileRepository extending JpaRepository<UserProfile, Long>.
- [x] Query by nickname and partial phone number; nickname is not specified as unique, so allow multiple results.
- [x] Write automated profile persistence and query tests.

Optional:
- [x] Add inverse One-to-One using mappedBy = "profile" after Anas adds Customer.profile; test navigation.
- [x] Query non-null bio, nickname prefix, count by phone prefix; test these queries.
- Profile creation-date query is conditional and not applicable to the specified model (no createdAt field).

Verification: `bash ./mvnw -B clean verify` passed on Java 25 with 33 tests, including 12 profile repository tests and 2 inverse navigation tests; no failures/errors/skips. Profile tests cover persistence and updates, duplicate nicknames, required and optional queries, null constraints and column length boundaries. PR #5 uses the existing feature/part1-user-profile branch as a legacy exception; future task branches should use the standardized name in the table. PR #5 was synchronized with feature/jpa-part1 and merged after PR #4. It adds UserProfile.customer with mappedBy = "profile" and navigation tests, using Anas's owning Customer.profile mapping unchanged. Set the association through Customer.profile, which owns the foreign key; reload to observe the inverse reference. Tests cover navigation in both directions after clearing the persistence context and a standalone profile without a customer.

## Padma — Address

Required:
- [x] Map addresses table, IDENTITY primary key, mandatory street, city and zipCode; no Customer back-reference.
- [x] Implement AddressRepository extending JpaRepository<Address, Long>.
- [x] Query addresses by zip code.
- [x] Write automated address persistence and query tests.

Optional:
- [x] Query by city, street and zip code prefix.
- [x] Implement count of customers by zip code in CustomerRepository in coordination with Jay after Customer.address exists.
- [x] Test implemented optional queries.

Address base implementation is integrated (commit e0eecd3); the follow-up count query and additional address tests were integrated by commit 9703c28. The Address entity retains @NotBlank on street, city and zipCode.

## Carl — Persistence lifecycle and validation

Required:
- [x] Populate Customer.createdAt on initial persistence (e.g. @PrePersist); preserve creation time on updates.
- [x] Test timestamp creation and preservation.
- [x] Verify mandatory fields, lengths and unique email against the database schema with automated tests.

Team enhancement:
- [x] Add appropriate Jakarta Bean Validation annotations to the three entities, aligned with the workshop constraints; test invalid values. Coordinate changes with entity owners. Do not duplicate their column mappings.

## Implementation and merge order

1. Anas prepares the common baseline on main and creates feature/jpa-part1 (completed).
2. Base entity/repository work is integrated (Jay PR #2, Tuku PR #1, Padma commit e0eecd3). Defer relationship-dependent queries and tests until their paths exist; do not merge a repository method whose property path is absent.
3. Carl adds the timestamp callback after the Customer fields exist, before timestamp-dependent persistence tests. Anas adds owning-side associations after base entities are present. Tuku then adds the inverse mapping. Coordinate Customer test fixtures so mandatory addresses are supplied once the relationship exists.
4. Jay and Padma finish relationship-dependent queries; Carl adds validation once entity mappings are stable. Everyone runs the complete test suite and reviews another member's code.
5. Final MySQL startup/schema inspection and the 60-test local build are verified. Final documentation and configuration cleanup are recorded here. PR #3 is the final integration PR from feature/jpa-part1 to main; merge only after the cleanup CI passes. Instructor submission remains a separate confirmation.

## Definition of done

- Implementation and own automated tests complete; Maven verify passes on Java 25.
- Descriptive commits; pull request targets feature/jpa-part1, not main.
- At least one peer review; CI passes.
- Tick the relevant checklist items with the contribution or a coordinated follow-up.
- No credentials or generated build output committed.
