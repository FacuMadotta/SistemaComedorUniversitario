package ar.uba.fi.ingsoft1.product_example.common.exception;

public class IngredientUsedInMenuException extends RuntimeException {
    public IngredientUsedInMenuException(Long id, int menuCount) {
        super("Cannot delete ingredient with id " + id + ". It is being used in " + menuCount + " menu(s). Remove it from menus first.");
    }
}
