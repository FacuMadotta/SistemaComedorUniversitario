package ar.uba.fi.ingsoft1.product_example.common.exception;

public class NotRelationshipException extends RuntimeException {
    public NotRelationshipException(Long ingredientId, Long menuId) {
        super("No relationship found between ingredient " + ingredientId + " and menu " + menuId);
    }
}
