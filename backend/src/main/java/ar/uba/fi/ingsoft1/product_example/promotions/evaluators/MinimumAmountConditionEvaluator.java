package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.ConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotAmountException;

public class MinimumAmountConditionEvaluator implements ConditionEvaluator {

    @Override
    public boolean evaluate(PromotionCondition condition, CartDTO cart, String userEmail) {
        double total = cart.getTotalAmount() == null ? 0.0 : cart.getTotalAmount();
        Double required = condition.getAmount() == null ? null : Double.valueOf(condition.getAmount());
        return condition.getOperator().evaluate(total, required);
    }

    @Override
    public boolean verifyColumns(PromotionCondition condition) {
        if (condition.getAmount() == null || condition.getAmount() <= 0) {
            throw new NotAmountException("El monto para la condición de monto mínimo debe ser positivo");
        }
        return true;
    }
}
