package ar.uba.fi.ingsoft1.product_example.promotions;

public class InvalidBenefitTypeException extends IllegalArgumentException {
    public InvalidBenefitTypeException(String value) {
        super("Invalid benefit type: " + value);
    }
}
