package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import java.time.LocalDate;

import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.ConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.WeekDay;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotWeekdayException;

public class SpecificDayConditionEvaluator implements ConditionEvaluator {

    @Override
    public boolean evaluate(PromotionCondition condition, CartDTO cart, String userEmail) {
        int todayValue = LocalDate.now().getDayOfWeek().getValue();
        WeekDay today = WeekDay.fromValue(todayValue);
        return condition.getOperator().evaluate(today, condition.getWeek_day());
    }

    @Override
    public boolean verifyColumns(PromotionCondition condition) {
        if (condition.getWeek_day() == null) {
            throw new NotWeekdayException("El día de la semana no puede ser nulo para la condición de día específico");
        }
        return true;
    }
}
