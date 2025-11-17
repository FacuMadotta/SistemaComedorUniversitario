package ar.uba.fi.ingsoft1.product_example.common.exception;

public class IngredientNotFoundException extends RuntimeException {
    public IngredientNotFoundException(Long id) {
        super("Ingrediente no encontrado: " + id);
    }
}
