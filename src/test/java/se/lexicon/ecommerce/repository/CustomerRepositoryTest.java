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
}
