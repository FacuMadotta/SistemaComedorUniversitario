package ar.uba.fi.ingsoft1.product_example.user.dtos;

import ar.uba.fi.ingsoft1.product_example.user.dtos.PasswordResetRequestDTO;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordResetRequestDTOTest {

    @Test
    void constructor_andAccessors_workCorrectly() {
        PasswordResetRequestDTO dto = new PasswordResetRequestDTO("user@example.com");

        assertThat(dto.email()).isEqualTo("user@example.com");
    }
}
