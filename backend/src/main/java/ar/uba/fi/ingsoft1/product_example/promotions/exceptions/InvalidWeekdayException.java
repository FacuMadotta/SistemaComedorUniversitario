package ar.uba.fi.ingsoft1.product_example.promotions.exceptions;

public class InvalidWeekdayException extends RuntimeException {
    public InvalidWeekdayException(Integer value) {
        super("Día de la semana inválido: " + value);
    }
}
