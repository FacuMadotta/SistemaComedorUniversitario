package ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions;

public class NotProductPercentageException extends IllegalArgumentException {
    public NotProductPercentageException(String message) {
        super("Invalid Product percentage benefit: " + message);
    }
}
