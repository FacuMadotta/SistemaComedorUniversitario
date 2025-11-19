package ar.uba.fi.ingsoft1.product_example.promotions;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import ar.uba.fi.ingsoft1.product_example.promotions.enums.ConditionTypes;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.Operator;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.WeekDay;

class PromotionConditionTest {

    @Test
    void testBuilderAndFields() {

        Promotion promo = Promotion.builder()
                .name("Promo Día")
                .description("Solo los lunes")
                .start_date(java.time.LocalDate.now())
                .end_date(java.time.LocalDate.now().plusDays(5))
                .active(true)
                .build();

        PromotionCondition condition = PromotionCondition.builder()
                .promotion(promo)
                .condition_type(ConditionTypes.SPECIFIC_DAY)
                .operator(Operator.EQUALS)
                .week_day(WeekDay.MONDAY)
                .amount(1)
                .condition_value("LUNES")
                .build();

        assertEquals(promo, condition.getPromotion());
        assertEquals(ConditionTypes.SPECIFIC_DAY, condition.getCondition_type());
        assertEquals(Operator.EQUALS, condition.getOperator());
        assertEquals(WeekDay.MONDAY, condition.getWeek_day());
        assertEquals(1, condition.getAmount());
        assertEquals("LUNES", condition.getCondition_value());
    }
}
