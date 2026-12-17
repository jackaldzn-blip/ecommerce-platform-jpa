package se.lexicon.ecommerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.lexicon.ecommerce.entity.Customer;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmail(String email);
    List<Customer> findByLastNameIgnoreCase(String lastName);
    List<Customer> findByAddressCity(String city);
    List<Customer> findByEmailContaining(String keyword);
    long countByAddressCity(String city);
    boolean existsByEmail(String email);
    List<Customer> findByCreatedAtAfter(Instant date);
    List<Customer> findByCreatedAtBetween(Instant start, Instant end);
    long countByAddress_ZipCode(String zipCode);
}