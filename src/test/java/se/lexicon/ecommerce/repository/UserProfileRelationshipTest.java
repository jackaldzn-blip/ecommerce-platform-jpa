package se.lexicon.ecommerce.repository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import se.lexicon.ecommerce.entity.Address;
import se.lexicon.ecommerce.entity.Customer;
import se.lexicon.ecommerce.entity.UserProfile;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserProfileRelationshipTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private UserProfileRepository profileRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void navigatesFromProfileToCustomerAndBackAfterReload() {
        UserProfile profile = new UserProfile("testuser1", "+46701234567", "developer");
        Customer customer = new Customer();
        customer.setFirstName("Test");
        customer.setLastName("Customer");
        customer.setEmail("testuser1@example.com");
        customer.setAddress(new Address("Storgatan 12", "Stockholm", "111 22"));
        customer.setProfile(profile);
        customerRepository.saveAndFlush(customer);
        Long customerId = customer.getId();
        Long profileId = profile.getId();
        entityManager.clear();

        UserProfile reloadedProfile = profileRepository.findById(profileId).orElseThrow();
        assertThat(reloadedProfile.getCustomer()).isNotNull();
        assertThat(reloadedProfile.getCustomer().getId()).isEqualTo(customerId);
        assertThat(reloadedProfile.getCustomer().getProfile()).isSameAs(reloadedProfile);
        entityManager.clear();

        Customer reloadedCustomer = customerRepository.findById(customerId).orElseThrow();
        assertThat(reloadedCustomer.getProfile().getId()).isEqualTo(profileId);
        assertThat(reloadedCustomer.getProfile().getCustomer()).isSameAs(reloadedCustomer);
    }

    @Test
    void allowsStandaloneProfileWithoutCustomer() {
        UserProfile profile = profileRepository.saveAndFlush(
                new UserProfile("testuser2", "+46707654321", null));
        entityManager.clear();

        UserProfile reloadedProfile = profileRepository.findById(profile.getId()).orElseThrow();
        assertThat(reloadedProfile.getCustomer()).isNull();
    }
}
