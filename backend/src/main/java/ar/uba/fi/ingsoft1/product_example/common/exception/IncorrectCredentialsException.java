package ar.uba.fi.ingsoft1.product_example.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class IncorrectCredentialsException extends ResponseStatusException {
    public IncorrectCredentialsException() {
        super(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos");
    }
}
