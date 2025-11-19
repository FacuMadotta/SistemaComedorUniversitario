package ar.uba.fi.ingsoft1.product_example.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private User buildBasicUser(String username) {
        User u = new User();
        u.setUsername(username);
        u.setPassword("secret");
        u.setRole("ROLE_USER");
        u.setName("Nombre");
        u.setSurname("Apellido");
        u.setAge(23);
        u.setDirection("CABA");
        u.setProfile_image("img");
        u.setEmail_verified(true);
        return u;
    }

    @Test
    void findByUsername_returnsUserWhenExists() {
        User u = buildBasicUser("user@example.com");
        userRepository.save(u);

        Optional<User> result = userRepository.findByUsername("user@example.com");

        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("user@example.com");
    }

    @Test
    void findByPendingUsername_returnsUserWhenExists() {
        User u = buildBasicUser("user@example.com");
        u.setPending_username("pending@example.com");
        userRepository.save(u);

        Optional<User> result = userRepository.findByPendingUsername("pending@example.com");

        assertThat(result).isPresent();
        assertThat(result.get().getPending_username()).isEqualTo("pending@example.com");
    }

    @Test
    void findByVerificationToken_returnsUserWhenExists() {
        User u = buildBasicUser("user@example.com");
        u.setVerification_token("token-123");
        userRepository.save(u);

        Optional<User> result = userRepository.findByVerificationToken("token-123");

        assertThat(result).isPresent();
        assertThat(result.get().getVerification_token()).isEqualTo("token-123");
    }

    @Test
    void findByPasswordResetToken_returnsUserWhenExists() {
        User u = buildBasicUser("user@example.com");
        u.setPassword_reset_token("reset-123");
        userRepository.save(u);

        Optional<User> result = userRepository.findByPasswordResetToken("reset-123");

        assertThat(result).isPresent();
        assertThat(result.get().getPassword_reset_token()).isEqualTo("reset-123");
    }
}
