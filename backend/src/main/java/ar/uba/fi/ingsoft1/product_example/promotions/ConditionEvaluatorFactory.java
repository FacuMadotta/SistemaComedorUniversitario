package ar.uba.fi.ingsoft1.product_example.promotions;

import ar.uba.fi.ingsoft1.product_example.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.ConditionTypes;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.MinimumAmountConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.MinimumQuantityConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.SpecificDayConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotEvaluatorException;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.CategoryCountConditionEvaluator;

public class ConditionEvaluatorFactory {
    public static ConditionEvaluator getEvaluator(ConditionTypes type, MenuRepository menuRepository) {
        return switch (type) {
            case MINIMUM_QUANTITY -> new MinimumQuantityConditionEvaluator(menuRepository);
            case MINIMUM_AMOUNT -> new MinimumAmountConditionEvaluator();
            case SPECIFIC_DAY -> new SpecificDayConditionEvaluator();
            case CATEGORY_COUNT -> new CategoryCountConditionEvaluator();
            default -> throw new NotEvaluatorException("Invalid condition type: " + type);
        };
    };
}
