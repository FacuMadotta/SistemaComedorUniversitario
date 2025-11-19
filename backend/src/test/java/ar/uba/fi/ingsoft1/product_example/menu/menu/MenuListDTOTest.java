package ar.uba.fi.ingsoft1.product_example.menu.menu;

import ar.uba.fi.ingsoft1.product_example.menu.stock.Stock;
import ar.uba.fi.ingsoft1.product_example.menu.dtos.StockItemDTO;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.dtos.MenuListDTO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class MenuListDTOTest {

    @Test
    void fromEntity_mapsMenuAndStockItemsCorrectly() {
        Ingredient ingredient = Ingredient.builder()
                .id(5L)
                .name("Tomate")
                .quantity(100L)
                .build();

        Stock stock = new Stock();
        stock.setId(10L);
        stock.setIngredient(ingredient);
        stock.setQuantity(3L);

        Menu menu = mock(Menu.class);
        when(menu.getId()).thenReturn(1L);
        when(menu.getName()).thenReturn("Hamburguesa");
        when(menu.getDescription()).thenReturn("Completa");
        when(menu.getPrice()).thenReturn(2000L);
        when(menu.isDisponibility()).thenReturn(true);
        when(menu.getCategory()).thenReturn("Principal");
        when(menu.getEstimatedTime()).thenReturn(20);
        when(menu.getStockItems()).thenReturn(List.of(stock));

        MenuListDTO dto = MenuListDTO.fromEntity(menu);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getName()).isEqualTo("Hamburguesa");
        assertThat(dto.getDescription()).isEqualTo("Completa");
        assertThat(dto.getPrice()).isEqualTo(2000L);
        assertThat(dto.isDisponibility()).isTrue();
        assertThat(dto.getCategory()).isEqualTo("Principal");
        assertThat(dto.getEstimatedTime()).isEqualTo(20);

        assertThat(dto.getStockItems()).hasSize(1);
        StockItemDTO itemDTO = dto.getStockItems().get(0);
        assertThat(itemDTO.getId()).isEqualTo(10L);
        assertThat(itemDTO.getQuantity()).isEqualTo(3L);
        assertThat(itemDTO.getIngredient().getId()).isEqualTo(5L);
        assertThat(itemDTO.getIngredient().getName()).isEqualTo("Tomate");
    }

    @Test
    void fromEntity_whenMenuHasNoStockItems_returnsEmptyList() {
        Menu menu = mock(Menu.class);
        when(menu.getId()).thenReturn(1L);
        when(menu.getName()).thenReturn("Milanesa");
        when(menu.getDescription()).thenReturn("Con papas");
        when(menu.getPrice()).thenReturn(1500L);
        when(menu.isDisponibility()).thenReturn(true);
        when(menu.getCategory()).thenReturn("Principal");
        when(menu.getEstimatedTime()).thenReturn(15);
        when(menu.getStockItems()).thenReturn(null);

        MenuListDTO dto = MenuListDTO.fromEntity(menu);

        assertThat(dto.getStockItems()).isNotNull();
        assertThat(dto.getStockItems()).isEmpty();
    }
}
