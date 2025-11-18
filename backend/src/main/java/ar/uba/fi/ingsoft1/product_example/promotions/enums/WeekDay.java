package ar.uba.fi.ingsoft1.product_example.promotions.enums;

import ar.uba.fi.ingsoft1.product_example.promotions.exceptions.InvalidWeekdayException;

public enum WeekDay {
    MONDAY(1),
    TUESDAY(2),
    WEDNESDAY(3),
    THURSDAY(4),
    FRIDAY(5),
    SATURDAY(6),
    SUNDAY(7);

    private final int dayNumber;

    WeekDay(int dayNumber) {
        this.dayNumber = dayNumber;
    }

    public int getDayNumber() {
        return dayNumber;
    }

    public static WeekDay fromValue(int value) {
        for (WeekDay day : values()) {
            if (day.getDayNumber() == value) {
                return day;
            }
        }
        throw new InvalidWeekdayException(value);
    }
    
}
