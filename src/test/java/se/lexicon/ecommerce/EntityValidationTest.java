package se.lexicon.ecommerce;

import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import se.lexicon.ecommerce.entity.Customer;
import se.lexicon.ecommerce.entity.Address;
import se.lexicon.ecommerce.entity.UserProfile;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class EntityValidationTest {

    @Autowired
    private Validator validator;

    @Test
    void shouldRejectBlankCustomerFirstName() {
        Customer customer = new Customer();
        customer.setFirstName("");
        customer.setLastName("Rose");
        customer.setEmail("anna@example.com");

        var violations = validator.validate(customer);

        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString()
                        .equals("firstName")));
    }

    @Test
    void shouldRejectInvalidCustomerEmail() {
        Customer customer = new Customer();
        customer.setFirstName("Anna");
        customer.setLastName("Rose");
        customer.setEmail("not-an-email");

        var violations = validator.validate(customer);

        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString()
                        .equals("email")));
    }

    @Test
    void shouldRejectAddressWithBlankCity() {
        Address address = new Address(
                "Main Street 1", "", "111 22"
        );

        var violations = validator.validate(address);

        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString()
                        .equals("city")));
    }

    @Test
    void shouldRejectBlankUserProfileNickname() {
        UserProfile profile = new UserProfile(
                "", "0701234567", "My bio"
        );

        var violations = validator.validate(profile);

        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString()
                        .equals("nickname")));
    }
}