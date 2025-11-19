package ar.uba.fi.ingsoft1.product_example.user.dtos;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserProfileDTOTest {

    @Test
    void constructor_andAccessors_workCorrectly() {
        UserProfileDTO dto = new UserProfileDTO(
                "user@example.com",
                "ROLE_USER",
                "Facundo",
                "Madotta",
                23,
                "CABA",
                "data:image/png;base64,AAA"
        );

        assertThat(dto.username()).isEqualTo("user@example.com");
        assertThat(dto.role()).isEqualTo("ROLE_USER");
        assertThat(dto.name()).isEqualTo("Facundo");
        assertThat(dto.surname()).isEqualTo("Madotta");
        assertThat(dto.age()).isEqualTo(23);
        assertThat(dto.direction()).isEqualTo("CABA");
        assertThat(dto.profile_image()).isEqualTo("data:image/png;base64,AAA");
    }
}
