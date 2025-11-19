package ar.uba.fi.ingsoft1.product_example.menu.statistics;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

import ar.uba.fi.ingsoft1.product_example.menu.dtos.PeriodDemandDTO;

class PeriodDemandDTOTest {

    @Test
    void allArgsConstructor_setsFieldsCorrectly() {
        PeriodDemandDTO dto = new PeriodDemandDTO("2025-01-01", 10L);

        assertThat(dto.getPeriodo()).isEqualTo("2025-01-01");
        assertThat(dto.getPedidos()).isEqualTo(10L);
    }

    @Test
    void noArgsConstructor_andSetters_work() {
        PeriodDemandDTO dto = new PeriodDemandDTO();

        dto.setPeriodo("hour");
        dto.setPedidos(5L);

        assertThat(dto.getPeriodo()).isEqualTo("hour");
        assertThat(dto.getPedidos()).isEqualTo(5L);
    }
}
