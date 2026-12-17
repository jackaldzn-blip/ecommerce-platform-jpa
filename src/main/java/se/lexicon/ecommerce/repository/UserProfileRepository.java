package se.lexicon.ecommerce.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import se.lexicon.ecommerce.entity.UserProfile;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    List<UserProfile> findByNickname(String nickname);

    List<UserProfile> findByPhoneNumberContaining(String partialPhoneNumber);

    List<UserProfile> findByBioIsNotNull();

    List<UserProfile> findByNicknameStartingWith(String prefix);

    long countByPhoneNumberStartingWith(String prefix);
}
