package ar.uba.fi.ingsoft1.product_example.promotions.enums;

import ar.uba.fi.ingsoft1.product_example.promotions.InvalidConditionTypeException;

public enum ConditionTypes {
    MINIMUM_QUANTITY("MINIMUM_QUANTITY"),
    MINIMUM_AMOUNT("MINIMUM_AMOUNT"),
    SPECIFIC_DAY("SPECIFIC_DAY"),
    PRODUCT("PRODUCT"),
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
