package ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions;

public class NotWeekdayException extends IllegalArgumentException {
    public NotWeekdayException(String message) {
        super(message);
    }
 
}
