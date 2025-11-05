package ar.uba.fi.ingsoft1.product_example.promotions;

public class InvalidWeekdayException extends RuntimeException {
    public InvalidWeekdayException(Integer value) {
        super("Invalid week day: " + value);
    }
}
