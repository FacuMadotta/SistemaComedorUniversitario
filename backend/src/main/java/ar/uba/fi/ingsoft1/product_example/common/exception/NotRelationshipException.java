package ar.uba.fi.ingsoft1.product_example.common.exception;

public class NotRelationshipException extends RuntimeException {
    public NotRelationshipException(Long ingredientId, Long menuId) {
        super("No se encontró relación entre el ingrediente " + ingredientId + " y el menú " + menuId);
    }
}
