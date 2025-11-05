package ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions;

public class NotAmountPercentageException extends IllegalArgumentException{
    public NotAmountPercentageException(String message) {
        super("Invalid Amount percentage benefit: " + message);
    }
}
