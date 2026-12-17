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
- [x] Generate the Maven project with Spring Initializr and the workshop dependencies.
- [x] Configure Java 25, the default H2 database, the MySQL profile and GitHub Actions CI.
- [x] Verify the initial application startup, database connection and collaborator access.
- [x] Map Customer.address as mandatory unidirectional One-to-One using address_id.
- [x] Map Customer.profile as optional owning-side One-to-One using profile_id; coordinate the inverse mapping with Tuku.
- [x] Test persistence, foreign keys, optionality and uniqueness.
- [x] Coordinate integration, final verification and workshop report.

Optional:
- [x] Implement and test cascading and orphan removal for both associations.

Implementation notes: Customer owns both unique join columns. The address is mandatory and the profile is optional. Cascade and orphan-removal tests cover persistence, deletion, replacement of associated records and removal of the optional profile.

## Jay — Customer

Required:
- [x] Map customers table, IDENTITY primary key, firstName and lastName mandatory (100), email mandatory and unique (150), and Instant createdAt. Carl owns timestamp callback; Anas owns relationship fields.
- [x] Implement CustomerRepository extending JpaRepository<Customer, Long>.
- [x] Query by unique email and case-insensitive last name.
- [x] Query by address city after Customer.address is mapped.
- [x] Write automated customer persistence and repository tests.
- [x] Extend tests to cover remaining queries. The relationship contribution supplies a mandatory address in the existing customer test fixture.

Optional:
- [x] Query by email keyword, creation date after/between, count by address city, exists by email.
- [x] Test all implemented optional queries.

Implementation notes: Derived queries use the address relationship and the creation timestamp. Tests cover matching and non-matching results, counts, email existence and date ranges. Customer fixtures include a valid address.

## Tuku — UserProfile

Required:
- [x] Map user_profiles table, IDENTITY primary key, mandatory nickname and phoneNumber (100), optional bio (500).
- [x] Implement UserProfileRepository extending JpaRepository<UserProfile, Long>.
- [x] Query by nickname and partial phone number; nickname is not specified as unique, so allow multiple results.
- [x] Write automated profile persistence and query tests.

Optional:
- [x] Add inverse One-to-One using mappedBy = "profile" after Anas adds Customer.profile; test navigation.
- [x] Query non-null bio, nickname prefix, count by phone prefix; test these queries.
- Profile creation-date query is not applicable to the specified model (no createdAt field).

Implementation notes: The profile is the inverse side; set the relationship through Customer.profile. Tests cover navigation in both directions after reloading entities, standalone profiles, duplicate nicknames, required fields and column length boundaries. The existing `feature/part1-user-profile` branch was retained as a legacy naming exception.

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

Implementation notes: Address has no Customer back-reference. The customer count by zip code is implemented in CustomerRepository. Tests cover address queries, the customer count and mandatory address fields.

## Carl — Persistence lifecycle and validation

Required:
- [x] Populate Customer.createdAt on initial persistence (e.g. @PrePersist); preserve creation time on updates.
- [x] Test timestamp creation and preservation.
- [x] Verify mandatory fields, lengths and unique email against the database schema with automated tests.

Team enhancement:
- [x] Add appropriate Jakarta Bean Validation annotations to the three entities, aligned with the workshop constraints; test invalid values. Coordinate changes with entity owners. Do not duplicate their column mappings.

Implementation notes: The creation timestamp uses `@PrePersist` and is mapped as non-null and non-updatable. The preservation test reloads the customer and allows for database timestamp precision. Bean Validation rejects invalid values before persistence; database uniqueness constraints remain enforced.

## Implementation dependencies

1. Establish the shared project and integrate the base entities and repositories.
2. Add the Customer owning-side relationships before implementing inverse navigation and address-dependent queries.
3. Add the creation timestamp before testing date-dependent queries.
4. Coordinate validation changes and shared test fixtures, including the mandatory address.
5. Review and verify the combined implementation before merging the final integration PR.

## Final integration

- [x] Integrate the entity mappings, repositories, relationships and validation.
- [x] Verify the Maven build and MySQL schema.
- [x] Merge [PR #3](https://github.com/jackaldzn-blip/ecommerce-platform-jpa/pull/3) into main.
- [x] Submit the workshop report to the instructor (Jay).

See [WORKSHOP_REPORT.md](WORKSHOP_REPORT.md) for the results and decisions.

## Definition of done

- Implementation and own automated tests complete; Maven verify passes on Java 25.
- Descriptive commits; pull request targets feature/jpa-part1, not main.
- At least one peer review; CI passes.
- Tick the relevant checklist items with the contribution or a coordinated follow-up.
- No credentials or generated build output committed.
