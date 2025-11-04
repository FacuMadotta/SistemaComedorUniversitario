package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.promotions.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.ConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotAmountException;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public class CategoryCountConditionEvaluator implements ConditionEvaluator {

    @Override
    public boolean evaluate(PromotionCondition condition, CartDTO cart) {
        if (condition.getCondition_value() == null) return false;

        // Expect condition_value to be a comma-separated list of product ids that belong to the category
        Set<Long> productIds;
        try {
            productIds = Arrays.stream(condition.getCondition_value().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Long::parseLong)
                    .collect(Collectors.toSet());
        } catch (NumberFormatException e) {
            throw new InvalidConditionCategoryValueException(condition.getCondition_value());
        }

        Integer totalInCategory = 0;
        if (cart.getProducts() != null) {
            totalInCategory = cart.getProducts().stream()
                    .filter(p -> p.getProductId() != null && productIds.contains(p.getProductId()))
                    .mapToInt(p -> p.getQuantity() == null ? 0 : p.getQuantity())
                    .sum();
        }

        return condition.getOperator().evaluate(totalInCategory, condition.getAmount());
    }

    @Override
    public boolean verifyColumns(PromotionCondition condition) {
        if (condition.getCondition_value() == null) {
            throw new InvalidConditionCategoryValueException("Condition value cannot be null for Category Count Condition");
        }
        try {
            Arrays.stream(condition.getCondition_value().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Long::parseLong)
                    .collect(Collectors.toSet());
        } catch (NumberFormatException e) {
            throw new InvalidConditionCategoryValueException(condition.getCondition_value());
        }
        if (condition.getAmount() == null || condition.getAmount() < 0) {
            throw new NotAmountException("Product amount cannot be null or negative for Category Count Condition");
        }
        return true;
    }
}
