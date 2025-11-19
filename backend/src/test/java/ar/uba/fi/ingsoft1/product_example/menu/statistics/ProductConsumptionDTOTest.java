package ar.uba.fi.ingsoft1.product_example.menu.statistics;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

import ar.uba.fi.ingsoft1.product_example.menu.dtos.ProductConsumptionDTO;

class ProductConsumptionDTOTest {

    @Test
    void allArgsConstructor_setsFieldsCorrectly() {
        ProductConsumptionDTO dto = new ProductConsumptionDTO("Pizza", 20L);

        assertThat(dto.getProducto()).isEqualTo("Pizza");
        assertThat(dto.getCantidad_vendida()).isEqualTo(20L);
    }

    @Test
    void noArgsConstructor_andSetters_work() {
        ProductConsumptionDTO dto = new ProductConsumptionDTO();

        dto.setProducto("Hamburguesa");
        dto.setCantidad_vendida(15L);

        assertThat(dto.getProducto()).isEqualTo("Hamburguesa");
        assertThat(dto.getCantidad_vendida()).isEqualTo(15L);
    }
}
