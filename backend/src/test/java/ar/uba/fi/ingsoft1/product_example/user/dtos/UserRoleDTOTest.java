package ar.uba.fi.ingsoft1.product_example.user.dtos;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserRoleDTOTest {

    @Test
    void constructor_andAccessors_workCorrectly() {
        UserRoleDTO dto = new UserRoleDTO(10L, "ROLE_ADMIN");

        assertThat(dto.userId()).isEqualTo(10L);
        assertThat(dto.role()).isEqualTo("ROLE_ADMIN");
    }
}
