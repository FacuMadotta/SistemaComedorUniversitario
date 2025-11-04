package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.ConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotAmountException;

public class MinimumQuantityConditionEvaluator implements ConditionEvaluator {

    private MenuRepository menuRepository;
    public MinimumQuantityConditionEvaluator(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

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

    @Override
    public boolean verifyColumns(PromotionCondition condition) {
        if (condition.getCondition_value() == null) {
            throw new InvalidConditionProductIdException("Target product cannot be empty");
        }
        Long productId;
        try {
            productId = Long.parseLong(condition.getCondition_value());
        } catch (NumberFormatException e) {
            throw new InvalidConditionProductIdException("Target product must be a valid product ID");
        }
        if(!menuRepository.existsById(productId)) {
            throw new InvalidConditionProductIdException("Product with ID " + productId + " does not exist");
        }
        if (condition.getAmount() == null || condition.getAmount() <= 0) {
            throw new NotAmountException("Product amount must be positive for Minimum Quantity Condition");
        }
        return true;
    }
}
