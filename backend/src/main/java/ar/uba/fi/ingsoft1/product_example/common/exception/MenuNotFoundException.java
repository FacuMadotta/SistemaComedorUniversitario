package ar.uba.fi.ingsoft1.product_example.common.exception;

public class MenuNotFoundException extends RuntimeException {
    public MenuNotFoundException(Long id) {
        super("Menú no encontrado: " + id);
    }
}
