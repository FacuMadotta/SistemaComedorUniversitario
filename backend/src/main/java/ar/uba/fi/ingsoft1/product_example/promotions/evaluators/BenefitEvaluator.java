package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.promotions.PromotionBenefit;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;

public interface BenefitEvaluator {
    Double calculate(PromotionBenefit benefit, CartDTO cart);
    boolean verifyColumns(PromotionBenefit benefit);
}
