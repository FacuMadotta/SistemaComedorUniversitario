package ar.uba.fi.ingsoft1.product_example.user.dtos;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordChangeDTOTest {

    @Test
    void constructor_andAccessors_workCorrectly() {
        PasswordChangeDTO dto = new PasswordChangeDTO(
                "oldPass123",
                "newPass456",
                "newPass456"
        );

        assertThat(dto.currentPassword()).isEqualTo("oldPass123");
        assertThat(dto.newPassword()).isEqualTo("newPass456");
        assertThat(dto.newPasswordConfirm()).isEqualTo("newPass456");
    }
}
