package ar.uba.fi.ingsoft1.product_example.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class OutOfStockException extends RuntimeException {
    public OutOfStockException(Long id) {
        super("Ingrediente sin stock: " + id);
    }
}
