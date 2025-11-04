package ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions;

public class NotEvaluatorException extends IllegalArgumentException {
    public NotEvaluatorException(String message) {
        super("Invalid benefit type: " + message);
    }
}