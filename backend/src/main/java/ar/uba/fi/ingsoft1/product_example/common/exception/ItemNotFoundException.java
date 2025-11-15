package ar.uba.fi.ingsoft1.product_example.common.exception;

public class ItemNotFoundException extends Exception {
    public ItemNotFoundException(String entity, String id) {
        super(String.format("No se pudo encontrar %s con id %s", entity, id));
    }
}
