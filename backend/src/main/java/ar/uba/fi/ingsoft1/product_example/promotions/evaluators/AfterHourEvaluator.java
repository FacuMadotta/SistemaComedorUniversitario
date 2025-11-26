package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import java.time.LocalTime;
import java.time.ZoneId;

import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotAmountException;

public class AfterHourEvaluator implements ConditionEvaluator {
    @Override
    public boolean evaluate(PromotionCondition condition, CartDTO cart, String userEmail) {
        LocalTime now = LocalTime.now(ZoneId.of("America/Argentina/Buenos_Aires"));
        int currentHour = now.getHour();
        return currentHour >= condition.getAmount();
    }

    @Override
    public boolean verifyColumns(PromotionCondition condition) {
        if (condition.getAmount() == null || condition.getAmount() < 0 || condition.getAmount() > 24) {
            throw new NotAmountException("El monto para la condición de After Hour debe estar dentro de las 24hs");
        }
        return true;
    }
    
}
