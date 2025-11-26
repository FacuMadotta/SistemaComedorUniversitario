package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;

public interface ConditionEvaluator {
    boolean evaluate(PromotionCondition condition, CartDTO cart, String userEmail);
    boolean verifyColumns(PromotionCondition condition);
}
