package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import java.time.LocalDate;

import ar.uba.fi.ingsoft1.product_example.promotions.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.ConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.WeekDay;

public class SpecificDayConditionEvaluator implements ConditionEvaluator {

    @Override
    public boolean evaluate(PromotionCondition condition, CartDTO cart) {
        int todayValue = LocalDate.now().getDayOfWeek().getValue();
        WeekDay today = WeekDay.fromValue(todayValue);
        return condition.getOperator().evaluate(today, condition.getWeek_day());
    }
}
