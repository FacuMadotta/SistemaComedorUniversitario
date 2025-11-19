package ar.uba.fi.ingsoft1.product_example.menu.stock;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import ar.uba.fi.ingsoft1.product_example.menu.dtos.StockItemDTO;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.Ingredient;

class StockItemDTOTest {

    @Test
    void fromEntity_mapsFieldsCorrectly() {
        Ingredient ingredient = mock(Ingredient.class);

        Stock stock = Stock.builder()
                .id(1L)
                .ingredient(ingredient)
                .quantity(5L)
                .build();

        StockItemDTO dto = StockItemDTO.fromEntity(stock);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getIngredient()).isSameAs(ingredient);
        assertThat(dto.getQuantity()).isEqualTo(5L);
    }
}
