package ar.uba.fi.ingsoft1.product_example.user.dtos;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RefreshDTOTest {

    @Test
    void constructor_andAccessors_workCorrectly() {
        RefreshDTO dto = new RefreshDTO("refresh-token-xyz");

        assertThat(dto.refreshToken()).isEqualTo("refresh-token-xyz");
    }
}
