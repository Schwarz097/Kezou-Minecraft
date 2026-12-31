package com.schwarz097.kezoumod.calculation;

public record GameCalendar(
        long year,
        int yearOrder,
        int month,
        int day,
        int hourOrder
) {
    private static final int TICKS_PER_DAY = 24000;
    private static final int DAYS_PER_YEAR = 365;

    private static final int[] MONTH_DAYS = {
            31, 28, 31, 30, 31, 30,
            31, 31, 30, 31, 30, 31
    };

    private static final String[] STEMS = {
            "甲", "乙", "丙", "丁", "戊",
            "己", "庚", "辛", "壬", "癸"
    };

    private static final String[] BRANCHES = {
            "子", "丑", "寅", "卯", "辰", "巳",
            "午", "未", "申", "酉", "戌", "亥"
    };

    public static GameCalendar fromDayTime(long dayTime) {

        long dayIndex = dayTime / TICKS_PER_DAY;
        long tickOfDay = dayTime % TICKS_PER_DAY;

        long year = dayIndex / DAYS_PER_YEAR + 1;
        int yearOrder = (int) ((year - 1) % 12) + 1;

        int dayOfYear = (int) (dayIndex % DAYS_PER_YEAR);
        int month = 1;

        while (dayOfYear >= MONTH_DAYS[month - 1]) {
            dayOfYear -= MONTH_DAYS[month - 1];
            month++;
        }

        int day = dayOfYear + 1;
        int hourOrder =
                (int) ((tickOfDay + 7000) % 24000 / 2000) + 1;

        return new GameCalendar(
                year, yearOrder, month, day, hourOrder
        );
    }

    public String getYearName() {
        int stem = (int) ((year - 1) % 10);
        int branch = yearOrder - 1;

        return STEMS[stem] + BRANCHES[branch];
    }

    public String getHourName() {
        return BRANCHES[hourOrder - 1];
    }
}
