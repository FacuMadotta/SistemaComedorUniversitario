package ar.uba.fi.ingsoft1.product_example.promotions.exceptions;

public class InvalidConditionTypeException extends RuntimeException {
    public InvalidConditionTypeException(String value) {
        super("Tipo de condición inválido: " + value);
    }
}
