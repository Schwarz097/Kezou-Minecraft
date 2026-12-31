package com.schwarz097.kezoumod.client;

import com.schwarz097.kezoumod.network.DivinationRequestAction;
import com.schwarz097.kezoumod.network.DivinationRequestSync;
import com.schwarz097.kezoumod.network.DivinationRequestSync.Row;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

public class DivinationPaperScreen extends Screen {
    private final InteractionHand hand;
    private List<Row> candidates = List.of();
    private int selected, left, right, top, bottom, ticks;
    private long version = -1, sentAt;
    private String notice = "";
    private boolean waiting, closeOnRightRelease;
    private EditBox question;
    private Button previous, next, send, refresh;

    public DivinationPaperScreen(InteractionHand hand) {
        super(tr("title"));
        this.hand = hand;
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("gui.kezoumod.paper." + key, args);
    }

    @Override
    protected void init() {
        String draft = question == null ? "" : question.getValue();
        int w = Math.min(340, width - 12);
        int h = Math.min(185, height - 12);
        left = (width - w) / 2;
        right = left + w;
        top = (height - h) / 2;
        bottom = top + h;
        int x = left + 12;
        int inner = w - 24;
        previous = addRenderableWidget(Button.builder(Component.literal("<"),
                b -> selected = Math.max(0, selected - 1)).bounds(x, top + 32, 24, 20).build());
        next = addRenderableWidget(Button.builder(Component.literal(">"),
                b -> selected = Math.min(candidates.size() - 1, selected + 1)).bounds(right-36, top+32, 24,20).build());
        question = addRenderableWidget(new EditBox(font, x, top+76, inner, 20, tr("question")));
        question.setMaxLength(160);
        question.setValue(draft);
        send = addRenderableWidget(Button.builder(tr("send"), b -> submit())
                .bounds(x, bottom-30, inner/2-2, 20).build());
        refresh = addRenderableWidget(Button.builder(tr("refresh"), b -> fetch())
                .bounds(x+inner/2+2, bottom-30, inner-inner/2-2, 20).build());
        setInitialFocus(question);
        if (version == -1) {
            version = DivinationRequestSync.paperVersion();
            fetch();
        }
    }

    private void fetch() {
        if (waiting) return;
        PacketDistributor.sendToServer(new DivinationRequestAction(DivinationRequestAction.LIST,
                hand == InteractionHand.OFF_HAND, "", "", 0));
    }

    private void submit() {
        if (waiting || candidates.isEmpty() || question.getValue().isBlank()) return;
        waiting = true;
        sentAt = System.nanoTime();
        notice = "";
        PacketDistributor.sendToServer(new DivinationRequestAction(DivinationRequestAction.SUBMIT,
                hand == InteractionHand.OFF_HAND, candidates.get(selected).id(), question.getValue(), 0));
    }

    @Override
    public void tick() {
        if (version != DivinationRequestSync.paperVersion()) {
            version = DivinationRequestSync.paperVersion();
            var snapshot = DivinationRequestSync.paper();
            if (snapshot != null) {
                if ("sent".equals(snapshot.kind())) { onClose(); return; }
                if ("list".equals(snapshot.kind())) {
                    String id = candidates.isEmpty() ? "" : candidates.get(selected).id();
                    candidates = snapshot.rows();
                    selected = 0;
                    for (int i = 0; i < candidates.size(); i++)
                        if (candidates.get(i).id().equals(id)) selected = i;
                } else if ("error".equals(snapshot.kind())) {
                    notice = snapshot.notice();
                    waiting = false;
                }
            }
        }
        if (waiting && System.nanoTime() - sentAt > 5_000_000_000L) {
            waiting = false;
            notice = "timeout";
        }
        if (++ticks % 60 == 0) fetch();
    }

    @Override
    public void renderBackground(GuiGraphics g, int x, int y, float partial) {}

    @Override
    public void render(GuiGraphics g, int x, int y, float partial) {
        previous.active = !waiting && selected > 0;
        next.active = !waiting && selected + 1 < candidates.size();
        send.active = !waiting && !candidates.isEmpty() && !question.getValue().isBlank();
        refresh.active = !waiting;
        question.setEditable(!waiting);
        g.fill(0, 0, width, height, 0x88000000);
        g.fill(left, top, right, bottom, 0xFF67432A);
        g.fill(left+2, top+2, right-2, bottom-2, 0xFFE6D0A0);
        g.fill(left+5, top+5, right-5, bottom-5, 0xFFDBC28C);
        g.drawCenteredString(font, title, (left+right)/2, top+12, 0xFF45291E);
        String receiver = candidates.isEmpty() ? tr("empty").getString() : candidates.get(selected).player()
                + " (" + (selected+1) + "/" + candidates.size() + ")";
        g.drawCenteredString(font, font.plainSubstrByWidth(receiver, Math.max(1, right-left-78)),
                (left+right)/2, top+39, 0xFF45291E);
        g.drawString(font, tr("question"), left+12, top+64, 0xFF45291E, false);
        if (waiting) g.drawString(font, tr("sending"), left+12, top+104, 0xFF45291E, false);
        else if (!notice.isEmpty()) {
            var lines = font.split(Component.translatable("message.kezoumod.request."+notice), right-left-24);
            for (int i=0; i<Math.min(2,lines.size()); i++) g.drawString(font, lines.get(i), left+12, top+104+i*10, 0xFF8A3026, false);
        }
        super.render(g, x, y, partial);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 1) { closeOnRightRelease = true; return true; }
        return super.mouseClicked(x, y, button);
    }
    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (button == 1 && closeOnRightRelease) { onClose(); return true; }
        return super.mouseReleased(x, y, button);
    }
    @Override
    public boolean isPauseScreen() { return false; }
}
