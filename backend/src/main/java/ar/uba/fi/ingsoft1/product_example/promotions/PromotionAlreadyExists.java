package ar.uba.fi.ingsoft1.product_example.promotions;

public class PromotionAlreadyExists extends IllegalArgumentException {
    public PromotionAlreadyExists(String message) {
        super("Promotion already exists: " + message);
    }
}