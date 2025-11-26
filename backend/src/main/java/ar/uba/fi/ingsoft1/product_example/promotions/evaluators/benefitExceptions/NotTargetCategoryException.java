package ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions;

public class NotTargetCategoryException extends IllegalArgumentException {
    public NotTargetCategoryException(String message) {
        super("Categoría objetivo inválida en el beneficio : " + message);
    }
}
