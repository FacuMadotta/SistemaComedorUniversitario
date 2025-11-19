package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.promotions.PromotionBenefit;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class PercentageDiscountEvaluatorTest {

    @Test
    void calculate_returnsNonNegativeDiscount_notGreaterThanTotal() {
        PercentageDiscountEvaluator evaluator = new PercentageDiscountEvaluator();

        CartDTO cart = CartDTO.builder()
                .totalAmount(200.0)
                .products(java.util.List.of())
                .build();

        PromotionBenefit benefit = PromotionBenefit.builder()
                .value(10.0) // 10%
                .build();

        Double discount = evaluator.calculate(benefit, cart);

        assertThat(discount).isNotNull();
        assertThat(discount).isGreaterThanOrEqualTo(0.0);
        assertThat(discount).isLessThanOrEqualTo(200.0);
    }

    @Test
    void verifyColumns_doesNotThrowForBasicBenefit() {
        PercentageDiscountEvaluator evaluator = new PercentageDiscountEvaluator();
        PromotionBenefit benefit = PromotionBenefit.builder()
                .value(10.0)
                .build();

        assertDoesNotThrow(() -> evaluator.verifyColumns(benefit));
    }
}
