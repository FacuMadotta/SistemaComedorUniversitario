package ar.uba.fi.ingsoft1.product_example.user;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class UserTest {

    @Test
    void getAuthorities_returnsRoleAsSimpleGrantedAuthority() {
        User user = User.builder()
                .username("user@example.com")
                .password("secret")
                .role("ROLE_ADMIN")
                .build();

        assertThat(user.getAuthorities())
                .hasSize(1)
                .first()
                .extracting("authority")
                .isEqualTo("ROLE_ADMIN");
    }

    @Test
    void isEnabled_dependsOnEmailVerifiedFlag() {
        User user = User.builder()
                .username("user@example.com")
                .password("secret")
                .build();

        assertThat(user.isEnabled()).isFalse();

        user.setEmail_verified(true);
        assertThat(user.isEnabled()).isTrue();
    }

    @Test
    void passwordResetTokenExpired_trueWhenNowIsAfterExpiration() {
        User user = new User();

        user.setPassword_reset_token_expiration(LocalDateTime.now().minusMinutes(5));
        assertThat(user.isPasswordResetTokenExpired()).isTrue();

        user.setPassword_reset_token_expiration(LocalDateTime.now().plusMinutes(5));
        assertThat(user.isPasswordResetTokenExpired()).isFalse();
    }

    @Test
    void verificationTokenExpired_trueWhenNowIsAfterTokenExpiration() {
        User user = new User();

        user.setToken_expiration(LocalDateTime.now().minusHours(1));
        assertThat(user.isVerificationTokenExpired()).isTrue();

        user.setToken_expiration(LocalDateTime.now().plusHours(1));
        assertThat(user.isVerificationTokenExpired()).isFalse();
    }
}
