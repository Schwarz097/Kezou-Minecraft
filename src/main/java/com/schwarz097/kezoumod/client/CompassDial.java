package com.schwarz097.kezoumod.client;

import com.schwarz097.kezoumod.model.CongenitalTrigram;
import com.schwarz097.kezoumod.model.YinYang;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.Locale;

import static com.schwarz097.kezoumod.model.CongenitalTrigram.*;

public class CompassDial {
    private static final int GOLD = 0xFFCEAE71;
    private static final int DARK_GOLD = 0xFF806234;

    private static final CongenitalTrigram[] UPPER_ORDER = {
            QIAN, DUI, LI, ZHEN, XUN, KAN, GEN, KUN
    };
    private static final CongenitalTrigram[] ACQUIRED_ORDER = {
            KAN, GEN, ZHEN, XUN, LI, KUN, DUI, QIAN
    };
    private static final CongenitalTrigram[] HEAVEN_ORDER = {
            KUN, ZHEN, LI, DUI, QIAN, XUN, KAN, GEN
    };

    private final Ring outer = new Ring(UPPER_ORDER);
    private final Ring inner = new Ring(ACQUIRED_ORDER);

    private int cx, cy, radius, middle, hole;
    private boolean outerEditable, innerEditable, heavenly;
    private Ring dragging;
    private double lastMouseAngle;

    public void layout(int cx, int cy, int radius) {
        this.cx = cx;
        this.cy = cy;
        this.radius = radius;
        this.middle = Math.round(radius * 0.69f);
        this.hole = Math.round(radius * 0.35f);
    }

    public void setHeavenly(boolean heavenly) {
        if (this.heavenly == heavenly) return;
        this.heavenly = heavenly;
        dragging = null;
        outer.setOrder(heavenly ? HEAVEN_ORDER : UPPER_ORDER);
        inner.setOrder(heavenly ? HEAVEN_ORDER : ACQUIRED_ORDER);
    }

    public void setEditable(boolean outerEditable, boolean innerEditable) {
        this.outerEditable = outerEditable;
        this.innerEditable = innerEditable;
        if (dragging != null) {
            dragging.snap();
            dragging = null;
        }
    }

    public CongenitalTrigram getUpper() {
        return outer.selected();
    }

    public CongenitalTrigram getLower() {
        return inner.selected();
    }

    public void setUpper(CongenitalTrigram value, boolean spin) {
        outer.select(value, spin, 1);
    }

    public void setLower(CongenitalTrigram value, boolean spin) {
        inner.select(value, spin, -1);
    }

    public boolean isAnimating() {
        outer.update();
        inner.update();
        return outer.animating || inner.animating;
    }

    public boolean mouseClicked(double x, double y, int button) {
        if (button != 0) return false;
        Ring ring = ringAt(x, y);
        if (ring == null) return false;
        ring.update();
        ring.animating = false;
        dragging = ring;
        lastMouseAngle = mouseAngle(x, y);
        return true;
    }

    public boolean mouseDragged(double x, double y, int button) {
        if (button != 0 || dragging == null) return false;
        if (Math.hypot(x - cx, y - cy) < 5) return true;
        double current = mouseAngle(x, y);
        dragging.angle += wrap(current - lastMouseAngle);
        lastMouseAngle = current;
        return true;
    }

    public boolean mouseReleased(int button) {
        if (button != 0 || dragging == null) return false;
        dragging.snap();
        dragging = null;
        return true;
    }

    public boolean mouseScrolled(double x, double y, double amount) {
        Ring ring = ringAt(x, y);
        if (ring == null || amount == 0 || dragging != null) return false;
        ring.step(amount > 0 ? 1 : -1);
        return true;
    }

    private Ring ringAt(double x, double y) {
        double distance = Math.hypot(x - cx, y - cy);
        if (distance <= radius && distance >= middle)
            return outerEditable ? outer : null;
        if (distance < middle && distance >= hole)
            return innerEditable ? inner : null;
        return null;
    }

    private double mouseAngle(double x, double y) {
        return Math.toDegrees(Math.atan2(x - cx, cy - y));
    }

    public void render(GuiGraphics g, Font font) {
        outer.update();
        inner.update();
        int outside = heavenly ? 0xFF20372F : 0xFF502A23;
        int inside = heavenly ? 0xFF49685A : 0xFF30271E;

        g.drawManaged(() -> {
            circle(g, radius + 2, GOLD);
            circle(g, radius, outside);
            circle(g, middle + 1, DARK_GOLD);
            circle(g, middle - 1, inside);
            circle(g, hole + 1, GOLD);
            circle(g, hole - 1, 0xFF181816);

            spokes(g, outer, middle + 1, radius - 1);
            spokes(g, inner, hole + 2, middle - 1);

            for (int i = 0; i < 32; i++) {
                double a = i * 11.25;
                line(g, px(hole - 4, a), py(hole - 4, a),
                        px(hole - 2, a), py(hole - 2, a), DARK_GOLD);
            }

            int markerY = cy - radius - 7;
            for (int i = 0; i < 5; i++) {
                g.fill(cx - 4 + i, markerY + i,
                        cx + 5 - i, markerY + i + 1, GOLD);
            }

            int needle = Math.max(3, hole - 8);
            for (int i = 0; i < needle; i++) {
                int half = Math.max(1, i * 4 / needle);
                g.fill(cx - half, cy - needle + i,
                        cx + half + 1, cy - needle + i + 1, GOLD);
                g.fill(cx - half, cy + needle - i - 1,
                        cx + half + 1, cy + needle - i, DARK_GOLD);
            }
            g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFF171715);
        });

        labels(g, font, outer, (radius + middle) / 2);
        labels(g, font, inner, (middle + hole) / 2);
    }

    private void labels(GuiGraphics g, Font font, Ring ring, int r) {
        for (int i = 0; i < 8; i++) {
            double a = ring.angle + i * 45;
            int x = px(r, a), y = py(r, a);
            CongenitalTrigram trigram = ring.order[i];
            int color = i == ring.selectedIndex() ? 0xFFFFDEA0 : GOLD;
            boolean compact = radius < 65;
            String name = Component.translatable("gui.kezoumod.trigram."
                    + trigram.name().toLowerCase(Locale.ROOT)).getString();
            g.drawString(font, name,
                    x - font.width(name) / 2,
                    y - (compact ? 4 : 9), color, false);
            if (!compact) {
                for (int j = 0; j < 3; j++) {
                    int ly = y + 2 + j * 2;
                    if (trigram.getLine(2 - j) == YinYang.YANG) {
                        g.fill(x - 6, ly, x + 6, ly + 1, color);
                    } else {
                        g.fill(x - 6, ly, x - 1, ly + 1, color);
                        g.fill(x + 1, ly, x + 6, ly + 1, color);
                    }
                }
            }
        }
    }

    private void spokes(GuiGraphics g, Ring ring, int start, int end) {
        for (int i = 0; i < 8; i++) {
            double a = ring.angle + i * 45 + 22.5;
            line(g, px(start, a), py(start, a), px(end, a), py(end, a), DARK_GOLD);
        }
    }

    private void circle(GuiGraphics g, int r, int color) {
        for (int y = -r; y <= r; y++) {
            int x = (int)Math.sqrt(r * r - y * y);
            g.fill(cx - x, cy + y, cx + x + 1, cy + y + 1, color);
        }
    }

    private void line(GuiGraphics g, int x, int y, int x2, int y2, int color) {
        int dx = x2 - x, dy = y2 - y;
        int steps = Math.max(1, Math.max(Math.abs(dx), Math.abs(dy)));
        for (int i = 0; i <= steps; i++) {
            int sx = x + Math.round((float)dx * i / steps);
            int sy = y + Math.round((float)dy * i / steps);
            g.fill(sx, sy, sx + 1, sy + 1, color);
        }
    }

    private int px(int r, double a) {
        return cx + (int)Math.round(r * Math.sin(Math.toRadians(a)));
    }

    private int py(int r, double a) {
        return cy - (int)Math.round(r * Math.cos(Math.toRadians(a)));
    }

    private static double wrap(double angle) {
        return ((angle + 180) % 360 + 360) % 360 - 180;
    }

    private static class Ring {
        private CongenitalTrigram[] order;
        private double angle, start, target;
        private long started, duration;
        private boolean animating;

        Ring(CongenitalTrigram[] order) {
            this.order = order;
        }

        void setOrder(CongenitalTrigram[] order) {
            update();
            CongenitalTrigram value = selected();
            this.order = order;
            select(value, false, 1);
        }

        int selectedIndex() {
            return Math.floorMod((int)Math.round(-angle / 45), 8);
        }

        CongenitalTrigram selected() {
            return order[selectedIndex()];
        }

        void select(CongenitalTrigram value, boolean spin, int direction) {
            update();
            for (int i = 0; i < order.length; i++) {
                if (order[i] != value) continue;
                if (!spin) {
                    angle = -i * 45;
                    animating = false;
                    return;
                }
                double delta = wrap(-i * 45 - angle);
                if (direction > 0 && delta < 0) delta += 360;
                if (direction < 0 && delta > 0) delta -= 360;
                moveTo(angle + delta + direction * 360, 920);
                return;
            }
        }

        void snap() {
            update();
            moveTo(Math.round(angle / 45) * 45, 150);
        }

        void step(int direction) {
            update();
            double base = animating ? target : Math.round(angle / 45) * 45;
            moveTo(base - direction * 45, 150);
        }

        void moveTo(double destination, long milliseconds) {
            start = angle;
            target = destination;
            duration = milliseconds * 1_000_000L;
            started = System.nanoTime();
            animating = true;
        }

        void update() {
            if (!animating) return;
            double t = Math.min(1.0, (double)(System.nanoTime() - started) / duration);
            double eased = 1 - Math.pow(1 - t, 3);
            angle = start + (target - start) * eased;
            if (t >= 1) {
                angle = wrap(target);
                animating = false;
            }
        }
    }
}
