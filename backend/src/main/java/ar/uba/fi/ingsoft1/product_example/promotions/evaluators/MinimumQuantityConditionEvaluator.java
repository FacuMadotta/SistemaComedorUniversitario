package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.promotions.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.ConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;

public class MinimumQuantityConditionEvaluator implements ConditionEvaluator {

    @Override
    public boolean evaluate(PromotionCondition condition, CartDTO cart) {
        if (condition.getCondition_value() == null) return false;

        Long productId;
        try {
            productId = Long.parseLong(condition.getCondition_value());
        } catch (NumberFormatException e) {
            throw new InvalidConditionProductIdException(condition.getCondition_value());
        }

        Integer qty = 0;
        if (cart.getProducts() != null) {
            qty = cart.getProducts().stream()
                    .filter(p -> p.getProductId() != null && p.getProductId().equals(productId))
                    .mapToInt(p -> p.getQuantity() == null ? 0 : p.getQuantity())
                    .sum();
        }

        return condition.getOperator().evaluate(qty, condition.getAmount());
    }
}
