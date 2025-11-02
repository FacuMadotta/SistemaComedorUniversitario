package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

public class InvalidConditionCategoryValueException extends IllegalArgumentException {
    public InvalidConditionCategoryValueException(String value) {
        super("Invalid condition category value: " + value + ". Expected comma-separated product ids representing the category.");
    }
}
