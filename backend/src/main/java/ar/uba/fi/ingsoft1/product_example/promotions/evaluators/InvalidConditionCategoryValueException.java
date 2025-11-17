package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

public class InvalidConditionCategoryValueException extends IllegalArgumentException {
    public InvalidConditionCategoryValueException(String value) {
        super("Valor de condición de categoría inválido: " + value);
    }
}
