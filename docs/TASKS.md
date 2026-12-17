# Group 4 — Part 1 task assignments

Team lead: Anas (@jackaldzn-blip). Original requirements: [WORKSHOP.md](WORKSHOP.md).

This is the single task checklist. Everyone implements and tests their own work, documents decisions in their pull requests and reviews another member's code. Optional workshop tasks and additional team enhancements are identified separately.

| Member | GitHub | Branch | Responsibility |
| --- | --- | --- | --- |
| Anas | @jackaldzn-blip | feature/jpa-part1-relationships | Setup, owning-side mappings, association lifecycle, integration |
| Jay | @JayB111 | feature/jpa-part1-customer | Customer entity and repository |
| Tuku | @tukue | feature/part1-user-profile | UserProfile entity and repository |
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
- [ ] Re-run the initial main CI build, which failed downloading Maven before compilation.
- [ ] Confirm collaborator write access and share repository with instructor.
- [ ] Map Customer.address as mandatory unidirectional One-to-One using address_id.
- [ ] Map Customer.profile as optional owning-side One-to-One using profile_id; coordinate inverse mapping with Tuku.
- [ ] Test persistence, foreign keys, mandatory address and optional profile; verify one-to-one uniqueness.
- [ ] Coordinate reviews and final schema verification and submission.

Optional:
- [ ] Implement cascade persistence/deletion and orphan removal for both associations, with automated tests.

## Jay — Customer

Required:
- [ ] Map customers table, IDENTITY primary key, firstName and lastName mandatory (100), email mandatory and unique (150), and Instant createdAt. Carl owns timestamp callback; Anas owns relationship fields.
- [ ] Implement CustomerRepository extending JpaRepository<Customer, Long>.
- [ ] Query by unique email, case-insensitive last name and address city.
- [ ] Write automated customer persistence and repository tests.

Optional:
- [ ] Query by email keyword, creation date after/between, count by address city, exists by email.
- [ ] Test all implemented optional queries.

## Tuku — UserProfile

Required:
- [x] Map user_profiles table, IDENTITY primary key, mandatory nickname and phoneNumber (100), optional bio (500).
- [x] Implement UserProfileRepository extending JpaRepository<UserProfile, Long>.
- [x] Query by nickname and partial phone number; nickname is not specified as unique, so allow multiple results.
- [x] Write automated profile persistence and query tests.

Optional:
- [ ] Add inverse One-to-One using mappedBy = "profile" after Anas adds Customer.profile; test navigation.
- [x] Query non-null bio, nickname prefix, count by phone prefix; test these queries.
- Profile creation-date query is conditional and not applicable to the specified model (no createdAt field).

Verification: `bash ./mvnw clean verify` passed on Java 25 (13 tests total, including 12 profile tests; no failures/errors/skips). Profile tests cover persistence and updates, duplicate nicknames, required and optional queries, null constraints and column length boundaries. The inverse relationship awaits Jay's Customer entity and Anas's owning-side mapping.

## Padma — Address

Required:
- [ ] Map addresses table, IDENTITY primary key, mandatory street, city and zipCode; no Customer back-reference.
- [ ] Implement AddressRepository extending JpaRepository<Address, Long>.
- [ ] Query addresses by zip code.
- [ ] Write automated address persistence and query tests.

Optional:
- [ ] Query by city, street and zip code prefix.
- [ ] Implement count of customers by zip code in CustomerRepository in coordination with Jay after Customer.address exists.
- [ ] Test implemented optional queries.

## Carl — Persistence lifecycle and validation

Required:
- [ ] Populate Customer.createdAt on initial persistence (e.g. @PrePersist); preserve creation time on updates.
- [ ] Test timestamp creation and preservation.
- [ ] Verify mandatory fields, lengths and unique email against the database schema with automated tests.

Team enhancement:
- [ ] Add appropriate Jakarta Bean Validation annotations to the three entities, aligned with the workshop constraints; test invalid values. Coordinate changes with entity owners. Do not duplicate their column mappings.

## Implementation and merge order

1. Anas prepares the common baseline on main and creates feature/jpa-part1 (completed).
2. Jay, Tuku and Padma submit standalone entity/repository work first. Defer relationship-dependent queries and tests until their paths exist; do not merge a repository method whose property path is absent.
3. Carl adds the timestamp callback after the Customer fields exist, before timestamp-dependent persistence tests. Anas adds owning-side associations after base entities are present. Tuku then adds the inverse mapping. Coordinate Customer test fixtures so mandatory addresses are supplied once the relationship exists.
4. Jay and Padma finish relationship-dependent queries; Carl adds validation once entity mappings are stable. Everyone runs the complete test suite and reviews another member's code.
5. Anas verifies the final generated schema, application startup and tests, then opens the final PR from feature/jpa-part1 to main.

## Definition of done

- Implementation and own automated tests complete; Maven verify passes on Java 25.
- Descriptive commits; pull request targets feature/jpa-part1, not main.
- At least one peer review; CI passes.
- Tick the relevant checklist items with the contribution or a coordinated follow-up.
- No credentials or generated build output committed.
