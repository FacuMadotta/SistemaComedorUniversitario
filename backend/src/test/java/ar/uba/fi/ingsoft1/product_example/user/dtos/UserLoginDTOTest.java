package ar.uba.fi.ingsoft1.product_example.user.dtos;

import ar.uba.fi.ingsoft1.product_example.user.UserCredentials;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserLoginDTOTest {

    @Test
    void implementsUserCredentials_andReturnsUsernameAndPassword() {
        UserLoginDTO dto = new UserLoginDTO("user@example.com", "secret123");

        UserCredentials creds = dto;

        assertThat(creds.username()).isEqualTo("user@example.com");
        assertThat(creds.password()).isEqualTo("secret123");
    }
}
