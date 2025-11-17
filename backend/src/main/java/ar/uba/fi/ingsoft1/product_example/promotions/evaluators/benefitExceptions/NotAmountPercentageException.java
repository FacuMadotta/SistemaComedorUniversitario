package ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions;

public class NotAmountPercentageException extends IllegalArgumentException{
    public NotAmountPercentageException(String message) {
        super("Beneficio de porcentaje de monto inválido: " + message);
    }
}
