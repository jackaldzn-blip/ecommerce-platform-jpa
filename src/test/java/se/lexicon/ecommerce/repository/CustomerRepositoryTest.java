package se.lexicon.ecommerce.repository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import se.lexicon.ecommerce.entity.Customer;
import se.lexicon.ecommerce.entity.Address;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class CustomerRepositoryTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private EntityManager entityManager;

    private Customer createCustomer(String firstName,
                                    String lastName,
                                    String email) {
        Customer customer = new Customer();
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setEmail(email);
        customer.setAddress(
                new Address("Main Street 1", "Stockholm", "111 22"));

        return customerRepository.saveAndFlush(customer);
    }

    @Test
    void shouldSaveCustomerAndGenerateId() {
        Customer customer = createCustomer(
                "Anna", "Rose", "anna@example.com");

        assertNotNull(customer.getId());
    }

    @Test
    void shouldFindCustomerByEmail() {
        createCustomer("Anna", "Rose", "anna@example.com");

        Optional<Customer> result =
                customerRepository.findByEmail("anna@example.com");

        assertTrue(result.isPresent());
        assertEquals("Anna", result.get().getFirstName());
    }

    @Test
    void shouldReturnEmptyWhenEmailDoesNotExist() {
        Optional<Customer> result =
                customerRepository.findByEmail("missing@example.com");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindCustomersByLastNameIgnoringCase() {
        createCustomer("Anna", "Rose", "anna@example.com");
        createCustomer("Emma", "Rose", "emma@example.com");

        List<Customer> result =
                customerRepository.findByLastNameIgnoreCase("rOsE");

        assertEquals(2, result.size());
    }

    @Test
    void shouldFindCustomersByAddressCity() {
        createCustomer("Anna", "Rose", "anna@example.com");
        createCustomer("Emma", "Grace", "emma@example.com");

        Customer customer = new Customer();
        customer.setFirstName("Olivia");
        customer.setLastName("Bloom");
        customer.setEmail("olivia@example.com");
        customer.setAddress(
                new Address("Main Street 2", "Ljungby", "341 30"));

        customerRepository.saveAndFlush(customer);

        List<Customer> result =
                customerRepository.findByAddressCity("Stockholm");

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(
                c -> "Stockholm".equals(c.getAddress().getCity())));
    }

    @Test
    void shouldFindCustomersByEmailKeyword() {
        createCustomer("Anna", "Rose", "anna@example.com");
        createCustomer("Emma", "Grace", "emma@example.com");
        createCustomer("Olivia", "Bloom", "olivia@gmail.com");

        List<Customer> result =
                customerRepository.findByEmailContaining("example.com");

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(
                c -> c.getEmail().contains("example.com")));
    }

    @Test
    void shouldCountCustomersByAddressCity() {
        createCustomer("Anna", "Rose", "anna@example.com");
        createCustomer("Emma", "Grace", "emma@example.com");

        assertEquals(2L,
                customerRepository.countByAddressCity("Stockholm"));

        assertEquals(0L,
                customerRepository.countByAddressCity("Ljungby"));
    }

    @Test
    void shouldCheckIfEmailExists() {
        createCustomer("Anna", "Rose", "anna@example.com");

        assertTrue(customerRepository.existsByEmail("anna@example.com"));
        assertFalse(customerRepository.existsByEmail("missing@example.com"));
    }

    @Test
    void shouldCountCustomersByAddressZipCode() {
        createCustomer("Anna", "Rose", "anna@example.com");
        createCustomer("Emma", "Rose", "emma@example.com");
        Customer otherZipCustomer = new Customer();
        otherZipCustomer.setFirstName("Liam");
        otherZipCustomer.setLastName("Stone");
        otherZipCustomer.setEmail("liam@example.com");
        otherZipCustomer.setAddress(new Address("Other Street 2", "Gothenburg", "411 03"));
        customerRepository.saveAndFlush(otherZipCustomer);

        assertEquals(2, customerRepository.countByAddress_ZipCode("111 22"));
        assertEquals(0, customerRepository.countByAddress_ZipCode("999 99"));
    }

    @Test
    void shouldSetCreatedAtWhenCustomerIsPersisted() {
        // Arrange & Act
        Customer customer = createCustomer(
                "Anna", "Rose", "anna@example.com"
        );

        // Assert
        assertNotNull(customer.getCreatedAt());
    }

    @Test
    void shouldPreserveCreatedAtWhenCustomerIsUpdated() {

        Customer customer = createCustomer(
                "Anna", "Rose", "anna@example.com"
        );

        Instant originalCreatedAt = customer.getCreatedAt();
        Long customerId = customer.getId();

        customer.setFirstName("Emma");
        customerRepository.saveAndFlush(customer);

        // Clear the persistence context
        entityManager.clear();

        // Fetch customer again from database
        Customer updatedCustomer = customerRepository
                .findById(customerId)
                .orElseThrow();

        assertTrue(
                Math.abs(java.time.Duration.between(
                        originalCreatedAt,
                        updatedCustomer.getCreatedAt()
                ).toNanos()) <= 1_000,
                "createdAt should remain unchanged after updating the customer"
        );
    }

    @ParameterizedTest
    @CsvSource({"firstName", "lastName", "email"})
    void shouldRejectNullMandatoryFields(String fieldName) {
        Customer customer = new Customer();

        customer.setFirstName("Anna");
        customer.setLastName("Rose");
        customer.setEmail("anna@example.com");
        customer.setAddress(
                new Address("Main Street 1", "Stockholm", "111 22")
        );

        switch (fieldName) {
            case "firstName" -> customer.setFirstName(null);
            case "lastName" -> customer.setLastName(null);
            case "email" -> customer.setEmail(null);
        }

        assertThatThrownBy(() ->
                customerRepository.saveAndFlush(customer)
        ).isInstanceOf(jakarta.validation.ConstraintViolationException.class);
    }

    @Test
    void shouldAcceptMaximumFieldLengths() {
        Customer customer = new Customer();

        customer.setFirstName("A".repeat(100));
        customer.setLastName("B".repeat(100));
        String maxLengthEmail = "a".repeat(63) + "@"
                + "b".repeat(63) + "."
                + "c".repeat(18) + ".com";

        customer.setEmail(maxLengthEmail);
        customer.setAddress(
                new Address("Main Street 1", "Stockholm", "111 22")
        );

        Customer saved = customerRepository.saveAndFlush(customer);

        assertNotNull(saved.getId());
        assertEquals(100, saved.getFirstName().length());
        assertEquals(100, saved.getLastName().length());
        assertEquals(150, saved.getEmail().length());
    }

    @ParameterizedTest
    @CsvSource({
            "firstName,101",
            "lastName,101",
            "email,151"
    })
    void shouldRejectValuesExceedingColumnLengths(
            String fieldName, int invalidLength) {

        Customer customer = new Customer();

        customer.setFirstName("Anna");
        customer.setLastName("Rose");
        customer.setEmail("anna@example.com");
        customer.setAddress(
                new Address("Main Street 1", "Stockholm", "111 22")
        );

        switch (fieldName) {
            case "firstName" ->
                    customer.setFirstName("A".repeat(invalidLength));
            case "lastName" ->
                    customer.setLastName("B".repeat(invalidLength));
            case "email" -> {
                String tooLongEmail = "a".repeat(63) + "@"
                        + "b".repeat(63) + "."
                        + "c".repeat(19) + ".com";

                customer.setEmail(tooLongEmail);
            }
        }

        assertThatThrownBy(() ->
                customerRepository.saveAndFlush(customer)
        ).isInstanceOf(jakarta.validation.ConstraintViolationException.class);
    }

    @Test
    void shouldRejectDuplicateEmail() {
        createCustomer("Anna", "Rose", "anna@example.com");

        Customer duplicate = new Customer();
        duplicate.setFirstName("Emma");
        duplicate.setLastName("Smith");
        duplicate.setEmail("anna@example.com");
        duplicate.setAddress(
                new Address("Main Street 1", "Stockholm", "111 22")
        );

        assertThatThrownBy(() ->
                customerRepository.saveAndFlush(duplicate)
        ).isInstanceOf(DataIntegrityViolationException.class);
    }
    @Test
    void shouldFindCustomersCreatedAfterDate() {
        Customer customer =
                createCustomer("Anna", "Rose", "anna@example.com");

        Instant before = customer.getCreatedAt().minusSeconds(60);
        Instant after = customer.getCreatedAt().plusSeconds(60);

        assertEquals(1,
                customerRepository.findByCreatedAtAfter(before).size());

        assertTrue(
                customerRepository.findByCreatedAtAfter(after).isEmpty());
    }

    @Test
    void shouldFindCustomersCreatedBetweenDates() {
        Customer customer =
                createCustomer("Anna", "Rose", "anna@example.com");

        Instant start = customer.getCreatedAt().minusSeconds(60);
        Instant end = customer.getCreatedAt().plusSeconds(60);

        List<Customer> result =
                customerRepository.findByCreatedAtBetween(start, end);

        assertEquals(1, result.size());
        assertEquals(customer.getId(), result.getFirst().getId());

        assertTrue(customerRepository.findByCreatedAtBetween(
                end, end.plusSeconds(60)).isEmpty());
    }
}