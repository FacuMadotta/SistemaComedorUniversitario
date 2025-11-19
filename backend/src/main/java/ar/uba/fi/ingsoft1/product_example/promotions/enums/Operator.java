package ar.uba.fi.ingsoft1.product_example.promotions.enums;

import java.util.Optional;
import java.util.Arrays;
import ar.uba.fi.ingsoft1.product_example.promotions.exceptions.InvalidOperatorException;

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

    public boolean evaluate(int left, Integer right) {
        return evaluate(Integer.valueOf(left), right);
    }

    public boolean evaluate(double left, Double right) {
        return evaluate(Double.valueOf(left), right);
    }

    public <T> boolean evaluate(T left, T right) {
        if (left == null || right == null) return false;

        if (left instanceof Comparable && left.getClass().isInstance(right)) {
            @SuppressWarnings("unchecked")
            Comparable<T> cleft = (Comparable<T>) left;
            int cmp = cleft.compareTo(right);
            return switch (this) {
                case EQUALS -> cmp == 0;
                case GREATER_THAN -> cmp > 0;
                case GREATER_OR_EQUAL -> cmp >= 0;
                case LESS_THAN -> cmp < 0;
                case LESS_OR_EQUAL -> cmp <= 0;
                default -> false;
            };
        }

        // Fallback: only EQUALS is supported for non-comparable types
        return this == EQUALS && left.equals(right);
    }
}
