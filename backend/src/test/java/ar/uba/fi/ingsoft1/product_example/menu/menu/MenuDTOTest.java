package ar.uba.fi.ingsoft1.product_example.menu.menu;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import ar.uba.fi.ingsoft1.product_example.menu.dtos.MenuDTO;

class MenuDTOTest {

    @Test
    void fromEntity_mapsAllFieldsCorrectly() {
        Menu menu = mock(Menu.class);

        when(menu.getId()).thenReturn(1L);
        when(menu.getName()).thenReturn("Milanesa");
        when(menu.getDescription()).thenReturn("Con papas");
        when(menu.getPrice()).thenReturn(1500L);
        when(menu.isDisponibility()).thenReturn(true);
        when(menu.getEstimatedTime()).thenReturn(15);
        when(menu.getCategory()).thenReturn("Principal");

        MenuDTO dto = MenuDTO.fromEntity(menu);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getName()).isEqualTo("Milanesa");
        assertThat(dto.getDescription()).isEqualTo("Con papas");
        assertThat(dto.getPrice()).isEqualTo(1500L);
        assertThat(dto.isDisponibility()).isTrue();
        assertThat(dto.getEstimatedTime()).isEqualTo(15);
        assertThat(dto.getCategory()).isEqualTo("Principal");
    }

    @Test
    void builder_setsFieldsCorrectly() {
        MenuDTO dto = MenuDTO.builder()
                .id(2L)
                .name("Ensalada")
                .description("Vegetariana")
                .price(1000L)
                .disponibility(false)
                .estimatedTime(10)
                .category("Entrada")
                .build();

        assertThat(dto.getId()).isEqualTo(2L);
        assertThat(dto.getName()).isEqualTo("Ensalada");
        assertThat(dto.getDescription()).isEqualTo("Vegetariana");
        assertThat(dto.getPrice()).isEqualTo(1000L);
        assertThat(dto.isDisponibility()).isFalse();
        assertThat(dto.getEstimatedTime()).isEqualTo(10);
        assertThat(dto.getCategory()).isEqualTo("Entrada");
    }
}
