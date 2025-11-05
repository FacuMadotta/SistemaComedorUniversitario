package ar.uba.fi.ingsoft1.product_example.promotions;

public class InvalidConditionTypeException extends RuntimeException {
    public InvalidConditionTypeException(String value) {
        super("Invalid condition type: " + value);
    }
}
