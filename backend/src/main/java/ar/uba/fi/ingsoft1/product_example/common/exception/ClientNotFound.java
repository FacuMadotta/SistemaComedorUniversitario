package ar.uba.fi.ingsoft1.product_example.common.exception;

public class ClientNotFound extends RuntimeException {
    public ClientNotFound(Long id) {
        super("Client not found: " + id);
    }
}
