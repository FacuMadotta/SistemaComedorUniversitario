package ar.uba.fi.ingsoft1.product_example.promotions.enums;

import java.util.Optional;
import java.util.Arrays;
import ar.uba.fi.ingsoft1.product_example.promotions.InvalidOperatorException;

public enum Operator {
    EQUALS("="),
    GREATER_THAN(">"),
    GREATER_OR_EQUAL(">="),
    LESS_THAN("<"),
    LESS_OR_EQUAL("<="),
    IN("IN");

    private final String symbol;

    Operator(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }

    public static Operator fromValue(String value) {
        Optional<Operator> operator = Arrays.stream(values())
                .filter(op -> op.getSymbol().equals(value))
                .findFirst();
        if (operator.isPresent()) {
            return operator.get();
        }
        throw new InvalidOperatorException(value);
    }
}
