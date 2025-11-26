package ar.uba.fi.ingsoft1.product_example.promotions;

import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.BenefitEvaluator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BenefitEvaluatorTest {
    
    static class DummyBenefitEvaluator implements BenefitEvaluator {
        @Override
        public Double calculate(PromotionBenefit benefit, CartDTO cart) {
            return 42.0;
        }

        @Override
        public boolean verifyColumns(PromotionBenefit benefit) {
            return benefit != null;
        }
    }

    @Test
    void dummyImplementation_respectsContract() {
        BenefitEvaluator evaluator = new DummyBenefitEvaluator();

        Double result = evaluator.calculate(null, null);
        boolean verified = evaluator.verifyColumns(new PromotionBenefit());

        assertThat(result).isEqualTo(42.0);
        assertThat(verified).isTrue();
    }
}
