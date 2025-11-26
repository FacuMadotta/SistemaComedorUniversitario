package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.ConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.MenuCartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotAmountException;

import java.util.Optional;

public class CategoryCountConditionEvaluator implements ConditionEvaluator {

    private final MenuRepository menuRepository;

    public CategoryCountConditionEvaluator(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @Override
    public boolean evaluate(PromotionCondition condition, CartDTO cart, String userEmail) {
        if (condition.getCondition_value() == null) return false;
        String category = condition.getCondition_value();
        Integer totalInCategory = 0;
        for (MenuCartDTO menu : cart.getProducts()) {
            Optional<Menu> product = menuRepository.findById(menu.getProductId());
            if (product.isPresent() && product.get().getCategory() != null && product.get().getCategory().equalsIgnoreCase(category)) {
                totalInCategory += menu.getQuantity();
            }
        }
        return condition.getOperator().evaluate(totalInCategory, condition.getAmount());
    }

    @Override
    public boolean verifyColumns(PromotionCondition condition) {
        if (condition.getCondition_value() == null || condition.getCondition_value().isEmpty()) {
            throw new InvalidConditionCategoryValueException("El nombre de la condición no puede estar vacío");
        }
        if (condition.getAmount() == null || condition.getAmount() <= 0) {
            throw new NotAmountException("La cantidad de productos debe ser positiva");
        }
        return true;
    }
}
