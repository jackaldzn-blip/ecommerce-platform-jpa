package se.lexicon.ecommerce.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import se.lexicon.ecommerce.entity.Customer;
import se.lexicon.ecommerce.entity.Address;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import org.springframework.dao.DataIntegrityViolationException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class CustomerRepositoryTest {
    @Autowired
    private CustomerRepository customerRepository;
    private Customer createCustomer(String firstName,
                                    String lastName,
                                    String email) {
        Customer customer = new Customer();
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setEmail(email);
        customer.setAddress(new Address("Main Street 1", "Stockholm", "111 22"));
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
        createCustomer(
                "Anna", "Rose", "anna@example.com");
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
        createCustomer(
                "Anna", "Rose", "anna@example.com");
        createCustomer(
                "Emma", "Rose", "emma@example.com");
        List<Customer> result =
                customerRepository.findByLastNameIgnoreCase("rOsE");
        assertEquals(2, result.size());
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
        // Arrange
        Customer customer = createCustomer(
                "Anna", "Rose", "anna@example.com"
        );

        Instant originalCreatedAt = customer.getCreatedAt();

        // Act
        customer.setFirstName("Emma");

        customerRepository.saveAndFlush(customer);

        // Fetch updated customer from database
        Customer updatedCustomer = customerRepository
                .findById(customer.getId())
                .orElseThrow();

        // Assert
        assertEquals(originalCreatedAt, updatedCustomer.getCreatedAt());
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
        ).isInstanceOf(DataIntegrityViolationException.class);
    }
    @Test
    void shouldAcceptMaximumFieldLengths() {
        Customer customer = new Customer();

        customer.setFirstName("A".repeat(100));
        customer.setLastName("B".repeat(100));
        customer.setEmail("a".repeat(138) + "@example.com");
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
            case "email" ->
                    customer.setEmail("a".repeat(139) + "@example.com");
        }

        assertThatThrownBy(() ->
                customerRepository.saveAndFlush(customer)
        ).isInstanceOf(DataIntegrityViolationException.class);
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
}
