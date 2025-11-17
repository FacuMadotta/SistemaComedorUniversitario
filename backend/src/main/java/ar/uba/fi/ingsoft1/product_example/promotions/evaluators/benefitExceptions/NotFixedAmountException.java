package ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions;

public class NotFixedAmountException extends IllegalArgumentException {
    public NotFixedAmountException(String message) {
        super("Beneficio de monto fijo inválido: " + message);
    }
}
