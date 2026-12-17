package se.lexicon.ecommerce.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import se.lexicon.ecommerce.entity.Customer;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;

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
}