package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.ConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotAmountException;

public class MinimumQuantityConditionEvaluator implements ConditionEvaluator {

    private MenuRepository menuRepository;
    public MinimumQuantityConditionEvaluator(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @Override
    public boolean evaluate(PromotionCondition condition, CartDTO cart, String userEmail) {
        if (condition.getCondition_value() == null) return false;

        Long productId;
        try {
            productId = Long.parseLong(condition.getCondition_value());
        } catch (NumberFormatException e) {
            throw new InvalidConditionProductIdException(condition.getCondition_value());
        }

        Integer qty = 0;
        if (cart.getProducts() != null) {
            qty = cart.getProducts().stream()
                    .filter(p -> p.getProductId() != null && p.getProductId().equals(productId))
                    .mapToInt(p -> p.getQuantity() == null ? 0 : p.getQuantity())
                    .sum();
        }

        return condition.getOperator().evaluate(qty, condition.getAmount());
    }

    @Override
    public boolean verifyColumns(PromotionCondition condition) {
        if (condition.getCondition_value() == null) {
            throw new InvalidConditionProductIdException("El producto objetivo no puede estar vacío");
        }
        Long productId;
        try {
            productId = Long.parseLong(condition.getCondition_value());
        } catch (NumberFormatException e) {
            throw new InvalidConditionProductIdException("El producto objetivo debe tener un ID válido");
        }
        if(!menuRepository.existsById(productId)) {
            throw new InvalidConditionProductIdException("El ID de producto " + productId + " no existe");
        }
        if (condition.getAmount() == null || condition.getAmount() <= 0) {
            throw new NotAmountException("La cantidad de productos debe ser positiva para la condición de cantidad mínima");
        }
        return true;
    }
}
