package ar.uba.fi.ingsoft1.product_example.promotions.dtos;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MenuCartDTOTest {

    @Test
    void builder_setsFieldsCorrectly() {
        MenuCartDTO dto = MenuCartDTO.builder()
                .productId(10L)
                .quantity(3)
                .unitPrice(250.0)
                .build();

        assertThat(dto.getProductId()).isEqualTo(10L);
        assertThat(dto.getQuantity()).isEqualTo(3);
        assertThat(dto.getUnitPrice()).isEqualTo(250.0);
    }

    @Test
    void noArgsConstructor_andSetters_work() {
        MenuCartDTO dto = new MenuCartDTO();

        dto.setProductId(5L);
        dto.setQuantity(1);
        dto.setUnitPrice(99.9);

        assertThat(dto.getProductId()).isEqualTo(5L);
        assertThat(dto.getQuantity()).isEqualTo(1);
        assertThat(dto.getUnitPrice()).isEqualTo(99.9);
    }
}
