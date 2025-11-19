package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.promotions.PromotionBenefit;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class FixedAmountDiscountEvaluatorTest {

    @Test
    void calculate_returnsFixedAmountValue() {
        FixedAmountDiscountEvaluator evaluator = new FixedAmountDiscountEvaluator();

        CartDTO cart = CartDTO.builder()
                .totalAmount(100.0)
                .products(List.of())
                .build();

        PromotionBenefit benefit = PromotionBenefit.builder()
                .value(150.0)
                .build();

        Double discount = evaluator.calculate(benefit, cart);

        assertThat(discount).isEqualTo(150.0);
    }

    @Test
    void verifyColumns_doesNotThrowForValidBenefit() {
        FixedAmountDiscountEvaluator evaluator = new FixedAmountDiscountEvaluator();

        PromotionBenefit benefit = PromotionBenefit.builder()
                .value(50.0)
                .build();

        assertDoesNotThrow(() -> evaluator.verifyColumns(benefit));
    }
}
