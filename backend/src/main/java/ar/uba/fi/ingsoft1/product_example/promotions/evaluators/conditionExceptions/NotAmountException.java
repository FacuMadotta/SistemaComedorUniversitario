package ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions;

public class NotAmountException extends IllegalArgumentException {
    public NotAmountException(String message) {
        super(message);
    }
    
}
