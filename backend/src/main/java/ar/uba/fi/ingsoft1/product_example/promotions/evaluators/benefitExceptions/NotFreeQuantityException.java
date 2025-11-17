package ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions;

public class NotFreeQuantityException extends IllegalArgumentException {
    public NotFreeQuantityException(String message) {
        super("Cantidad gratuita inválida en beneficio: " + message);
    }
}
