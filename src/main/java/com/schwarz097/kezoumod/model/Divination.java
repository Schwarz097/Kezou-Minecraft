package com.schwarz097.kezoumod.model;

public class Divination {

    private final Hex original;
    private final int movingLine;

    public Divination(Hex original, int movingLine) {
        if (movingLine < 1 || movingLine > 6) {
            throw new IllegalArgumentException("Invalid moving line");
        }

        this.original = original;
        this.movingLine = movingLine;
    }

    public Hex getOriginal() {
        return original;
    }

    public int getMovingLine() {
        return movingLine;
    }

    public Hex getMutual() {
        CongenitalTrigram upper = original.getUpper();
        CongenitalTrigram lower = original.getLower();

        if ((upper == CongenitalTrigram.QIAN && lower == CongenitalTrigram.QIAN)
                || (upper == CongenitalTrigram.KUN && lower == CongenitalTrigram.KUN)) {
            return getChanged().getMutualHex();
        }

        return original.getMutualHex();
    }

    public Hex getChanged() {
        return original.getChangedHex(movingLine);
    }

    public CongenitalTrigram getBody() {
        if (movingLine <= 3) {
            return original.getUpper();
        }
        return original.getLower();
    }

    public CongenitalTrigram getUse() {
        if (movingLine <= 3) {
            return original.getLower();
        }
        return original.getUpper();
    }

    public String getRelation() {
        Attribute body = getBody().getAttribute();
        Attribute use = getUse().getAttribute();

        if (body == use) {
            return "体用比和";
        } else if (body.generates(use)) {
            return "体生用";
        } else if (use.generates(body)) {
            return "用生体";
        } else if (body.overcomes(use)) {
            return "体克用";
        } else {
            return "用克体";
        }
    }
}
