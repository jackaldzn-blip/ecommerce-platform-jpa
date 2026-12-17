package se.lexicon.ecommerce.repository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import se.lexicon.ecommerce.entity.Address;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class AddressRepositoryTest {

	@Autowired
	private AddressRepository addressRepository;

	@Autowired
	private EntityManager entityManager;

	@Test
	void savesAddressWithGeneratedIdentityAndRequiredFields() {
		Address savedAddress = addressRepository.saveAndFlush(new Address("Main Street 1", "Stockholm", "111 22"));

		assertThat(savedAddress.getId()).isNotNull();
		entityManager.clear();
		Address persistedAddress = addressRepository.findById(savedAddress.getId()).orElseThrow();
		assertThat(persistedAddress.getStreet()).isEqualTo("Main Street 1");
		assertThat(persistedAddress.getCity()).isEqualTo("Stockholm");
		assertThat(persistedAddress.getZipCode()).isEqualTo("111 22");
	}

	@Test
	void findsAddressesByZipCode() {
		Address matchingAddress = addressRepository.save(new Address("Main Street 1", "Stockholm", "111 22"));
		addressRepository.save(new Address("Other Street 2", "Gothenburg", "411 03"));

		List<Address> foundAddresses = addressRepository.findByZipCode("111 22");

		assertThat(foundAddresses).containsExactly(matchingAddress);
	}

	@Test
	void findsAddressesByCity() {
		Address matchingAddress = addressRepository.save(new Address("Main Street 1", "Stockholm", "111 22"));
		addressRepository.save(new Address("Other Street 2", "Gothenburg", "411 03"));

		assertThat(addressRepository.findByCity("Stockholm")).containsExactly(matchingAddress);
		assertThat(addressRepository.findByCity("Missing")).isEmpty();
	}

	@Test
	void findsAddressesByStreetIgnoringCase() {
		Address firstMatchingAddress = addressRepository.save(new Address("Main Street 1", "Stockholm", "111 22"));
		Address secondMatchingAddress = addressRepository.save(new Address("main avenue 2", "Gothenburg", "411 03"));
		addressRepository.save(new Address("Park Road 3", "Uppsala", "753 10"));

		assertThat(addressRepository.findByStreetContainingIgnoreCase("MAIN"))
				.containsExactlyInAnyOrder(firstMatchingAddress, secondMatchingAddress);
		assertThat(addressRepository.findByStreetContainingIgnoreCase("missing")).isEmpty();
	}

	@Test
	void findsAddressesByZipCodePrefix() {
		Address firstMatchingAddress = addressRepository.save(new Address("Main Street 1", "Stockholm", "111 22"));
		Address secondMatchingAddress = addressRepository.save(new Address("Other Street 2", "Stockholm", "111 35"));
		addressRepository.save(new Address("Park Road 3", "Uppsala", "753 10"));

		assertThat(addressRepository.findByZipCodeStartingWith("111"))
				.containsExactlyInAnyOrder(firstMatchingAddress, secondMatchingAddress);
		assertThat(addressRepository.findByZipCodeStartingWith("999")).isEmpty();
	}
}
