package ar.uba.fi.ingsoft1.product_example.promotions;

public class InvalidConditionTypeException extends RuntimeException {
    public InvalidConditionTypeException(String value) {
        super("Tipo de condición inválido: " + value);
    }
}
