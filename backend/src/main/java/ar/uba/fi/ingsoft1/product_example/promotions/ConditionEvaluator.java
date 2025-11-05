package ar.uba.fi.ingsoft1.product_example.promotions;

public interface ConditionEvaluator {
    boolean evaluate(PromotionCondition condition, CartDTO cart);
    boolean verifyColumns(PromotionCondition condition);
}
