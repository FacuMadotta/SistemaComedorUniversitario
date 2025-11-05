package ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions;

public class NotTargetProductException extends IllegalArgumentException {
    public NotTargetProductException(String message) {
        super("Invalid Target product in benefit: " + message);
    }
    
}
