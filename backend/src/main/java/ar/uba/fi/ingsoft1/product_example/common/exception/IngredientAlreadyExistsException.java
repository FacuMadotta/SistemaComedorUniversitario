package ar.uba.fi.ingsoft1.product_example.common.exception;

public class IngredientAlreadyExistsException extends RuntimeException {
    public IngredientAlreadyExistsException(String name) {
        super("El ingrediente ya existe: " + name);
    }
    
}
