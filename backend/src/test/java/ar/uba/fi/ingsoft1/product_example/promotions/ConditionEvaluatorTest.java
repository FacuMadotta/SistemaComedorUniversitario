package ar.uba.fi.ingsoft1.product_example.promotions;

import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ConditionEvaluatorTest {

    static class DummyConditionEvaluator implements ConditionEvaluator {
        @Override
        public boolean evaluate(PromotionCondition condition, CartDTO cart) {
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

        assertThat(evaluator.evaluate(condition, cart)).isTrue();
        assertThat(evaluator.verifyColumns(condition)).isTrue();

        assertThat(evaluator.evaluate(null, cart)).isFalse();
        assertThat(evaluator.verifyColumns(null)).isFalse();
    }
}
