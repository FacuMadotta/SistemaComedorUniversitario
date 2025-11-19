package ar.uba.fi.ingsoft1.product_example.user.dtos;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserDataDTOTest {

    @Test
    void constructor_andAccessors_workCorrectly() {
        UserDataDTO dto = new UserDataDTO(
                1L,
                "user@example.com",
                "Santiago",
                "Madotta",
                "ROLE_USER"
        );

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.username()).isEqualTo("user@example.com");
        assertThat(dto.name()).isEqualTo("Santiago");
        assertThat(dto.surname()).isEqualTo("Madotta");
        assertThat(dto.role()).isEqualTo("ROLE_USER");
    }
}
