package com.schwarz097.kezoumod.client;

import com.schwarz097.kezoumod.data.CompassState;
import com.schwarz097.kezoumod.model.CongenitalTrigram;
import com.schwarz097.kezoumod.model.Divination;
import com.schwarz097.kezoumod.model.Hex;
import com.schwarz097.kezoumod.model.YinYang;
import com.schwarz097.kezoumod.network.HeavenCastRequest;
import com.schwarz097.kezoumod.registry.ModDataComponents;
import com.schwarz097.kezoumod.registry.ModItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Locale;

public class HeavenCompassScreen extends Screen {
    private static final int GOLD = 0xFFDFCA96;
    private static final int INK = 0xFFC2D2C4;
    private static final int RED = 0xFFD78163;
    private static final int BORDER = 0xFF789D85;
    private static final int PANEL = 0xFF192A24;

    private final CompassDial dial = new CompassDial();
    private final InteractionHand hand;
    private boolean closeOnRightRelease;
    private boolean initialized, waiting, failed;
    private int movingLine = 1;
    private int sentUpper, sentLower, sentLine;
    private long requestedAt;

    private Button changeButton;
    private int left, top, right, bottom, split;
    private int hexX, hexY, hexWidth, lineStep;
    private int readingTop, readingBottom, readingScroll, maxReadingScroll;
    private int displayedHex = -1, displayedLine = -1;
    private boolean sideBySide;

    public HeavenCompassScreen(InteractionHand hand) {
        super(Component.translatable("gui.kezoumod.heaven_title"));
        this.hand = hand;
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(width - 12, 560);
        int panelHeight = Math.min(height - 12, 294);
        left = (width - panelWidth) / 2;
        right = left + panelWidth;
        top = (height - panelHeight) / 2;
        bottom = top + panelHeight;
        split = left + panelWidth * 45 / 100;

        int radius = Math.max(10, Math.min((split - left - 22) / 2, (panelHeight - 46) / 2));
        dial.layout((left + split) / 2, (top + bottom) / 2 + 5, radius);
        dial.setHeavenly(true);

        if (!initialized) {
            CompassState state = state();
            dial.setUpper(state == null ? CongenitalTrigram.QIAN : CongenitalTrigram.fromOrder(state.upper()), false);
            dial.setLower(state == null ? CongenitalTrigram.QIAN : CongenitalTrigram.fromOrder(state.lower()), false);
            movingLine = state == null ? 1 : state.movingLine();
            initialized = true;
        }
        dial.setEditable(!waiting, !waiting);

        int w = right - split - 16;
        changeButton = addRenderableWidget(new JadeButton(split + 8, bottom - 28, w, 20,
                Component.translatable("gui.kezoumod.heaven_confirm"), button -> confirm()));

        sideBySide = w >= 146;
        hexX = sideBySide ? split + 38 : (split + right) / 2;
        hexY = top + 31;
        hexWidth = Math.max(12, Math.min(42, w - 16));
        lineStep = panelHeight >= 200 ? 8 : 6;
        readingBottom = bottom - 43;
    }

    private ItemStack heldCompass() {
        if (minecraft == null || minecraft.player == null) return ItemStack.EMPTY;
        return minecraft.player.getItemInHand(hand);
    }

    private CompassState state() {
        ItemStack stack = heldCompass();
        if (!stack.is(ModItems.HEAVEN_COMPASS.get())) return null;
        return stack.get(ModDataComponents.COMPASS_STATE.get());
    }

    private Divination selected() {
        return new Divination(new Hex(dial.getUpper(), dial.getLower()), movingLine);
    }

    private boolean matches(CompassState state, int upper, int lower, int line) {
        return state != null && state.upper() == upper && state.lower() == lower
                && state.movingLine() == line;
    }

    private boolean applied() {
        return matches(state(), dial.getUpper().getOrder(), dial.getLower().getOrder(), movingLine);
    }

    private void confirm() {
        if (waiting || applied() || dial.isAnimating()
                || !heldCompass().is(ModItems.HEAVEN_COMPASS.get())) return;
        sentUpper = dial.getUpper().getOrder();
        sentLower = dial.getLower().getOrder();
        sentLine = movingLine;
        waiting = true;
        failed = false;
        requestedAt = System.nanoTime();
        dial.setEditable(false, false);
        changeButton.active = false;
        PacketDistributor.sendToServer(new HeavenCastRequest(
                hand == InteractionHand.OFF_HAND, sentUpper, sentLower, sentLine));
    }

    @Override
    public void tick() {
        super.tick();
        if (!heldCompass().is(ModItems.HEAVEN_COMPASS.get())) {
            onClose();
            return;
        }

        if (waiting && (matches(state(), sentUpper, sentLower, sentLine)
                || System.nanoTime() - requestedAt > 5_000_000_000L)) {
            failed = !matches(state(), sentUpper, sentLower, sentLine);
            waiting = false;
            dial.setEditable(true, true);
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0x88000000);
        g.fill(left, top, right, bottom, 0xFF374F42);
        g.fill(left + 2, top + 2, right - 2, bottom - 2, GOLD);
        g.fill(left + 3, top + 3, right - 3, bottom - 3, PANEL);
        g.fill(split, top + 8, split + 1, bottom - 8, BORDER);
        centered(g, getTitle().getString(), (left + split) / 2, top + 10, GOLD);
        dial.render(g, font);

        Divination d = selected();
        Hex hex = d.getOriginal();
        centered(g, tr("hex." + hex.getOrder()), (split + right) / 2, top + 10, GOLD);
        centered(g, tr("heaven_choose_line"), (split + right) / 2, top + 20, INK);

        int half = hexWidth / 2;
        for (int i = 6; i >= 1; i--) {
            int y = hexY + (6 - i) * lineStep;
            boolean hover = !waiting && mouseX >= hexX - half - 4 && mouseX <= hexX + half + 4
                    && mouseY >= y && mouseY < y + lineStep;
            if (hover) g.fill(hexX - half - 4, y, hexX + half + 5, y + lineStep, 0xFF375044);
            int color = i == movingLine ? RED : GOLD;
            int h = Math.max(2, lineStep / 2);
            if (hex.getLine(i) == YinYang.YANG) {
                g.fill(hexX - half, y + 1, hexX + half, y + 1 + h, color);
            } else {
                g.fill(hexX - half, y + 1, hexX - 2, y + 1 + h, color);
                g.fill(hexX + 2, y + 1, hexX + half, y + 1 + h, color);
            }
            g.drawString(font, String.valueOf(i), hexX + half + 6, y, color, false);
        }

        int x = split + 9;
        int w = Math.max(1, right - x - 9);
        int abilityX = sideBySide ? split + 78 : x;
        int abilityY = sideBySide ? hexY : hexY + lineStep * 6 + 3;
        int abilityWidth = Math.max(1, right - abilityX - 9);
        int abilityEnd = drawAbility(g, abilityX, abilityY, abilityWidth, d.getBody(), true);
        abilityEnd = drawAbility(g, abilityX, abilityEnd + 3, abilityWidth, d.getUse(), false);

        readingTop = Math.max(hexY + lineStep * 6, abilityEnd) + 7;
        renderReading(g, hex, x, w);

        String status = waiting ? tr("heaven_saving")
                : applied() ? tr("heaven_saved")
                : failed ? tr("heaven_failed") : tr("heaven_pending");
        centered(g, status, (split + right) / 2, bottom - 39, applied() ? INK : GOLD);

        changeButton.active = !waiting && !applied() && !dial.isAnimating();
        super.render(g, mouseX, mouseY, partialTick);
    }

    private int drawAbility(GuiGraphics g, int x, int y, int w,
                            CongenitalTrigram trigram, boolean body) {
        String id = trigram.name().toLowerCase(Locale.ROOT);
        String kind = tr(body ? "body" : "use");
        String detail = tr("ability." + id + (body ? ".body" : ".use"));

        y = drawWrapped(g, wrap(kind + " · " + tr("trigram." + id), w), x, y, GOLD);
        return drawWrapped(g, wrap(detail, w), x, y, INK);
    }

    private void renderReading(GuiGraphics g, Hex hex, int x, int w) {
        int h = readingBottom - readingTop;
        if (h <= 0) {
            maxReadingScroll = 0;
            return;
        }
        int order = hex.getOrder();
        if (order != displayedHex || movingLine != displayedLine) {
            displayedHex = order;
            displayedLine = movingLine;
            readingScroll = 0;
        }

        String key = "reading." + order;
        int textWidth = Math.max(1, w - 5);
        List<FormattedCharSequence> judgment = wrap(classicalText(key + ".original"), textWidth);
        List<FormattedCharSequence> line = wrap(classicalText(key + ".line." + movingLine), textWidth);

        int lineHeight = font.lineHeight + 2;
        int contentHeight = (judgment.size() + line.size()) * lineHeight + 8;
        maxReadingScroll = Math.max(0, contentHeight - h);
        readingScroll = Math.max(0, Math.min(readingScroll, maxReadingScroll));

        g.fill(x, readingTop - 4, x + w, readingTop - 3, BORDER);
        g.enableScissor(x, readingTop, x + w, readingBottom);
        int y = readingTop - readingScroll;
        y = drawWrapped(g, judgment, x, y, GOLD) + 8;
        drawWrapped(g, line, x, y, INK);
        g.disableScissor();

        if (maxReadingScroll > 0) {
            int thumb = Math.max(8, h * h / contentHeight);
            thumb = Math.min(h, thumb);
            int thumbY = readingTop + (h - thumb) * readingScroll / maxReadingScroll;
            g.fill(x + w - 2, readingTop, x + w, readingBottom, BORDER);
            g.fill(x + w - 2, thumbY, x + w, thumbY + thumb, GOLD);
        }
    }

    private static String classicalText(String key) {
        return tr(key).replaceAll("\\p{P}+", "").trim();
    }

    private List<FormattedCharSequence> wrap(String text, int w) {
        return font.split(Component.literal(text), Math.max(1, w));
    }

    private int drawWrapped(GuiGraphics g, List<FormattedCharSequence> lines,
                            int x, int y, int color) {
        for (FormattedCharSequence line : lines) {
            g.drawString(font, line, x, y, color, false);
            y += font.lineHeight + 2;
        }
        return y;
    }

    private void centered(GuiGraphics g, String text, int x, int y, int color) {
        g.drawString(font, text, x - font.width(text) / 2, y, color, false);
    }

    private static String tr(String key, Object... args) {
        return Component.translatable("gui.kezoumod." + key, args).getString();
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 1) {
            closeOnRightRelease = true;
            return true;
        }
        if (super.mouseClicked(x, y, button)) return true;
        if (waiting) return false;
        if (button == 0 && x >= hexX - hexWidth / 2 - 4 && x <= hexX + hexWidth / 2 + 14
                && y >= hexY && y < hexY + 6 * lineStep) {
            movingLine = 6 - (int)((y - hexY) / lineStep);
            failed = false;
            return true;
        }
        return dial.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return dial.mouseDragged(x, y, button) || super.mouseDragged(x, y, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (button == 1 && closeOnRightRelease) {
            closeOnRightRelease = false;
            onClose();
            return true;
        }
        boolean used = dial.mouseReleased(button);
        return super.mouseReleased(x, y, button) || used;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (x > split && x < right && y >= readingTop && y < readingBottom && vertical != 0) {
            readingScroll = Math.max(0, Math.min(maxReadingScroll,
                    readingScroll - (int) Math.round(vertical * (font.lineHeight + 2) * 3)));
            return true;
        }
        return dial.mouseScrolled(x, y, vertical) || super.mouseScrolled(x, y, horizontal, vertical);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private class JadeButton extends Button {
        JadeButton(int x, int y, int w, int h, Component text, OnPress onPress) {
            super(x, y, w, h, text, onPress, DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            int border = active ? GOLD : BORDER;
            int fill = !active ? 0xFF293D33 : isHoveredOrFocused() ? 0xFF638773 : 0xFF3B5C4B;
            g.fill(x, y, x + w, y + h, border);
            g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
            centered(g, getMessage().getString(), x + w / 2, y + (h - 8) / 2, active ? GOLD : INK);
        }
    }
}
