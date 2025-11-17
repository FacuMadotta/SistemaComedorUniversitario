package ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions;

public class NotEvaluatorException extends RuntimeException {
    public NotEvaluatorException(String message) {
        super("No se encontró un evaluador: " + message);
    }
}
