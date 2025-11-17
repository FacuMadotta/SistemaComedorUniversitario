package ar.uba.fi.ingsoft1.product_example.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ClientNotFound extends RuntimeException {
    public ClientNotFound(Long id) {
        super("Cliente no encontrado: " + id);
    }
}
