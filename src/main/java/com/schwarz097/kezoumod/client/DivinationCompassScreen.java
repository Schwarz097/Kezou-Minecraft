package com.schwarz097.kezoumod.client;

import com.schwarz097.kezoumod.calculation.Casting;
import com.schwarz097.kezoumod.calculation.GameCalendar;
import com.schwarz097.kezoumod.data.CompassState;
import com.schwarz097.kezoumod.network.CastRequest;
import com.schwarz097.kezoumod.network.DivinationRequestAction;
import com.schwarz097.kezoumod.network.DivinationRequestSync;
import com.schwarz097.kezoumod.network.DivinationRequestSync.Row;
import java.util.List;
import net.minecraft.util.FormattedCharSequence;
import com.schwarz097.kezoumod.network.CastCooldownSync;
import com.schwarz097.kezoumod.item.CompassInventoryHandler;
import com.schwarz097.kezoumod.registry.ModDataComponents;
import com.schwarz097.kezoumod.registry.ModItems;
import com.schwarz097.kezoumod.model.CongenitalTrigram;
import com.schwarz097.kezoumod.model.Divination;
import com.schwarz097.kezoumod.model.Hex;
import com.schwarz097.kezoumod.model.YinYang;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;


import java.util.Locale;

public class DivinationCompassScreen extends Screen {
    private static final int GOLD = 0xFFD5B675;
    private static final int INK = 0xFFBCAF94;
    private static final int RED = 0xFFBD6050;
    private static final int BORDER = 0xFF806234;

    private final CompassDial dial = new CompassDial();
    private final InteractionHand hand;
    private boolean closeOnRightRelease;
    private final boolean readingOnly;
    private CompassState state;
    private boolean waitingForServer, requestFailed;
    private long requestStarted;
    private boolean acquiredMode, editingAcquired;
    private Divination congenitalResult, acquiredResult, pending;
    private GameCalendar castTime;
    private GameCalendar pendingTime;
    private Button congenitalButton, acquiredButton;
    private int left, right, top, bottom, split, dialY, radius;
    private List<Row> inbox = List.of();
    private Row activeRequest;
    private int selection, refreshTicks, scroll, maxScroll, readAction;
    private long inboxVersion = -1, readStarted;
    private boolean readWaiting, showingResult;
    private String readNotice = "";
    private Button previousRequest, nextRequest, declineRequest;


    public DivinationCompassScreen(InteractionHand hand) {
        super(Component.translatable("gui.kezoumod.title"));
        this.hand = hand;
        readingOnly = hand == InteractionHand.OFF_HAND;
        acquiredMode = readingOnly;
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(width - 12, 560);
        int panelHeight = Math.min(height - 12, 268);
        left = (width - panelWidth) / 2;
        right = left + panelWidth;
        top = (height - panelHeight) / 2;
        bottom = top + panelHeight;
        split = left + panelWidth * 48 / 100;
        int leftWidth = split - left - 16;
        int bw = (leftWidth - 4) / 2;

        congenitalButton = addRenderableWidget(new PlaqueButton(
                left + 8, top + 9, leftWidth, 20,
                Component.translatable("gui.kezoumod.xiantian"), b -> castCongenital()));
        acquiredButton = addRenderableWidget(new PlaqueButton(
                readingOnly ? left + 8 : left + 12 + bw, top + 9,
                readingOnly ? leftWidth : leftWidth - bw - 4, 20,
                Component.translatable(editingAcquired ? "gui.kezoumod.confirm" : "gui.kezoumod.houtian"),
                b -> acquiredAction()));

        congenitalButton.visible = !readingOnly;
        acquiredButton.visible = readingOnly;
        radius = Math.max(14, Math.min((leftWidth - 12) / 2, (panelHeight - 66) / 2));
        dialY = (top + 40 + bottom - 24) / 2;
        dial.layout((left + split) / 2, dialY, radius);
        syncState();
        if (readingOnly) {
            int x = split + 8, w = right - x - 8;
            previousRequest = addRenderableWidget(new PlaqueButton(x, bottom-30, 24,20,
                    Component.literal("<"), b -> { selection = Math.max(0, selection-1); scroll=0; }));
            nextRequest = addRenderableWidget(new PlaqueButton(right-32,bottom-30,24,20,
                    Component.literal(">"), b -> { selection = Math.min(inbox.size()-1, selection+1); scroll=0; }));
            declineRequest = addRenderableWidget(new PlaqueButton(x+28,bottom-30,Math.max(20,w-56),20,
                    Component.translatable("gui.kezoumod.request.decline"), b -> {
                        if (!inbox.isEmpty()) sendRead(DivinationRequestAction.DECLINE, inbox.get(selection).id(),0);
                    }));
            if (inboxVersion == -1) {
                inboxVersion = DivinationRequestSync.compassVersion();
                fetchInbox();
            }
        }
    }

    private void fetchInbox() {
        PacketDistributor.sendToServer(new DivinationRequestAction(DivinationRequestAction.INBOX,true,"","",0));
    }

    private void sendRead(int action, String id, int upper) {
        readWaiting = true;
        readAction = action;
        readStarted = System.nanoTime();
        readNotice = "";
        PacketDistributor.sendToServer(new DivinationRequestAction(action,true,id,"",upper));
    }

    private void syncInbox() {
        if (inboxVersion != DivinationRequestSync.compassVersion()) {
            inboxVersion = DivinationRequestSync.compassVersion();
            var snapshot = DivinationRequestSync.compass();
            if (snapshot != null) {
                switch (snapshot.kind()) {
                    case "inbox" -> {
                        String id = inbox.isEmpty() ? "" : inbox.get(selection).id();
                        inbox = snapshot.rows();
                        selection = 0;
                        for (int i=0; i<inbox.size(); i++) if (inbox.get(i).id().equals(id)) selection=i;
                        if (readAction == DivinationRequestAction.DECLINE) readWaiting = false;
                    }
                    case "started" -> {
                        activeRequest = snapshot.rows().get(0);
                        editingAcquired = true;
                        scroll = 0;
                        showingResult = false;
                        acquiredResult = null;
                        dial.setLower(CongenitalTrigram.fromOrder(activeRequest.lower()), true);
                        dial.setEditable(true,false);
                        acquiredButton.setMessage(Component.translatable("gui.kezoumod.confirm"));
                        readWaiting = false;
                        readNotice = snapshot.notice();
                    }
                    case "result" -> {
                        activeRequest = snapshot.rows().get(0);
                        acquiredResult = new Divination(new Hex(CongenitalTrigram.fromOrder(activeRequest.upper()),
                                CongenitalTrigram.fromOrder(activeRequest.lower())), activeRequest.moving());
                        editingAcquired = false;
                        showingResult = true;
                        inbox = inbox.stream().filter(row -> !row.id().equals(activeRequest.id())).toList();
                        selection = Math.max(0, Math.min(selection, inbox.size()-1));
                        scroll = 0;
                        dial.setEditable(false,false);
                        acquiredButton.setMessage(Component.translatable("gui.kezoumod.request.back"));
                        readWaiting = false;
                    }
                    case "error" -> {
                        readNotice = snapshot.notice();
                        readWaiting = false;
                        if (editingAcquired) {
                            editingAcquired=false;
                            activeRequest=null;
                            dial.setEditable(false,false);
                            acquiredButton.setMessage(Component.translatable("gui.kezoumod.houtian"));
                        }
                    }
                }
            }
        }
        if (readWaiting && System.nanoTime()-readStarted > 5_000_000_000L) {
            readWaiting=false;
            readNotice="timeout";
        }
        if (++refreshTicks % 60 == 0 && !readWaiting && !editingAcquired && !showingResult) fetchInbox();
    }

    private GameCalendar now() {
        if (minecraft == null || minecraft.level == null) return null;
        return GameCalendar.fromDayTime(minecraft.level.getDayTime());
    }

    private ItemStack heldCompass() {
        if (minecraft == null || minecraft.player == null) return ItemStack.EMPTY;
        return minecraft.player.getItemInHand(hand);
    }

    private long remainingTicks() {
        if (minecraft == null || minecraft.level == null) return 0;
        return CastCooldownSync.clientRemainingTicks(minecraft.level.getGameTime());
    }

    private boolean validCompass() {
        ItemStack stack = heldCompass();
        return readingOnly ? CompassInventoryHandler.isCompass(stack)
                : stack.is(ModItems.DIVINATION_COMPASS.get());
    }

    private long effectRemainingTicks() {
        if (state == null || minecraft == null || minecraft.level == null) return 0;
        return state.effectRemainingTicks(minecraft.level.getGameTime());
    }

    private static String countdown(long ticks) {
        long seconds = (ticks + 19L) / 20L;
        return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
    }

    private void syncState() {
        if (readingOnly) return;
        ItemStack stack = heldCompass();
        if (!stack.is(ModItems.DIVINATION_COMPASS.get())) return;

        CompassState synced = stack.get(ModDataComponents.COMPASS_STATE.get());
        if (java.util.Objects.equals(state, synced)) return;

        state = synced;
        boolean fromRequest = waitingForServer;
        waitingForServer = false;
        requestFailed = false;

        if (synced == null) {
            congenitalResult = null;
            castTime = null;
            pending = null;
            pendingTime = null;
            return;
        }

        Divination result = synced.toDivination();
        GameCalendar time = GameCalendar.fromDayTime(synced.castDayTime());

        if (!acquiredMode && fromRequest) {
            pending = result;
            pendingTime = time;
            dial.setEditable(false, false);
            dial.setUpper(result.getOriginal().getUpper(), true);
            dial.setLower(result.getOriginal().getLower(), true);
        } else {
            congenitalResult = result;
            castTime = time;
            pending = null;
            pendingTime = null;
            if (!acquiredMode) {
                dial.setUpper(result.getOriginal().getUpper(), false);
                dial.setLower(result.getOriginal().getLower(), false);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!validCompass()) {
            onClose();
            return;
        }

        syncState();
        if (readingOnly) syncInbox();

        if (waitingForServer && System.nanoTime() - requestStarted > 5_000_000_000L) {
            waitingForServer = false;
            requestFailed = true;
        }
    }

    private void castCongenital() {
        if (readingOnly || waitingForServer || pending != null) return;
        if (!validCompass()) return;

        boolean wasAcquiredMode = acquiredMode;
        acquiredMode = false;
        editingAcquired = false;
        acquiredButton.setMessage(Component.translatable("gui.kezoumod.houtian"));
        dial.setEditable(false, false);

        if (wasAcquiredMode && congenitalResult != null) {
            dial.setUpper(congenitalResult.getOriginal().getUpper(), false);
            dial.setLower(congenitalResult.getOriginal().getLower(), false);
            return;
        }

        if (remainingTicks() > 0) return;

        requestFailed = false;
        waitingForServer = true;
        requestStarted = System.nanoTime();
        congenitalButton.active = false;
        acquiredButton.active = false;
        PacketDistributor.sendToServer(new CastRequest(hand == InteractionHand.OFF_HAND));
    }

    private void acquiredAction() {
        if (!readingOnly) return;
        if (pending != null || waitingForServer) return;
        if (readingOnly) {
            if (readWaiting) return;
            if (showingResult) {
                showingResult = false;
                acquiredResult = null;
                activeRequest = null;
                acquiredButton.setMessage(Component.translatable("gui.kezoumod.houtian"));
                fetchInbox();
            } else if (editingAcquired) {
                if (!dial.isAnimating()) sendRead(DivinationRequestAction.CAST, activeRequest.id(), dial.getUpper().getOrder());
            } else if (!inbox.isEmpty()) {
                sendRead(DivinationRequestAction.START, inbox.get(selection).id(), 0);
            }
            return;
        }
        if (!editingAcquired) {
            acquiredMode = true;
            editingAcquired = true;
            acquiredButton.setMessage(Component.translatable("gui.kezoumod.confirm"));

            dial.setEditable(true, true);
            return;
        }

        if (dial.isAnimating()) return;
        GameCalendar time = now();
        if (time == null) return;

        acquiredResult = Casting.acquiredCastingByOrder(
                dial.getUpper(), dial.getLower(), time.hourOrder());
        editingAcquired = false;
        scroll = 0;
        acquiredButton.setMessage(Component.translatable("gui.kezoumod.houtian"));
        dial.setEditable(false, false);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX,
                                 int mouseY, float partialTick) {
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (pending != null && !dial.isAnimating()) {
            congenitalResult = pending;
            castTime = pendingTime;
            pending = null;
            pendingTime = null;
        }
        congenitalButton.active = !readingOnly && pending == null && !waitingForServer
                && (acquiredMode || remainingTicks() == 0);
        acquiredButton.active = pending == null && !waitingForServer
                && (!editingAcquired || !dial.isAnimating());

        if (readingOnly) {
            acquiredButton.active = !readWaiting && (showingResult || (editingAcquired ? !dial.isAnimating() : !inbox.isEmpty()));
            boolean showInbox = !showingResult && !editingAcquired;
            previousRequest.visible = nextRequest.visible = declineRequest.visible = showInbox;
            previousRequest.active = !readWaiting && selection > 0;
            nextRequest.active = !readWaiting && selection+1 < inbox.size();
            declineRequest.active = !readWaiting && !inbox.isEmpty();
        }
        g.fill(0, 0, width, height, 0x88000000);
        g.fill(left, top, right, bottom, 0xFF4C2A22);
        g.fill(left + 2, top + 2, right - 2, bottom - 2, GOLD);
        g.fill(left + 3, top + 3, right - 3, bottom - 3, 0xFF29231C);
        g.fill(split, top + 8, split + 1, bottom - 8, BORDER);

        dial.render(g, font);
        if (pending != null || waitingForServer) {
            centered(g, tr("casting"), (left + split) / 2, bottom - 16, GOLD);
        } else if (!acquiredMode && requestFailed) {
            centered(g, tr("request_failed"), (left + split) / 2, bottom - 16, RED);
        } else if (!acquiredMode) {
            long cooldown = remainingTicks();
            long effect = effectRemainingTicks();
            centered(g, cooldown > 0 ? tr("cooldown", countdown(cooldown)) : tr("ready"),
                    (left + split) / 2, bottom - 23, INK);
            if (state != null) {
                centered(g, effect > 0 ? tr("effect_remaining", countdown(effect)) : tr("effect_expired"),
                        (left + split) / 2, bottom - 12, effect > 0 ? GOLD : INK);
            }
        }

        if (acquiredMode) {
            if (!editingAcquired && acquiredResult != null) renderAcquired(g);
            else if (readingOnly) renderRequest(g);
        } else if (pending == null && congenitalResult != null) {
            renderCongenital(g);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    private void renderCongenital(GuiGraphics g) {
        int x = split + 8, w = right - x - 8;
        int cx = x + w / 2;
        int y = top + 12;
        String date = tr("date", tr("branch." + castTime.yearOrder()),
                castTime.month(), castTime.day(), tr("branch." + castTime.hourOrder()));
        centered(g, date, cx, y, INK);

        Divination d = congenitalResult;
        int cell = w / 3;
        int hexWidth = Math.min(38, cell - 8);
        drawCard(g, d.getOriginal(), tr("original"), x + cell / 2, y + 18,
                hexWidth, d.getMovingLine());
        drawCard(g, d.getMutual(), tr("mutual"), x + cell + cell / 2, y + 18,
                hexWidth, 0);
        drawCard(g, d.getChanged(), tr("changed"), x + cell * 2 + cell / 2, y + 18,
                hexWidth, 0);
        y += 88;
        g.fill(x, y, x + w, y + 1, BORDER);
        int spacing = Math.max(21, Math.min(34, (bottom - y - 14) / 2));
        drawAbility(g, x + 3, y + 7, tr("body"), d.getBody(), true);
        drawAbility(g, x + 3, y + 7 + spacing, tr("use"), d.getUse(), false);
    }

    private void renderRequest(GuiGraphics g) {
        int x=split+10, w=Math.max(1,right-x-10), y=top+12;
        if (readWaiting) {
            g.drawString(font,tr("casting"),x,y,GOLD,false);
            y+=14;
        }
        Row row = editingAcquired ? activeRequest : inbox.isEmpty() ? null : inbox.get(selection);
        if (row == null) {
            g.drawString(font,tr("request.empty"),x,y,INK,false);
            y+=14;
        } else {
            g.drawString(font,tr("request.from",row.player()),x,y,GOLD,false);
            y+=14;
            if (!editingAcquired) {
                g.drawString(font,(selection+1)+" / "+inbox.size(),x,y,INK,false);
                y+=12;
            }
            if (editingAcquired) {
                g.drawString(font,tr("request.lower",trigramName(dial.getLower())),x,y,GOLD,false);
                y+=14;
            }
            var lines = font.split(Component.literal(row.question()),w);
            int end = Math.max(y+1, bottom-(readNotice.isEmpty() ? 34 : 56));
            maxScroll=Math.max(0,lines.size()*10-(end-y));
            scroll=Math.min(scroll,maxScroll);
            g.enableScissor(x,y,right-8,end);
            int qy=y-scroll;
            for (var line : lines) {
                g.drawString(font,line,x,qy,INK,false);
                qy+=10;
            }
            g.disableScissor();
        }
        if (!readNotice.isEmpty()) {
            int ny=bottom-54;
            for (var line : font.split(Component.translatable("message.kezoumod.request."+readNotice),w)) {
                if(ny+10>bottom-32) break;
                g.drawString(font,line,x,ny,RED,false);
                ny+=10;
            }
        }
    }

    private void renderAcquired(GuiGraphics g) {
        int x=split+10,w=Math.max(1,right-x-10), start=top+8,end=bottom-10;
        int y=start-scroll;
        g.enableScissor(x,start,right-8,end);
        Divination d=acquiredResult;
        y=drawReading(g,d.getOriginal(),tr("original"),x,y,w,d.getMovingLine());
        y=drawReading(g,d.getMutual(),tr("mutual"),x,y,w,0);
        y=drawReading(g,d.getChanged(),tr("changed"),x,y,w,0);
        g.disableScissor();
        maxScroll=Math.max(0,y+scroll-end);
        scroll=Math.min(scroll,maxScroll);
    }

    private int drawReading(GuiGraphics g, Hex hex, String label, int x, int y,int w,int movingLine) {
        drawLines(g,hex,x+18,y+4,32,5,movingLine);
        int tx=x+42, tw=Math.max(1,w-42);
        String key="reading."+hex.getOrder();
        int py=y+3;
        py=wrapped(g,tr("reading_title",label,name(hex)),tx,py,tw,GOLD);
        py=wrapped(g,tr(key+".original"),tx,py,tw,GOLD);
        py=wrapped(g,tr(key+".meaning"),tx,py,tw,INK);
        if (movingLine>0) {
            py+=3;
            py=wrapped(g,tr("moving_line",movingLine)+" · "+tr(key+".line."+movingLine),tx,py,tw,RED);
            py=wrapped(g,tr(key+".line_meaning."+movingLine),tx,py,tw,INK);
        }
        int end=Math.max(y+42,py+5);
        g.fill(x,end,x+w,end+1,BORDER);
        return end+5;
    }

    private int wrapped(GuiGraphics g,String text,int x,int y,int width,int color) {
        for (FormattedCharSequence line:font.split(Component.literal(text),width)) {
            g.drawString(font,line,x,y,color,false);
            y+=10;
        }
        return y;
    }

    private void drawCard(GuiGraphics g, Hex hex, String label, int cx, int y,
                          int w, int movingLine) {
        centered(g, label, cx, y, GOLD);
        drawLines(g, hex, cx, y + 15, w, 6, movingLine);
        centered(g, name(hex), cx, y + 56, GOLD);
    }

    private void drawLines(GuiGraphics g, Hex hex, int cx, int y,
                           int w, int step, int movingLine) {
        int half = Math.max(2, w / 2);
        int thickness = Math.max(1, step / 2);
        for (int line = 6; line >= 1; line--) {
            int ly = y + (6 - line) * step;
            int color = line == movingLine ? RED : GOLD;
            if (hex.getLine(line) == YinYang.YANG) {
                g.fill(cx - half, ly, cx + half, ly + thickness, color);
            } else {
                g.fill(cx - half, ly, cx - 2, ly + thickness, color);
                g.fill(cx + 2, ly, cx + half, ly + thickness, color);
            }
        }
    }

    private void drawAbility(GuiGraphics g, int x, int y, String kind,
                             CongenitalTrigram trigram, boolean body) {
        g.drawString(font, tr("ability_title", kind, trigramName(trigram)), x, y, GOLD, false);
        g.drawString(font, abilityName(trigram, body), x, y + 12, INK, false);
    }

    private String abilityName(CongenitalTrigram trigram, boolean body) {
        return tr("ability." + trigram.name().toLowerCase(Locale.ROOT)
                + (body ? ".body" : ".use"));
    }

    private String name(Hex hex) {
        return tr("hex." + hex.getOrder());
    }

    private static String trigramName(CongenitalTrigram trigram) {
        return tr("trigram." + trigram.name().toLowerCase(Locale.ROOT));
    }

    private static String tr(String key, Object... args) {
        return Component.translatable("gui.kezoumod." + key, args).getString();
    }

    private void centered(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(font, s, x - font.width(s) / 2, y, color, false);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 1) {
            closeOnRightRelease = true;
            return true;
        }
        return super.mouseClicked(x, y, button) || dial.mouseClicked(x, y, button);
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
        if (acquiredMode && (readingOnly || (!editingAcquired && acquiredResult != null)) && x > split && x < right) {
            scroll=Math.max(0,Math.min(maxScroll,scroll-(int)Math.round(vertical*22)));
            return true;
        }
        return dial.mouseScrolled(x, y, vertical) || super.mouseScrolled(x, y, horizontal, vertical);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private class PlaqueButton extends Button {
        PlaqueButton(int x, int y, int w, int h, Component text, OnPress onPress) {
            super(x, y, w, h, text, onPress, DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            int border = active ? GOLD : BORDER;
            int fill = !active ? 0xFF3A322B : isHoveredOrFocused() ? 0xFF704034 : 0xFF502A23;
            g.fill(x, y, x + w, y + h, border);
            g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
            if (w > 55) {
                g.fill(x + 3, y + 3, x + 9, y + 4, border);
                g.fill(x + 3, y + 3, x + 4, y + 9, border);
            }
            String text = getMessage().getString();
            centered(g, text, x + w / 2, y + (h - 8) / 2, active ? GOLD : INK);
        }
    }
}
