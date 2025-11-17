package ar.uba.fi.ingsoft1.product_example.common.exception;

public class IngredientAlreadyAssociatedException extends RuntimeException {
    public IngredientAlreadyAssociatedException(Long ingredientId, Long menuId) {
        super("No se encontró relación entre el ingrediente " + ingredientId + " y el menú " + menuId);
    }
}
    