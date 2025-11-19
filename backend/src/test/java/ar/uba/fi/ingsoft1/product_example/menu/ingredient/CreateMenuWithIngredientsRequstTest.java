package ar.uba.fi.ingsoft1.product_example.menu.ingredient;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

import ar.uba.fi.ingsoft1.product_example.menu.ingredients.CreateMenuWithIngredientsRequest;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.MenuIngredientRequest;

class CreateMenuWithIngredientsRequestTest {

    @Test
    void builder_setsMenuAndIngredients() {
        Menu menu = new Menu();
        MenuIngredientRequest req = MenuIngredientRequest.builder()
                .ingredientId(1L)
                .quantityNeeded(10L)
                .build();

        CreateMenuWithIngredientsRequest request =
                CreateMenuWithIngredientsRequest.builder()
                        .menu(menu)
                        .ingredients(List.of(req))
                        .build();

        assertThat(request.getMenu()).isEqualTo(menu);
        assertThat(request.getIngredients()).hasSize(1);
        assertThat(request.getIngredients().get(0).getIngredientId()).isEqualTo(1L);
    }
}
