package ar.uba.fi.ingsoft1.product_example.promotions;

import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.ConditionTypes;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.CategoryCountConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.MinimumAmountConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.MinimumQuantityConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.SpecificDayConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotEvaluatorException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class ConditionEvaluatorFactoryTest {

    private final MenuRepository menuRepository = mock(MenuRepository.class);

    @Test
    void getEvaluator_returnsMinimumQuantityEvaluator_whenTypeIsMinimumQuantity() {
        ConditionEvaluator evaluator =
                ConditionEvaluatorFactory.getEvaluator(ConditionTypes.MINIMUM_QUANTITY, menuRepository);

        assertThat(evaluator).isInstanceOf(MinimumQuantityConditionEvaluator.class);
    }

    @Test
    void getEvaluator_returnsMinimumAmountEvaluator_whenTypeIsMinimumAmount() {
        ConditionEvaluator evaluator =
                ConditionEvaluatorFactory.getEvaluator(ConditionTypes.MINIMUM_AMOUNT, menuRepository);

        assertThat(evaluator).isInstanceOf(MinimumAmountConditionEvaluator.class);
    }

    @Test
    void getEvaluator_returnsSpecificDayEvaluator_whenTypeIsSpecificDay() {
        ConditionEvaluator evaluator =
                ConditionEvaluatorFactory.getEvaluator(ConditionTypes.SPECIFIC_DAY, menuRepository);

        assertThat(evaluator).isInstanceOf(SpecificDayConditionEvaluator.class);
    }

    @Test
    void getEvaluator_returnsCategoryCountEvaluator_whenTypeIsCategoryCount() {
        ConditionEvaluator evaluator =
                ConditionEvaluatorFactory.getEvaluator(ConditionTypes.CATEGORY_COUNT, menuRepository);

        assertThat(evaluator).isInstanceOf(CategoryCountConditionEvaluator.class);
    }
}
