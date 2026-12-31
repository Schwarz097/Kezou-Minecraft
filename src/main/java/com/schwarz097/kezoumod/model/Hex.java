package com.schwarz097.kezoumod.model;

public class Hex {
    private final CongenitalTrigram upper;
    private final CongenitalTrigram lower;
    private static final int[][] ORDERS = {
            {1, 10, 13, 25, 44, 6, 33, 12},
            {43, 58, 49, 17, 28, 47, 31, 45},
            {14, 38, 30, 21, 50, 64, 56, 35},
            {34, 54, 55, 51, 32, 40, 62, 16},
            {9, 61, 37, 42, 57, 59, 53, 20},
            {5, 60, 63, 3, 48, 29, 39, 8},
            {26, 41, 22, 27, 18, 4, 52, 23},
            {11, 19, 36, 24, 46, 7, 15, 2}
    };

    public Hex(CongenitalTrigram upper, CongenitalTrigram lower) {
        this.upper = upper;
        this.lower = lower;
    }

    public int getOrder() {
        return ORDERS[upper.getOrder() - 1][lower.getOrder() - 1];
    }

    public CongenitalTrigram getUpper() {
        return upper;
    }

    public CongenitalTrigram getLower() {
        return lower;
    }

    public YinYang getLine(int position) {
        if (position < 1 || position > 6) {
            throw new IllegalArgumentException("Invalid position");
        }
        if (position <= 3) {
            return lower.getLine(position - 1);
        }
        return upper.getLine(position - 4);
    }

    public Hex getMutualHex() {
        YinYang[] upperLines = {
                getLine(3),
                getLine(4),
                getLine(5)
        };
        YinYang[] lowerLines = {
                getLine(2),
                getLine(3),
                getLine(4)
        };
        return new Hex(
                CongenitalTrigram.fromLines(upperLines),
                CongenitalTrigram.fromLines(lowerLines)
        );
    }

    public Hex getChangedHex(int position) {
        if (position < 1 || position > 6) {
            throw new IllegalArgumentException("Invalid position");
        }
        YinYang[] lines = new YinYang[6];
        for (int i = 0; i < 6; i++) {
            lines[i] = getLine(i + 1);
        }
        lines[position - 1] =
                lines[position - 1] == YinYang.YANG
                        ? YinYang.YIN
                        : YinYang.YANG;
        YinYang[] lowerLines = {
                lines[0], lines[1], lines[2]
        };
        YinYang[] upperLines = {
                lines[3], lines[4], lines[5]
        };
        return new Hex(
                CongenitalTrigram.fromLines(upperLines),
                CongenitalTrigram.fromLines(lowerLines)
        );
    }
}
