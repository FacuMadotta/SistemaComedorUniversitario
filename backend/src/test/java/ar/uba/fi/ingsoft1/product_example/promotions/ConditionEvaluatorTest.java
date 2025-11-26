package ar.uba.fi.ingsoft1.product_example.promotions;

import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.ConditionEvaluator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ConditionEvaluatorTest {

    static class DummyConditionEvaluator implements ConditionEvaluator {
        @Override
        public boolean evaluate(PromotionCondition condition, CartDTO cart, String userEmail) {
            return condition != null && cart != null;
        }

        @Override
        public boolean verifyColumns(PromotionCondition condition) {
            return condition != null;
        }
    }

    @Test
    void dummyImplementation_respectsContract() {
        ConditionEvaluator evaluator = new DummyConditionEvaluator();

        PromotionCondition condition = new PromotionCondition();
        CartDTO cart = new CartDTO();

        assertThat(evaluator.evaluate(condition, cart, null)).isTrue();
        assertThat(evaluator.verifyColumns(condition)).isTrue();
        assertThat(evaluator.evaluate(null, cart, null)).isFalse();
        assertThat(evaluator.verifyColumns(null)).isFalse();
    }
}
