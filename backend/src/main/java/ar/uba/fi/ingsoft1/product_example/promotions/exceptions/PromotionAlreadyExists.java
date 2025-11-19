package ar.uba.fi.ingsoft1.product_example.promotions.exceptions;

public class PromotionAlreadyExists extends IllegalArgumentException {
    public PromotionAlreadyExists(String message) {
        super("La promoción ya existe: " + message);
    }
}