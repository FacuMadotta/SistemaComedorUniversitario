package ar.uba.fi.ingsoft1.product_example.promotions.enums;

import java.util.Arrays;

import ar.uba.fi.ingsoft1.product_example.promotions.InvalidBenefitTypeException;

public enum BenefitType {
    PERCENTAGE_DISCOUNT("PERCENTAGE_DISCOUNT"),
    FIXED_AMOUNT_DISCOUNT("FIXED_AMOUNT_DISCOUNT"),
    BUY_X_GET_Y_FREE("BUY_X_GET_Y_FREE"), // Comprar algo y obtener otra cosa gratis
    GET_MORE_PAY_LESS("GET_MORE_PAY_LESS"); // Obtener más y pagar menos (3x2, 2x1, etc.)

    private final String value;

    BenefitType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static BenefitType fromValue(String value) {
        return Arrays.stream(values())
                .filter(bt -> bt.value.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new InvalidBenefitTypeException("BenefitType inválido: " + value));
    }
}
