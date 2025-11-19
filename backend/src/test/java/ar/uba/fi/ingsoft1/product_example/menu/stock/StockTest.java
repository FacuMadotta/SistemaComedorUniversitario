package ar.uba.fi.ingsoft1.product_example.menu.stock;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.Ingredient;

class StockTest {

    @Test
    void builder_setsFieldsCorrectly() {
        Ingredient ingredient = mock(Ingredient.class);
        Menu menu = mock(Menu.class);

        Stock stock = Stock.builder()
                .id(1L)
                .ingredient(ingredient)
                .menu(menu)
                .quantity(10L)
                .build();

        assertThat(stock.getId()).isEqualTo(1L);
        assertThat(stock.getIngredient()).isSameAs(ingredient);
        assertThat(stock.getMenu()).isSameAs(menu);
        assertThat(stock.getQuantity()).isEqualTo(10L);
    }
}
