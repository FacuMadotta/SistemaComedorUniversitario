package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FiubaMailConditionEvaluatorTest {

    @Test
    void evaluate_returnsTrue_forFiubaEmail() {
        FiubaMailConditionEvaluator evaluator = new FiubaMailConditionEvaluator();
        PromotionCondition condition = PromotionCondition.builder().build();
        CartDTO cart = CartDTO.builder().totalAmount(0.0).products(java.util.List.of()).build();

        boolean result = evaluator.evaluate(condition, cart, "usuario@fi.uba.ar");

        assertTrue(result, "Expected evaluator to return true for fi.uba.ar email");
    }

    @Test
    void evaluate_returnsFalse_forNonFiubaEmail() {
        FiubaMailConditionEvaluator evaluator = new FiubaMailConditionEvaluator();
        PromotionCondition condition = PromotionCondition.builder().build();
        CartDTO cart = CartDTO.builder().totalAmount(0.0).products(java.util.List.of()).build();

        boolean result = evaluator.evaluate(condition, cart, "user@gmail.com");

        assertFalse(result, "Expected evaluator to return false for non-fiuba email");
    }

    @Test
    void evaluate_returnsFalse_forNullEmail() {
        FiubaMailConditionEvaluator evaluator = new FiubaMailConditionEvaluator();
        PromotionCondition condition = PromotionCondition.builder().build();
        CartDTO cart = CartDTO.builder().totalAmount(0.0).products(java.util.List.of()).build();

        boolean result = evaluator.evaluate(condition, cart, null);

        assertFalse(result, "Expected evaluator to return false when email is null");
    }

    @Test
    void verifyColumns_returnsTrue() {
        FiubaMailConditionEvaluator evaluator = new FiubaMailConditionEvaluator();
        PromotionCondition condition = PromotionCondition.builder().build();

        assertTrue(evaluator.verifyColumns(condition));
    }
}
