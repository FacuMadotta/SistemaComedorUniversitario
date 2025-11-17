package ar.uba.fi.ingsoft1.product_example.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class EmailNotVerifiedException extends ResponseStatusException {
    public EmailNotVerifiedException() {
        super(HttpStatus.UNAUTHORIZED, "Email no verificado");
    }
}
