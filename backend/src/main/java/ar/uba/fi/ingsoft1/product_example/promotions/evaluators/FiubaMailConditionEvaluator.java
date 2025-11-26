package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;

public class FiubaMailConditionEvaluator implements ConditionEvaluator {

    private final String FIUBA_EMAIL_DOMAIN = "fi.uba.ar";

    @Override
    public boolean evaluate(PromotionCondition condition, CartDTO cart, String userEmail) {
        System.out.println("Evaluating FiubaMailConditionEvaluator with userEmail: " + userEmail);
        if (userEmail == null) return false;
        return userEmail.endsWith(FIUBA_EMAIL_DOMAIN);
    }

    @Override
    public boolean verifyColumns(PromotionCondition condition) {
        return true; // No necesita otros datos en las columnas
    }
    
}
