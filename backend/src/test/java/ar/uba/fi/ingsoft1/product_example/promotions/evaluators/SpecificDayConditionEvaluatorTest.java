package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotWeekdayException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class SpecificDayConditionEvaluatorTest {

    @Test
    void verifyColumns_throwsNotWeekdayException_whenWeekDayIsNull() {
        SpecificDayConditionEvaluator evaluator = new SpecificDayConditionEvaluator();

        PromotionCondition condition = PromotionCondition.builder()
                .week_day(null)
                .build();

        assertThrows(NotWeekdayException.class,
                () -> evaluator.verifyColumns(condition));
    }
}
