package ar.uba.fi.ingsoft1.product_example.user.dtos;

import ar.uba.fi.ingsoft1.product_example.user.User;
import ar.uba.fi.ingsoft1.product_example.user.UserCredentials;
import org.junit.jupiter.api.Test;

import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

class UserCreateDTOTest {

    @Test
    void constructor_andAccessors_workCorrectly() {
        UserCreateDTO dto = new UserCreateDTO(
                "user@example.com",
                "secret123",
                "Facundo",
                "Madotta",
                23,
                "CABA",
                "ROLE_USER",
                "data:image/png;base64,AAA",
                "adminPass"
        );

        assertThat(dto.username()).isEqualTo("user@example.com");
        assertThat(dto.password()).isEqualTo("secret123");
        assertThat(dto.name()).isEqualTo("Facundo");
        assertThat(dto.surname()).isEqualTo("Madotta");
        assertThat(dto.age()).isEqualTo(23);
        assertThat(dto.direction()).isEqualTo("CABA");
        assertThat(dto.role()).isEqualTo("ROLE_USER");
        assertThat(dto.profile_image()).isEqualTo("data:image/png;base64,AAA");
        assertThat(dto.adminPassword()).isEqualTo("adminPass");
    }

    @Test
    void implementsUserCredentials_exposesUsernameAndPassword() {
        UserCreateDTO dto = new UserCreateDTO(
                "user@example.com",
                "secret123",
                "Facundo",
                "Madotta",
                23,
                "CABA",
                "ROLE_USER",
                null,
                null
        );

        UserCredentials creds = dto;

        assertThat(creds.username()).isEqualTo("user@example.com");
        assertThat(creds.password()).isEqualTo("secret123");
    }

    @Test
    void asUser_mapsFieldsAndEncryptsPassword_andUsesDefaultImageWhenNull() {
        UserCreateDTO dto = new UserCreateDTO(
                "user@example.com",
                "secret123",
                "Facundo",
                "Madotta",
                23,
                "CABA",
                "ROLE_USER",
                null,          
                null
        );

        Function<String, String> enc = p -> "ENC(" + p + ")";

        User user = dto.asUser(enc);

        assertThat(user.getUsername()).isEqualTo("user@example.com");
        assertThat(user.getPassword()).isEqualTo("ENC(secret123)");
        assertThat(user.getRole()).isEqualTo("ROLE_USER");
        assertThat(user.getName()).isEqualTo("Facundo");
        assertThat(user.getSurname()).isEqualTo("Madotta");
        assertThat(user.getAge()).isEqualTo(23);
        assertThat(user.getDirection()).isEqualTo("CABA");
        assertThat(user.getProfile_image()).isNotNull();
        assertThat(user.getProfile_image().trim()).isNotEmpty();
    }
}
