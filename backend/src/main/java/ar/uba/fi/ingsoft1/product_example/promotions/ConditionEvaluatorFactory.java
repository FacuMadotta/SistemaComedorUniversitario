package ar.uba.fi.ingsoft1.product_example.promotions;

import ar.uba.fi.ingsoft1.product_example.promotions.enums.ConditionTypes;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.MinimumAmountConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.MinimumQuantityConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.SpecificDayConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.CategoryCountConditionEvaluator;

public class ConditionEvaluatorFactory {
    public static ConditionEvaluator getEvaluator(ConditionTypes type) {
        return switch (type) {
            case MINIMUM_QUANTITY -> new MinimumQuantityConditionEvaluator();
            case MINIMUM_AMOUNT -> new MinimumAmountConditionEvaluator();
            case SPECIFIC_DAY -> new SpecificDayConditionEvaluator();
            case CATEGORY_COUNT -> new CategoryCountConditionEvaluator();
            default -> (condition, cart) -> { throw new UnsupportedOperationException("Unsupported condition type: " + type); };
        };
    }
}
