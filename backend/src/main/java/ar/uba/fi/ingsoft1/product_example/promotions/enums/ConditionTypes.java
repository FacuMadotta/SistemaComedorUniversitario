package ar.uba.fi.ingsoft1.product_example.promotions.enums;

import ar.uba.fi.ingsoft1.product_example.promotions.exceptions.InvalidConditionTypeException;

public enum ConditionTypes {
    MINIMUM_QUANTITY("MINIMUM_QUANTITY"), //Cantidad mínima en unidades de un producto
    MINIMUM_AMOUNT("MINIMUM_AMOUNT"), //Cantidad mínima en dinero
    SPECIFIC_DAY("SPECIFIC_DAY"),
    CATEGORY_COUNT("CATEGORY_COUNT"),
    FIUBA_MAIL("FIUBA_MAIL"),
    AFTER_HOURS("AFTER_HOURS");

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
