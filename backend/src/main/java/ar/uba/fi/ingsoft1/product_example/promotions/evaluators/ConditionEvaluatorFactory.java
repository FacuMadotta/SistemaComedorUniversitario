package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.ConditionTypes;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotEvaluatorException;

public class ConditionEvaluatorFactory {
    public static ConditionEvaluator getEvaluator(ConditionTypes type, MenuRepository menuRepository) {
        return switch (type) {
            case MINIMUM_QUANTITY -> new MinimumQuantityConditionEvaluator(menuRepository);
            case MINIMUM_AMOUNT -> new MinimumAmountConditionEvaluator();
            case SPECIFIC_DAY -> new SpecificDayConditionEvaluator();
            case CATEGORY_COUNT -> new CategoryCountConditionEvaluator(menuRepository);
            case FIUBA_MAIL -> new FiubaMailConditionEvaluator();
            // case AFTER_HOURS -> new FirstOrderConditionEvaluator();
            default -> throw new NotEvaluatorException("Tipo de condición inválido: " + type);
        };
    };
}
