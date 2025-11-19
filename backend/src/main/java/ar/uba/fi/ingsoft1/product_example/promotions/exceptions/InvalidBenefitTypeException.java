package ar.uba.fi.ingsoft1.product_example.promotions.exceptions;

public class InvalidBenefitTypeException extends RuntimeException {
    public InvalidBenefitTypeException(String value) {
        super("Tipo de beneficio inválido: " + value);
    }
}
