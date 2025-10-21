package ar.uba.fi.ingsoft1.product_example.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class OrderNotFound extends RuntimeException {
    public OrderNotFound(Long id) {
        super("No se encontró el pedido con ID " + id);
    }
}
