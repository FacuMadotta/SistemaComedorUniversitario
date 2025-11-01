package ar.uba.fi.ingsoft1.product_example.promotions.enums;

import ar.uba.fi.ingsoft1.product_example.promotions.InvalidConditionTypeException;

public enum ConditionTypes {
    MINIMUM_QUANTITY("MINIMUM_QUANTITY"), //Cantidad mínima en unidades de un producto
    MINIMUM_AMOUNT("MINIMUM_AMOUNT"), //Cantidad mínima en dinero
    SPECIFIC_DAY("SPECIFIC_DAY"),
    PRODUCT("PRODUCT"), // Promociones del estilo 3x2, 2x1
    CATEGORY_COUNT("CATEGORY_COUNT");

    private final String value;

    ConditionTypes(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static ConditionTypes fromValue(String value) {
        for (ConditionTypes type : ConditionTypes.values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new InvalidConditionTypeException(value);
    }
}
