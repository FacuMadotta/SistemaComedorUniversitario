package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.promotions.BenefitEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionBenefit;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotFixedAmountException;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;

public class FixedAmountDiscountEvaluator implements BenefitEvaluator {

    @Override
    public Double calculate(PromotionBenefit b, CartDTO cart) {
        return b.getValue() == null ? 0.0 : b.getValue();
    }

    @Override
    public boolean verifyColumns(PromotionBenefit b) {
        if (b.getValue() == null || b.getValue() <= 0) {
            throw new NotFixedAmountException("El valor del monto fijo debe ser proporcionado y positivo");
        }
        return true;
    }
}
