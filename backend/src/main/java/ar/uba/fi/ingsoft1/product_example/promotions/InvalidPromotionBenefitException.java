package ar.uba.fi.ingsoft1.product_example.promotions;

public class InvalidPromotionBenefitException extends IllegalArgumentException {
    public InvalidPromotionBenefitException(String message) {
        super(message);
    }
    
}
