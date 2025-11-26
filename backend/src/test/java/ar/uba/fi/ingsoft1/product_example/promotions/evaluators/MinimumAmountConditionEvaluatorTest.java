package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.Operator;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotAmountException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MinimumAmountConditionEvaluatorTest {

    @Test
    void evaluate_doesNotThrow_forValidConditionAndCart() {
        MinimumAmountConditionEvaluator evaluator = new MinimumAmountConditionEvaluator();

        PromotionCondition condition = PromotionCondition.builder()
                .amount(100)
                .operator(Operator.GREATER_OR_EQUAL)
                .build();

        CartDTO cart = CartDTO.builder()
                .totalAmount(150.0)
                .products(List.of())
                .build();

        assertDoesNotThrow(() -> evaluator.evaluate(condition, cart, null));
    }

    @Test
    void verifyColumns_returnsTrue_forValidCondition() {
        MinimumAmountConditionEvaluator evaluator = new MinimumAmountConditionEvaluator();

        PromotionCondition condition = PromotionCondition.builder()
                .amount(100)
                .build();

        assertThat(evaluator.verifyColumns(condition)).isTrue();
    }

    @Test
    void verifyColumns_throwsNotAmountException_whenAmountInvalid() {
        MinimumAmountConditionEvaluator evaluator = new MinimumAmountConditionEvaluator();

        PromotionCondition condition = PromotionCondition.builder()
                .amount(0)
                .build();

        assertThrows(NotAmountException.class,
                () -> evaluator.verifyColumns(condition));
    }
}
