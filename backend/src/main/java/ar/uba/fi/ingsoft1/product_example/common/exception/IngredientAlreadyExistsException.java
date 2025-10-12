package ar.uba.fi.ingsoft1.product_example.common.exception;

public class IngredientAlreadyExistsException extends RuntimeException {
    public IngredientAlreadyExistsException(String name) {
        super("Ingredient already exists: " + name);
    }
    
}
