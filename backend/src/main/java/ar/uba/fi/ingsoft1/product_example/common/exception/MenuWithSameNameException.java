package ar.uba.fi.ingsoft1.product_example.common.exception;

public class MenuWithSameNameException extends RuntimeException {
    public MenuWithSameNameException(String name) {
        super("El menu: " + name + " ya existe.");
    }
}