package com.schwarz097.kezoumod.calculation;

import com.schwarz097.kezoumod.model.*;
import java.time.LocalDate;

public class Casting {

    private static int remainder(int number, int divisor) {
        int result = number % divisor;
        return result == 0 ? divisor : result;
    }

    private static int getYearOrder(int year) {
        return Math.floorMod(year - 4, 12) + 1;
    }

    private static int getHourOrder(int hour) {
        if (hour < 0 || hour > 23) {
            throw new IllegalArgumentException("Invalid hour");
        }

        return ((hour + 1) / 2) % 12 + 1;
    }

    public static Divination congenitalCasting(
            int year, int month, int day, int hour) {

        LocalDate.of(year, month, day);

        return congenitalCastingByOrder(
                getYearOrder(year),
                month,
                day,
                getHourOrder(hour)
        );
    }

    public static Divination congenitalCastingByOrder(
            int yearOrder, int month, int day, int hourOrder) {

        if (yearOrder < 1 || yearOrder > 12
                || month < 1 || month > 12
                || day < 1 || day > 31
                || hourOrder < 1 || hourOrder > 12) {
            throw new IllegalArgumentException("Invalid casting time");
        }

        int upperSum = yearOrder + month + day;
        int total = upperSum + hourOrder;

        CongenitalTrigram upper =
                CongenitalTrigram.fromOrder(remainder(upperSum, 8));

        CongenitalTrigram lower =
                CongenitalTrigram.fromOrder(remainder(total, 8));

        int movingLine = remainder(total, 6);

        return new Divination(
                new Hex(upper, lower),
                movingLine
        );
    }

    public static Divination acquiredCasting(
            CongenitalTrigram upper,
            CongenitalTrigram lower,
            int hour) {

        return acquiredCastingByOrder(
                upper,
                lower,
                getHourOrder(hour)
        );
    }

    public static Divination acquiredCastingByOrder(
            CongenitalTrigram upper,
            CongenitalTrigram lower,
            int hourOrder) {

        if (hourOrder < 1 || hourOrder > 12) {
            throw new IllegalArgumentException("Invalid hour order");
        }

        int total = upper.getOrder()
                + lower.getOrder()
                + hourOrder;

        int movingLine = remainder(total, 6);

        return new Divination(
                new Hex(upper, lower),
                movingLine
        );
    }
}
