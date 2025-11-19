package ar.uba.fi.ingsoft1.product_example.menu.ingredient;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import ar.uba.fi.ingsoft1.product_example.menu.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.IngredientRepository;


import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class IngredientRepositoryTest {

    @Autowired
    private IngredientRepository ingredientRepository;

    @Test
    void findByNameContainingIgnoreCase_returnsMatchingIngredients() {
        Ingredient i1 = Ingredient.builder().name("Tomate").quantity(100L).build();
        Ingredient i2 = Ingredient.builder().name("Lechuga").quantity(50L).build();
        Ingredient i3 = Ingredient.builder().name("Sal").quantity(10L).build();

        ingredientRepository.saveAll(List.of(i1, i2, i3));

        List<Ingredient> result = ingredientRepository.findByNameContainingIgnoreCase("to");

        assertThat(result)
                .hasSize(1)
                .first()
                .extracting(Ingredient::getName)
                .isEqualTo("Tomate");
    }

    @Test
    void existsByName_returnsTrueWhenIngredientExists() {
        Ingredient i1 = Ingredient.builder().name("Tomate").quantity(100L).build();
        ingredientRepository.save(i1);

        boolean exists = ingredientRepository.existsByName("Tomate");
        boolean notExists = ingredientRepository.existsByName("Lechuga");

        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }
}