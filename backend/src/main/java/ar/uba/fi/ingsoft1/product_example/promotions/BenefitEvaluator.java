package ar.uba.fi.ingsoft1.product_example.promotions;

public interface BenefitEvaluator {
    Double calculate(PromotionBenefit benefit, CartDTO cart);
    boolean verifyColumns(PromotionBenefit benefit);
}
