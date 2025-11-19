package ar.uba.fi.ingsoft1.product_example.menu.ingredient;

import ar.uba.fi.ingsoft1.product_example.menu.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.product_example.menu.stock.Stock;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import ar.uba.fi.ingsoft1.product_example.menu.dtos.IngredientUpdateResponseDTO;

class IngredientUpdateResponseDTOTest {

    @Test
    void builder_setsFieldsCorrectly() {
        Ingredient ingredient = mock(Ingredient.class);
        Stock stock1 = mock(Stock.class);

        IngredientUpdateResponseDTO dto = IngredientUpdateResponseDTO.builder()
                .ingredient(ingredient)
                .affectedMenus(List.of(stock1))
                .build();

        assertThat(dto.getIngredient()).isSameAs(ingredient);
        assertThat(dto.getAffectedMenus())
                .hasSize(1)
                .containsExactly(stock1);
    }
}
