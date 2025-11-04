package ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions;

public class NotEvaluatorException extends RuntimeException {
    public NotEvaluatorException(String message) {
        super("No evaluator found: " + message);
    }
}
