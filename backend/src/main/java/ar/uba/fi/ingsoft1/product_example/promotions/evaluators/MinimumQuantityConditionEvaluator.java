package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.promotions.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.ConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;

public class MinimumQuantityConditionEvaluator implements ConditionEvaluator {

    @Override
    public boolean evaluate(PromotionCondition condition, CartDTO cart) {
        int totalQuantity = 0;
        if (cart.getProducts() != null) {
            totalQuantity = cart.getProducts().stream().mapToInt(p -> p.getQuantity() == null ? 0 : p.getQuantity()).sum();
        }
        return condition.getOperator().evaluate(totalQuantity, condition.getAmount());
    }
}
