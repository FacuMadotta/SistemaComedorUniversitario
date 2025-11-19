package ar.uba.fi.ingsoft1.product_example.menu.ingredient;

import ar.uba.fi.ingsoft1.product_example.menu.dtos.MenuDTO;
import ar.uba.fi.ingsoft1.product_example.menu.dtos.StockDTO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import ar.uba.fi.ingsoft1.product_example.menu.ingredients.MenuWithIngredientsResponse;

class MenuWithIngredientsResponseTest {

    @Test
    void builder_setsMenuAndIngredients() {
        MenuDTO menuDTO = mock(MenuDTO.class);
        StockDTO stockDTO = mock(StockDTO.class);

        MenuWithIngredientsResponse response = MenuWithIngredientsResponse.builder()
                .menu(menuDTO)
                .ingredients(List.of(stockDTO))
                .build();

        assertThat(response.getMenu()).isEqualTo(menuDTO);
        assertThat(response.getIngredients()).containsExactly(stockDTO);
    }
}
