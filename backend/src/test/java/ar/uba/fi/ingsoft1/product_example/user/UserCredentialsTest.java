package ar.uba.fi.ingsoft1.product_example.user;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserCredentialsTest {

    @Test
    void usernameAndPasswordMethods_areExposed() {
        UserCredentials creds = new UserCredentials() {
            @Override
            public String username() {
                return "user@example.com";
            }

            @Override
            public String password() {
                return "secret";
            }
        };

        assertThat(creds.username()).isEqualTo("user@example.com");
        assertThat(creds.password()).isEqualTo("secret");
    }
}
