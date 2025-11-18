package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.promotions.BenefitEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionBenefit;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotAmountPercentageException;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;

public class PercentageDiscountEvaluator implements BenefitEvaluator {

    @Override
    public Double calculate(PromotionBenefit b, CartDTO cart) {
        Double cartTotal = cart.getTotalAmount();
        Double percent = b.getValue();
        if (percent == null) return 0.0;
        return cartTotal * percent / 100;
    }

    @Override
    public boolean verifyColumns(PromotionBenefit b) {
        if (b.getValue() == null || b.getValue() <= 0) {
            throw new NotAmountPercentageException("El valor de porcentaje debe ser proporcionado y positivo");
        }
        return true;
    }
}
