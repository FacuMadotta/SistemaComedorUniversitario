package ar.uba.fi.ingsoft1.product_example.promotions.exceptions;

public class InvalidOperatorException extends RuntimeException {
    public InvalidOperatorException(String value) {
        super("Operador inválido: " + value);
    }
}
