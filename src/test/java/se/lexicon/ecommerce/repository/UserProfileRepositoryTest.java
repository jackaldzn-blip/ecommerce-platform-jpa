package se.lexicon.ecommerce.repository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import se.lexicon.ecommerce.entity.UserProfile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class UserProfileRepositoryTest {

    @Autowired
    private UserProfileRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistsAndReloadsProfileWithGeneratedIdAndOptionalBio() {
        UserProfile profile = repository.saveAndFlush(new UserProfile("testuser1", "+46701234567", null));
        Long id = profile.getId();
        assertThat(id).isNotNull().isPositive();
        entityManager.clear();

        UserProfile reloadedProfile = repository.findById(id).orElseThrow();
        assertThat(reloadedProfile.getNickname()).isEqualTo("testuser1");
        assertThat(reloadedProfile.getPhoneNumber()).isEqualTo("+46701234567");
        assertThat(reloadedProfile.getBio()).isNull();

        reloadedProfile.setNickname("testuser1updated");
        reloadedProfile.setPhoneNumber("+46707654321");
        reloadedProfile.setBio("Backend engineer who enjoys hiking and photography.");
        repository.flush();
        entityManager.clear();

        UserProfile updatedProfile = repository.findById(id).orElseThrow();
        assertThat(updatedProfile.getNickname()).isEqualTo("testuser1updated");
        assertThat(updatedProfile.getPhoneNumber()).isEqualTo("+46707654321");
        assertThat(updatedProfile.getBio()).isEqualTo("Backend engineer who enjoys hiking and photography.");
    }

    @Test
    void acceptsMaximumFieldLengths() {
        UserProfile savedProfile = repository.saveAndFlush(
                new UserProfile("n".repeat(100), "1".repeat(100), "b".repeat(500)));
        entityManager.clear();

        UserProfile reloadedProfile = repository.findById(savedProfile.getId()).orElseThrow();
        assertThat(reloadedProfile.getNickname()).hasSize(100);
        assertThat(reloadedProfile.getPhoneNumber()).hasSize(100);
        assertThat(reloadedProfile.getBio()).hasSize(500);
    }

    @ParameterizedTest
    @CsvSource({"nickname", "phoneNumber"})
    void rejectsNullMandatoryFields(String fieldName) {
        UserProfile profile = new UserProfile("testuser1", "+46701234567", null);
        if (fieldName.equals("nickname")) {
            profile.setNickname(null);
        } else {
            profile.setPhoneNumber(null);
        }

        assertThatThrownBy(() -> repository.saveAndFlush(profile))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @ParameterizedTest
    @CsvSource({"nickname,101", "phoneNumber,101", "bio,501"})
    void rejectsValuesExceedingColumnLengths(String fieldName, int invalidLength) {
        UserProfile profile = new UserProfile("testuser1", "+46701234567", null);
        switch (fieldName) {
            case "nickname" -> profile.setNickname("n".repeat(invalidLength));
            case "phoneNumber" -> profile.setPhoneNumber("1".repeat(invalidLength));
            case "bio" -> profile.setBio("b".repeat(invalidLength));
            default -> throw new IllegalArgumentException(fieldName);
        }

        assertThatThrownBy(() -> repository.saveAndFlush(profile))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void findsAllProfilesWithExactNicknameIncludingDuplicates() {
        UserProfile profileWithSharedNickname = repository.save(new UserProfile("testuser1", "+46701234567", null));
        UserProfile anotherProfileWithSharedNickname = repository.save(new UserProfile("testuser1", "+46731239999", null));
        repository.save(new UserProfile("testuser1other", "+46769999999", null));
        flushAndClear();

        assertThat(repository.findByNickname("testuser1")).extracting(UserProfile::getId)
                .containsExactlyInAnyOrder(profileWithSharedNickname.getId(), anotherProfileWithSharedNickname.getId());
        assertThat(repository.findByNickname("Missing")).isEmpty();
    }

    @Test
    void findsProfilesContainingPhoneNumberFragment() {
        UserProfile profileWithMatchingPhoneFragment = repository.save(new UserProfile("testuser1", "+46701234567", null));
        UserProfile anotherProfileWithMatchingPhoneFragment = repository.save(new UserProfile("testuser2", "+46731239999", null));
        repository.save(new UserProfile("testuser3", "+46769999999", null));
        flushAndClear();

        assertThat(repository.findByPhoneNumberContaining("123")).extracting(UserProfile::getId)
                .containsExactlyInAnyOrder(profileWithMatchingPhoneFragment.getId(), anotherProfileWithMatchingPhoneFragment.getId());
        assertThat(repository.findByPhoneNumberContaining("555")).isEmpty();
    }

    @Test
    void findsProfilesWithNonNullBio() {
        UserProfile profileWithBio = repository.save(new UserProfile("testuser1", "+46701234567", "Enjoys hiking and photography."));
        UserProfile profileWithEmptyBio = repository.save(new UserProfile("testuser2", "+46731239999", ""));
        repository.save(new UserProfile("testuser3", "+46769999999", null));
        flushAndClear();

        assertThat(repository.findByBioIsNotNull()).extracting(UserProfile::getId)
                .containsExactlyInAnyOrder(profileWithBio.getId(), profileWithEmptyBio.getId());
    }

    @Test
    void findsProfilesByNicknamePrefix() {
        UserProfile profileWithMatchingPrefix = repository.save(new UserProfile("testuser1", "+46701234567", null));
        UserProfile anotherProfileWithMatchingPrefix = repository.save(new UserProfile("testuser2", "+46731239999", null));
        repository.save(new UserProfile("othertestuser", "+46769999999", null));
        flushAndClear();

        assertThat(repository.findByNicknameStartingWith("testuser")).extracting(UserProfile::getId)
                .containsExactlyInAnyOrder(profileWithMatchingPrefix.getId(), anotherProfileWithMatchingPrefix.getId());
        assertThat(repository.findByNicknameStartingWith("Missing")).isEmpty();
    }

    @Test
    void countsProfilesByPhoneNumberPrefix() {
        repository.save(new UserProfile("testuser1", "+46701234567", null));
        repository.save(new UserProfile("testuser2", "+46707654321", null));
        repository.save(new UserProfile("testuser3", "+46737033333", null));
        flushAndClear();

        assertThat(repository.countByPhoneNumberStartingWith("+4670")).isEqualTo(2);
        assertThat(repository.countByPhoneNumberStartingWith("+99")).isZero();
    }

    private void flushAndClear() {
        repository.flush();
        entityManager.clear();
    }
}
