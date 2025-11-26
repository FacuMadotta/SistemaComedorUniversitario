package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.BenefitType;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotEvaluatorException;

public class BenefitEvaluatorFactory {
    public static BenefitEvaluator getEvaluator(BenefitType type, MenuRepository menuRepository) {
        return switch (type) {
            case PERCENTAGE_DISCOUNT -> new PercentageDiscountEvaluator();
            case FIXED_AMOUNT_DISCOUNT -> new FixedAmountDiscountEvaluator();
            case BUY_X_GET_Y_FREE -> new BuyXGetYFreeEvaluator(menuRepository);
            case PRODUCT_DISCOUNT -> new ProductDiscountEvaluator(menuRepository);
            case FREE_CATEGORY_ITEM -> new FreeCategoryItemEvaluator(menuRepository);
            default -> throw new NotEvaluatorException(String.valueOf(type));
        };
    }
}
