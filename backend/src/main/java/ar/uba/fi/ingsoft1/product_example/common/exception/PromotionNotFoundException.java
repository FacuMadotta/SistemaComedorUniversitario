package ar.uba.fi.ingsoft1.product_example.common.exception;

public class PromotionNotFoundException extends RuntimeException {
    public PromotionNotFoundException(Long id) {
        super("Promoción no encontrada: " + id);
    }
}
