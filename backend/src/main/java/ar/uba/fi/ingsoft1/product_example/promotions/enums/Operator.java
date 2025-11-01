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

    // Evaluate for integer comparisons (quantities)
    public boolean evaluate(int left, Integer right) {
        if (right == null) return false;
        return switch (this) {
            case EQUALS -> left == right;
            case GREATER_THAN -> left > right;
            case GREATER_OR_EQUAL -> left >= right;
            case LESS_THAN -> left < right;
            case LESS_OR_EQUAL -> left <= right;
            default -> false;
        };
    }

    public boolean evaluate(double left, Double right) {
        if (right == null) return false;
        return switch (this) {
            case EQUALS -> Double.compare(left, right) == 0;
            case GREATER_THAN -> left > right;
            case GREATER_OR_EQUAL -> left >= right;
            case LESS_THAN -> left < right;
            case LESS_OR_EQUAL -> left <= right;
            default -> false;
        };
    }

    // Evaluate para enums y objetos en general
    public <T> boolean evaluate(T left, T right) {
        if (left == null || right == null) return false;
        return switch (this) {
            case EQUALS -> left.equals(right);
            default -> false;
        };
    }
}
