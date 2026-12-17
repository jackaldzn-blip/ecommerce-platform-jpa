package se.lexicon.ecommerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.lexicon.ecommerce.entity.Address;

import java.util.List;

public interface AddressRepository extends JpaRepository<Address, Long> {

	List<Address> findByZipCode(String zipCode);

	List<Address> findByCity(String city);

	List<Address> findByStreetContainingIgnoreCase(String street);

	List<Address> findByZipCodeStartingWith(String prefix);
}
