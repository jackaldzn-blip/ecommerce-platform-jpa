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
        UserProfile profile = repository.saveAndFlush(new UserProfile("Tuku", "+46701234567", null));
        Long id = profile.getId();
        assertThat(id).isNotNull().isPositive();
        entityManager.clear();

        UserProfile reloaded = repository.findById(id).orElseThrow();
        assertThat(reloaded.getNickname()).isEqualTo("Tuku");
        assertThat(reloaded.getPhoneNumber()).isEqualTo("+46701234567");
        assertThat(reloaded.getBio()).isNull();

        reloaded.setNickname("Tuku Updated");
        reloaded.setPhoneNumber("+46707654321");
        reloaded.setBio("Backend engineer");
        repository.flush();
        entityManager.clear();

        UserProfile updated = repository.findById(id).orElseThrow();
        assertThat(updated.getNickname()).isEqualTo("Tuku Updated");
        assertThat(updated.getPhoneNumber()).isEqualTo("+46707654321");
        assertThat(updated.getBio()).isEqualTo("Backend engineer");
    }

    @Test
    void acceptsMaximumFieldLengths() {
        UserProfile saved = repository.saveAndFlush(
                new UserProfile("n".repeat(100), "1".repeat(100), "b".repeat(500)));
        entityManager.clear();

        UserProfile reloaded = repository.findById(saved.getId()).orElseThrow();
        assertThat(reloaded.getNickname()).hasSize(100);
        assertThat(reloaded.getPhoneNumber()).hasSize(100);
        assertThat(reloaded.getBio()).hasSize(500);
    }

    @ParameterizedTest
    @CsvSource({"nickname", "phoneNumber"})
    void rejectsNullMandatoryFields(String field) {
        UserProfile profile = new UserProfile("Tuku", "0701234567", null);
        if (field.equals("nickname")) {
            profile.setNickname(null);
        } else {
            profile.setPhoneNumber(null);
        }

        assertThatThrownBy(() -> repository.saveAndFlush(profile))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @ParameterizedTest
    @CsvSource({"nickname,101", "phoneNumber,101", "bio,501"})
    void rejectsValuesExceedingColumnLengths(String field, int length) {
        UserProfile profile = new UserProfile("Tuku", "0701234567", null);
        switch (field) {
            case "nickname" -> profile.setNickname("n".repeat(length));
            case "phoneNumber" -> profile.setPhoneNumber("1".repeat(length));
            case "bio" -> profile.setBio("b".repeat(length));
            default -> throw new IllegalArgumentException(field);
        }

        assertThatThrownBy(() -> repository.saveAndFlush(profile))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void findsAllProfilesWithExactNicknameIncludingDuplicates() {
        UserProfile first = repository.save(new UserProfile("Tuku", "111", null));
        UserProfile second = repository.save(new UserProfile("Tuku", "222", null));
        repository.save(new UserProfile("TukuOther", "333", null));
        flushAndClear();

        assertThat(repository.findByNickname("Tuku")).extracting(UserProfile::getId)
                .containsExactlyInAnyOrder(first.getId(), second.getId());
        assertThat(repository.findByNickname("Missing")).isEmpty();
    }

    @Test
    void findsProfilesContainingPhoneNumberFragment() {
        UserProfile first = repository.save(new UserProfile("First", "0701234567", null));
        UserProfile second = repository.save(new UserProfile("Second", "0801239999", null));
        repository.save(new UserProfile("Other", "0709999999", null));
        flushAndClear();

        assertThat(repository.findByPhoneNumberContaining("123")).extracting(UserProfile::getId)
                .containsExactlyInAnyOrder(first.getId(), second.getId());
        assertThat(repository.findByPhoneNumberContaining("555")).isEmpty();
    }

    @Test
    void findsProfilesWithNonNullBio() {
        UserProfile withBio = repository.save(new UserProfile("First", "111", "Hello"));
        UserProfile emptyBio = repository.save(new UserProfile("Second", "222", ""));
        repository.save(new UserProfile("Other", "333", null));
        flushAndClear();

        assertThat(repository.findByBioIsNotNull()).extracting(UserProfile::getId)
                .containsExactlyInAnyOrder(withBio.getId(), emptyBio.getId());
    }

    @Test
    void findsProfilesByNicknamePrefix() {
        UserProfile first = repository.save(new UserProfile("Tuku", "111", null));
        UserProfile second = repository.save(new UserProfile("Turtle", "222", null));
        repository.save(new UserProfile("OtherTu", "333", null));
        flushAndClear();

        assertThat(repository.findByNicknameStartingWith("Tu")).extracting(UserProfile::getId)
                .containsExactlyInAnyOrder(first.getId(), second.getId());
        assertThat(repository.findByNicknameStartingWith("Missing")).isEmpty();
    }

    @Test
    void countsProfilesByPhoneNumberPrefix() {
        repository.save(new UserProfile("First", "+4670111", null));
        repository.save(new UserProfile("Second", "+4670222", null));
        repository.save(new UserProfile("Other", "00+4670333", null));
        flushAndClear();

        assertThat(repository.countByPhoneNumberStartingWith("+4670")).isEqualTo(2);
        assertThat(repository.countByPhoneNumberStartingWith("+99")).isZero();
    }

    private void flushAndClear() {
        repository.flush();
        entityManager.clear();
    }
}
