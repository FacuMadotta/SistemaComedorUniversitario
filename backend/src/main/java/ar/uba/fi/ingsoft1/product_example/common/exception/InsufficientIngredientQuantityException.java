package ar.uba.fi.ingsoft1.product_example.common.exception;

public class InsufficientIngredientQuantityException extends RuntimeException {
    public InsufficientIngredientQuantityException(String ingredientName, Long available, Long required) {
        super(String.format("No hay suficiente cantidad del ingrediente '%s'. Disponible: %d, Requerido: %d", 
            ingredientName, available, required));
    }
}
