package ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions;

public class NotTargetProductException extends IllegalArgumentException {
    public NotTargetProductException(String message) {
        super("Producto objetivo inválido en el beneficio: " + message);
    }
    
}
