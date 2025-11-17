package ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions;

public class NotProductPercentageException extends IllegalArgumentException {
    public NotProductPercentageException(String message) {
        super("Beneficio de porcentaje de producto inválido: " + message);
    }
}
