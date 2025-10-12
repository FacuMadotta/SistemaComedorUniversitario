package ar.uba.fi.ingsoft1.product_example.common.exception;

public class IngredientAlreadyAssociatedException extends RuntimeException {
    public IngredientAlreadyAssociatedException(Long ingredientId, Long menuId) {
        super("No relationship found between ingredient " + ingredientId + " and menu " + menuId);
    }
}
    