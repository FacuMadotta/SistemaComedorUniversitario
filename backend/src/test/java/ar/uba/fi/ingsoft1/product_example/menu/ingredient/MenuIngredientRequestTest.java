package ar.uba.fi.ingsoft1.product_example.menu.ingredient;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

import ar.uba.fi.ingsoft1.product_example.menu.ingredients.MenuIngredientRequest;

class MenuIngredientRequestTest {

    @Test
    void builder_setsFieldsCorrectly() {
        MenuIngredientRequest req = MenuIngredientRequest.builder()
                .ingredientId(5L)
                .quantityNeeded(20L)
                .build();

        assertThat(req.getIngredientId()).isEqualTo(5L);
        assertThat(req.getQuantityNeeded()).isEqualTo(20L);
    }
}
