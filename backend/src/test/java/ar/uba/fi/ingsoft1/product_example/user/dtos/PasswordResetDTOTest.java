package ar.uba.fi.ingsoft1.product_example.user.dtos;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordResetDTOTest {

    @Test
    void constructor_andAccessors_workCorrectly() {
        PasswordResetDTO dto = new PasswordResetDTO(
                "token-123",
                "newSecret789"
        );

        assertThat(dto.token()).isEqualTo("token-123");
        assertThat(dto.newPassword()).isEqualTo("newSecret789");
    }
}
