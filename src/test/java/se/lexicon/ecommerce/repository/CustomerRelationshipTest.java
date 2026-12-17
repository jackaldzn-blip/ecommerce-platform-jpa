package se.lexicon.ecommerce.repository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import se.lexicon.ecommerce.entity.Address;
import se.lexicon.ecommerce.entity.Customer;
import se.lexicon.ecommerce.entity.UserProfile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class CustomerRelationshipTest {

    @Autowired
    private CustomerRepository customers;

    @Autowired
    private AddressRepository addresses;

    @Autowired
    private UserProfileRepository profiles;

    @Autowired
    private EntityManager entityManager;

    @Test
    void cascadesPersistenceAndStoresBothForeignKeys() {
        Customer customer = customer("owner@example.com");
        customer.setProfile(profile());

        customers.saveAndFlush(customer);
        Long customerId = customer.getId();
        Long addressId = customer.getAddress().getId();
        Long profileId = customer.getProfile().getId();
        assertThat(addressId).isNotNull();
        assertThat(profileId).isNotNull();
        entityManager.clear();

        Customer reloaded = customers.findById(customerId).orElseThrow();
        assertThat(reloaded.getAddress().getId()).isEqualTo(addressId);
        assertThat(reloaded.getProfile().getId()).isEqualTo(profileId);

        Object[] foreignKeys = (Object[]) entityManager.createNativeQuery(
                "select address_id, profile_id from customers where id = :id")
                .setParameter("id", customerId)
                .getSingleResult();
        assertThat(((Number) foreignKeys[0]).longValue()).isEqualTo(addressId);
        assertThat(((Number) foreignKeys[1]).longValue()).isEqualTo(profileId);
    }

    @Test
    void allowsCustomerWithoutProfile() {
        Customer saved = customers.saveAndFlush(customer("no-profile@example.com"));
        Long id = saved.getId();
        entityManager.clear();

        Customer reloaded = customers.findById(id).orElseThrow();
        assertThat(reloaded.getAddress()).isNotNull();
        assertThat(reloaded.getProfile()).isNull();
    }

    @Test
    void rejectsCustomerWithoutAddress() {
        Customer customer = customer("no-address@example.com");
        customer.setAddress(null);

        assertThatThrownBy(() -> customers.saveAndFlush(customer))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsSharingAnAddressBetweenCustomers() {
        Customer first = customers.saveAndFlush(customer("first@example.com"));
        Customer second = customer("second@example.com");
        second.setAddress(first.getAddress());

        assertThatThrownBy(() -> customers.saveAndFlush(second))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsSharingAProfileBetweenCustomers() {
        Customer first = customer("first@example.com");
        first.setProfile(profile());
        customers.saveAndFlush(first);

        Customer second = customer("second@example.com");
        second.setProfile(first.getProfile());

        assertThatThrownBy(() -> customers.saveAndFlush(second))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deletingCustomerCascadesToAddressAndProfile() {
        Customer customer = customer("delete@example.com");
        customer.setProfile(profile());
        customers.saveAndFlush(customer);
        Long customerId = customer.getId();
        Long addressId = customer.getAddress().getId();
        Long profileId = customer.getProfile().getId();
        entityManager.clear();

        customers.deleteById(customerId);
        flushAndClear();

        assertThat(customers.findById(customerId)).isEmpty();
        assertThat(addresses.findById(addressId)).isEmpty();
        assertThat(profiles.findById(profileId)).isEmpty();
    }

    @Test
    void replacingAddressRemovesOldAddress() {
        Customer saved = customers.saveAndFlush(customer("move@example.com"));
        Long customerId = saved.getId();
        Long oldAddressId = saved.getAddress().getId();
        entityManager.clear();

        Customer managed = customers.findById(customerId).orElseThrow();
        managed.setAddress(new Address("New Street 2", "Kalmar", "392 31"));
        customers.flush();
        Long newAddressId = managed.getAddress().getId();
        entityManager.clear();

        assertThat(newAddressId).isNotEqualTo(oldAddressId);
        assertThat(addresses.findById(oldAddressId)).isEmpty();
        assertThat(customers.findById(customerId).orElseThrow().getAddress().getId())
                .isEqualTo(newAddressId);
    }

    @Test
    void removingProfileDeletesOrphanButKeepsCustomerAndAddress() {
        Customer customer = customer("remove-profile@example.com");
        customer.setProfile(profile());
        customers.saveAndFlush(customer);
        Long customerId = customer.getId();
        Long profileId = customer.getProfile().getId();
        Long addressId = customer.getAddress().getId();
        entityManager.clear();

        Customer managed = customers.findById(customerId).orElseThrow();
        managed.setProfile(null);
        flushAndClear();

        assertThat(profiles.findById(profileId)).isEmpty();
        assertThat(addresses.findById(addressId)).isPresent();
        assertThat(customers.findById(customerId).orElseThrow().getProfile()).isNull();
    }

    @Test
    void replacingProfileRemovesOldProfile() {
        Customer customer = customer("replace-profile@example.com");
        customer.setProfile(profile());
        customers.saveAndFlush(customer);
        Long customerId = customer.getId();
        Long oldProfileId = customer.getProfile().getId();
        entityManager.clear();

        Customer managed = customers.findById(customerId).orElseThrow();
        managed.setProfile(new UserProfile("replacement", "0709876543", null));
        customers.flush();
        Long newProfileId = managed.getProfile().getId();
        entityManager.clear();

        assertThat(newProfileId).isNotEqualTo(oldProfileId);
        assertThat(profiles.findById(oldProfileId)).isEmpty();
        assertThat(customers.findById(customerId).orElseThrow().getProfile().getId())
                .isEqualTo(newProfileId);
    }

    private Customer customer(String email) {
        Customer customer = new Customer();
        customer.setFirstName("Test");
        customer.setLastName("Customer");
        customer.setEmail(email);
        customer.setAddress(new Address("Main Street 1", "Stockholm", "111 22"));
        return customer;
    }

    private UserProfile profile() {
        return new UserProfile("testprofile", "0701234567", null);
    }

    private void flushAndClear() {
        customers.flush();
        entityManager.clear();
    }
}
