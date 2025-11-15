package ar.uba.fi.ingsoft1.product_example.common.exception;

public class IngredientUsedInMenuException extends RuntimeException {
    public IngredientUsedInMenuException(Long id, long menuCount) {
        super("No se puede eliminar el ingrediente con id " + id + ". Está siendo usado en " + menuCount + " menú(s). Primero elimínalo de los menús.");
    }
}
