package ar.uba.fi.ingsoft1.product_example.promotions.enums;

import java.util.Arrays;

import ar.uba.fi.ingsoft1.product_example.promotions.exceptions.InvalidBenefitTypeException;

public enum BenefitType {
    PERCENTAGE_DISCOUNT("PERCENTAGE_DISCOUNT"),
    FIXED_AMOUNT_DISCOUNT("FIXED_AMOUNT_DISCOUNT"),
    PRODUCT_DISCOUNT("PRODUCT_DISCOUNT"), // Descuento porcentual a un producto específico
    BUY_X_GET_Y_FREE("BUY_X_GET_Y_FREE"), // Comprar un producto y obtener otro o el mismo gratis
    FREE_CATEGORY_ITEM("FREE_CATEGORY_ITEM"); // Obtener un ítem gratis de una categoría específica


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
