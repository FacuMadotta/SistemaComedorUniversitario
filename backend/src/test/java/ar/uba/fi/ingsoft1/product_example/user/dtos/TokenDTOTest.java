package ar.uba.fi.ingsoft1.product_example.user.dtos;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TokenDTOTest {

    @Test
    void constructor_andAccessors_workCorrectly() {
        TokenDTO dto = new TokenDTO("access-123", "refresh-456");

        assertThat(dto.accessToken()).isEqualTo("access-123");
        assertThat(dto.refreshToken()).isEqualTo("refresh-456");
    }
}
