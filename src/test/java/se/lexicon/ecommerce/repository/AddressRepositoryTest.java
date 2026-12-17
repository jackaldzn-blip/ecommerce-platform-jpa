package se.lexicon.ecommerce.repository;

import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import se.lexicon.ecommerce.entity.Address;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

	@ParameterizedTest
	@ValueSource(strings = {"street", "city", "zipCode"})
	void rejectsNullRequiredFields(String fieldName) {
		Address address = addressWithFieldValue(fieldName, null);

		assertThatThrownBy(() -> addressRepository.saveAndFlush(address))
				.isInstanceOf(ConstraintViolationException.class);
	}

	@ParameterizedTest
	@ValueSource(strings = {"street", "city", "zipCode"})
	void rejectsBlankRequiredFields(String fieldName) {
		Address address = addressWithFieldValue(fieldName, "   ");

		assertThatThrownBy(() -> addressRepository.saveAndFlush(address))
				.isInstanceOf(ConstraintViolationException.class);
	}

	private Address addressWithFieldValue(String fieldName, String value) {
		Address address = new Address("Main Street 1", "Stockholm", "111 22");
		switch (fieldName) {
			case "street" -> address.setStreet(value);
			case "city" -> address.setCity(value);
			case "zipCode" -> address.setZipCode(value);
			default -> throw new IllegalArgumentException(fieldName);
		}
		return address;
	}
}
