package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.BenefitEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.BenefitType;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotEvaluatorException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BenefitEvaluatorFactoryTest {

    private final MenuRepository dummyRepo = null;

    @Test
    void getEvaluator_returnsPercentageDiscountEvaluator() {
        BenefitEvaluator evaluator = BenefitEvaluatorFactory.getEvaluator(
                BenefitType.PERCENTAGE_DISCOUNT,
                dummyRepo
        );

        assertThat(evaluator).isInstanceOf(PercentageDiscountEvaluator.class);
    }

    @Test
    void getEvaluator_returnsFixedAmountDiscountEvaluator() {
        BenefitEvaluator evaluator = BenefitEvaluatorFactory.getEvaluator(
                BenefitType.FIXED_AMOUNT_DISCOUNT,
                dummyRepo
        );

        assertThat(evaluator).isInstanceOf(FixedAmountDiscountEvaluator.class);
    }

    @Test
    void getEvaluator_returnsProductDiscountEvaluator() {
        BenefitEvaluator evaluator = BenefitEvaluatorFactory.getEvaluator(
                BenefitType.PRODUCT_DISCOUNT,
                dummyRepo
        );

        assertThat(evaluator).isInstanceOf(ProductDiscountEvaluator.class);
    }

    @Test
    void getEvaluator_returnsBuyXGetYFreeEvaluator() {
        BenefitEvaluator evaluator = BenefitEvaluatorFactory.getEvaluator(
                BenefitType.BUY_X_GET_Y_FREE,
                dummyRepo
        );

        assertThat(evaluator).isInstanceOf(BuyXGetYFreeEvaluator.class);
    }

    @Test
    void getEvaluator_throwsNullPointer_whenTypeIsNull() {
        assertThrows(NullPointerException.class,
                () -> BenefitEvaluatorFactory.getEvaluator(null, dummyRepo));
    }
}
