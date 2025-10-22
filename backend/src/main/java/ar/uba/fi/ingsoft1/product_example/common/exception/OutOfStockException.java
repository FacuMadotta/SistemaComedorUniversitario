package ar.uba.fi.ingsoft1.product_example.common.exception;

public class OutOfStockException extends RuntimeException {
    public OutOfStockException(Long id) {
        super("Ingredient not stock: " + id);
    }
}
