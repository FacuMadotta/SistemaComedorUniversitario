package ar.uba.fi.ingsoft1.product_example.menu.ingredient;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

import ar.uba.fi.ingsoft1.product_example.menu.ingredients.Ingredient;

class IngredientTest {

    @Test
    void builder_setsFieldsCorrectly() {
        Ingredient ing = Ingredient.builder()
                .id(1L)
                .name("Tomate")
                .quantity(100L)
                .build();

        assertThat(ing.getId()).isEqualTo(1L);
        assertThat(ing.getName()).isEqualTo("Tomate");
        assertThat(ing.getQuantity()).isEqualTo(100L);
    }
}