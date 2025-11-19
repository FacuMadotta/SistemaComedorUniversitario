package ar.uba.fi.ingsoft1.product_example.config;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.JsonMappingException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.bind.MethodArgumentNotValidException;
import ar.uba.fi.ingsoft1.product_example.common.exception.*;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotEvaluatorException;

import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlersTest {
    private static final String ID_NOT_FOUND_MESSAGE = "No se pudo encontrar %s con id %s";

    @Test
    void handleHttpMessageNotReadable_withInvalidFormatIncludesFieldNameAndType() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        InvalidFormatException ife = InvalidFormatException.from(null, "msg", null, Integer.class);
        ife.prependPath(new JsonMappingException.Reference(null, "age"));

        HttpMessageNotReadableException hmre = new HttpMessageNotReadableException("msg", ife, (org.springframework.http.HttpInputMessage) null);

        WebRequest req = mock(WebRequest.class);
        when(req.getDescription(false)).thenReturn("uri=/test");

        ResponseEntity<Map<String, Object>> resp = handler.handleHttpMessageNotReadable(hmre, req);

        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
        String msg = (String) resp.getBody().get("message");
        assertTrue(msg.contains("'age'"));
        assertTrue(msg.contains("Integer"));
    }

    @Test
    void handleValidationExceptions_buildsMessageFromFieldErrors() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        BeanPropertyBindingResult binding = new BeanPropertyBindingResult(new Object(), "obj");
        binding.addError(new FieldError("obj", "name", "must not be blank"));

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(binding);

        WebRequest req = mock(WebRequest.class);
        when(req.getDescription(false)).thenReturn("uri=/v");

        ResponseEntity<Map<String, Object>> resp = handler.handleValidationExceptions(ex, req);

        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
        String msg = (String) resp.getBody().get("message");
        assertTrue(msg.contains("name: must not be blank"));
    }

    @Test
    void handleAuthenticationException_badCredentialsAndOther() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        WebRequest req = mock(WebRequest.class);
        when(req.getDescription(false)).thenReturn("uri=/auth");

        ResponseEntity<Map<String, Object>> r1 = handler.handleAuthenticationException(new BadCredentialsException("x"), req);
        assertEquals(HttpStatus.UNAUTHORIZED, r1.getStatusCode());
        assertEquals("Credenciales incorrectas.", r1.getBody().get("message"));

        var other = new AuthenticationCredentialsNotFoundException("no auth");
        ResponseEntity<Map<String, Object>> r2 = handler.handleAuthenticationException(other, req);
        assertEquals(HttpStatus.UNAUTHORIZED, r2.getStatusCode());
        assertTrue(((String)r2.getBody().get("message")).contains("Error de autenticación"));
    }

    @Test
    void controllerAndUserAndPromotionMenuHandlers_return_expected_status_and_message() {
        GlobalControllerExceptionHandler ctrl = new GlobalControllerExceptionHandler();

        MethodArgumentNotValidException manv = mock(MethodArgumentNotValidException.class);
        ResponseEntity<String> rMan = ctrl.handleMethodArgumentInvalid(manv);
        assertEquals(HttpStatus.BAD_REQUEST, rMan.getStatusCode());

        ItemNotFoundException inf = new ItemNotFoundException("entity", "42");
        ResponseEntity<String> rNot = ctrl.handleItemNotFound(inf);
        assertEquals(HttpStatus.NOT_FOUND, rNot.getStatusCode());
        assertEquals(String.format(ID_NOT_FOUND_MESSAGE, "entity", "42"), rNot.getBody());

        AccessDeniedException ade = new AccessDeniedException("denied");
        ResponseEntity<String> rAcc = ctrl.handleAccessDenied(ade);
        assertEquals(HttpStatus.FORBIDDEN, rAcc.getStatusCode());

        // GlobalUserExceptionHandler
        GlobalUserExceptionHandler uHandler = new GlobalUserExceptionHandler();
        WebRequest req = mock(WebRequest.class);
        EmailNotVerifiedException env = new EmailNotVerifiedException();
        when(req.getDescription(false)).thenReturn("uri=/auth");
        ResponseEntity<Map<String, Object>> er1 = uHandler.handleAuthenticationExceptions(env, req);
        assertEquals(HttpStatus.UNAUTHORIZED, er1.getStatusCode());
        assertEquals("Email no verificado", er1.getBody().get("message"));

        BadCredentialsException bce = new BadCredentialsException("bad");
        ResponseEntity<Map<String, Object>> er2 = uHandler.handleBadCredentialsException(bce, req);
        assertEquals(HttpStatus.UNAUTHORIZED, er2.getStatusCode());

        GlobalPromotionExceptionHandler pHandler = new GlobalPromotionExceptionHandler();
        PromotionNotFoundException pnf = new PromotionNotFoundException(5L);
        ResponseEntity<Map<String, Object>> rp = pHandler.handlePromotionNotFoundException(pnf, req);
        assertEquals(HttpStatus.NOT_FOUND, rp.getStatusCode());

        NotEvaluatorException ne = new NotEvaluatorException("x");
        ResponseEntity<Map<String, Object>> rne = pHandler.handleConditionEvaluatorExceptions(ne, req);
        assertEquals(HttpStatus.BAD_REQUEST, rne.getStatusCode());

        GlobalMenuExceptionHandler mHandler = new GlobalMenuExceptionHandler();
        MenuNotFoundException mnf = new MenuNotFoundException(3L);
        ResponseEntity<Map<String, Object>> rm = mHandler.handleMenuNotFoundException(mnf, req);
        assertEquals(HttpStatus.NOT_FOUND, rm.getStatusCode());

        OutOfStockException oos = new OutOfStockException(8L);
        ResponseEntity<Map<String, Object>> ro = mHandler.handleOutOfStockException(oos, req);
        assertEquals(HttpStatus.CONFLICT, ro.getStatusCode());
    }
}
