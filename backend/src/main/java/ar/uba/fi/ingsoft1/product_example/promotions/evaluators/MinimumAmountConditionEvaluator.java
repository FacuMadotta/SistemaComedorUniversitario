package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.promotions.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.ConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;

public class MinimumAmountConditionEvaluator implements ConditionEvaluator {

    @Override
    public boolean evaluate(PromotionCondition condition, CartDTO cart) {
        double total = cart.getTotalAmount() == null ? 0.0 : cart.getTotalAmount();
        Double required = condition.getAmount() == null ? null : Double.valueOf(condition.getAmount());
        return condition.getOperator().evaluate(total, required);
    }
}
