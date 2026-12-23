package com.pryanya.visual;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class PryanyaClickGui extends Screen {
    private int tab = 0;
    private final String[] tabs = {"Бой / Цель", "HUD", "Движение", "Руки"};

    public PryanyaClickGui() {
        super(Component.literal("Пряня ClickGUI"));
    }

    public static void box(GuiGraphics g, int x, int y, int w, int h) {
        int b = PryanyaVisualClient.THEME_BORDER[PryanyaVisualClient.themeIndex];
        g.fill(x, y, x + w, y + h, 0xEE140C07);
        g.fill(x, y, x + w, y + 1, b);
        g.fill(x, y + h - 1, x + w, y + h, b);
        g.fill(x, y, x + 1, y + h, b);
        g.fill(x + w - 1, y, x + w, y + h, b);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        int gw = 350, gh = 220;
        int x = (this.width - gw) / 2, y = (this.height - gh) / 2;
        int acc = PryanyaVisualClient.THEME_ACCENT[PryanyaVisualClient.themeIndex];
        int brd = PryanyaVisualClient.THEME_BORDER[PryanyaVisualClient.themeIndex];

        box(g, x, y, gw, gh);
        g.fill(x + 1, y + 1, x + 98, y + gh - 1, 0xFF1C110A);
        g.fill(x + 98, y + 1, x + 99, y + gh - 1, brd);
        g.drawString(this.font, "ПРЯНЯ", x + 14, y + 14, acc, true);
        g.drawString(this.font, "VISUAL 1.21.11", x + 14, y + 25, 0xFFB8A28A, false);

        for (int i = 0; i < tabs.length; i++) {
            int ty = y + 48 + i * 26;
            boolean act = (tab == i);
            if (act) {
                g.fill(x + 6, ty, x + 92, ty + 20, 0xFF332013);
                g.fill(x + 6, ty, x + 8, ty + 20, acc);
            }
            g.drawString(this.font, tabs[i], x + 14, ty + 6, act ? acc : 0xFFF7EBDD, true);
        }

        int cx = x + 108, cw = gw - 118, iy = y + 36;
        g.drawString(this.font, "Настройки • " + tabs[tab], cx, y + 14, acc, true);
        g.fill(cx, y + 27, cx + cw, y + 28, 0x55D97724);

        if (tab == 0) {
            toggle(g, cx, iy, cw, "TargetHUD (Цель и дистанция)", PryanyaVisualClient.showTargetHud, acc, brd);
            toggle(g, cx, iy + 28, cw, "StaffList (Модераторы онлайн)", PryanyaVisualClient.showStaffList, acc, brd);
            toggle(g, cx, iy + 56, cw, "Индикатор брони", PryanyaVisualClient.showArmor, acc, brd);
        } else if (tab == 1) {
            toggle(g, cx, iy, cw, "Watermark (FPS, XYZ, Тотемы)", PryanyaVisualClient.showWatermark, acc, brd);
            toggle(g, cx, iy + 28, cw, "Список эффектов зелий", PryanyaVisualClient.showEffects, acc, brd);
            toggle(g, cx, iy + 56, cw, "Keystrokes (WASD)", PryanyaVisualClient.showKeystrokes, acc, brd);
            val(g, cx, iy + 84, cw, "Цветовая тема", PryanyaVisualClient.THEME_NAMES[PryanyaVisualClient.themeIndex], acc);
        } else if (tab == 2) {
            toggle(g, cx, iy, cw, "AutoSprint (Автобег)", PryanyaVisualClient.autoSprint, acc, brd);
            toggle(g, cx, iy + 28, cw, "FullBright (Яркость в темноте)", PryanyaVisualClient.fullBright, acc, brd);
        } else if (tab == 3) {
            toggle(g, cx, iy, cw, "ViewModel & Swing", PryanyaVisualClient.viewModelEnabled, acc, brd);
            val(g, cx, iy + 28, cw, "Стиль взмаха", PryanyaVisualClient.SWING_NAMES[PryanyaVisualClient.swingMode], acc);
            val(g, cx, iy + 56, cw, "Позиция X (ЛКМ+ / ПКМ-)", String.format("%.2f", PryanyaVisualClient.handX), acc);
            val(g, cx, iy + 84, cw, "Позиция Y (ЛКМ+ / ПКМ-)", String.format("%.2f", PryanyaVisualClient.handY), acc);
            val(g, cx, iy + 112, cw, "Позиция Z (ЛКМ+ / ПКМ-)", String.format("%.2f", PryanyaVisualClient.handZ), acc);
        }
        g.drawString(this.font, "ESC — закрыть", x + 12, y + gh - 15, 0xFFB8A28A, false);
        super.render(g, mx, my, delta);
    }

    private void toggle(GuiGraphics g, int x, int y, int w, String label, boolean on, int acc, int brd) {
        g.fill(x, y, x + w, y + 22, 0xFF24160D);
        g.drawString(this.font, label, x + 8, y + 7, 0xFFF7EBDD, true);
        g.fill(x + w - 34, y + 5, x + w - 8, y + 17, on ? brd : 0xFF3A271B);
        g.fill(on ? x + w - 19 : x + w - 32, y + 7, on ? x + w - 10 : x + w - 23, y + 15, on ? acc : 0xFFB8A28A);
    }

    private void val(GuiGraphics g, int x, int y, int w, String label, String v, int acc) {
        g.fill(x, y, x + w, y + 22, 0xFF24160D);
        g.drawString(this.font, label, x + 8, y + 7, 0xFFF7EBDD, true);
        g.drawString(this.font, v, x + w - this.font.width(v) - 8, y + 7, acc, true);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        int gw = 350, gh = 220;
        int x = (this.width - gw) / 2, y = (this.height - gh) / 2;
        for (int i = 0; i < tabs.length; i++) {
            if (in(mx, my, x + 6, y + 48 + i * 26, 86, 20)) { tab = i; return true; }
        }
        int cx = x + 108, cw = gw - 118, iy = y + 36;
        if (tab == 0) {
            if (in(mx, my, cx, iy, cw, 22)) { PryanyaVisualClient.showTargetHud = !PryanyaVisualClient.showTargetHud; return true; }
            if (in(mx, my, cx, iy + 28, cw, 22)) { PryanyaVisualClient.showStaffList = !PryanyaVisualClient.showStaffList; return true; }
            if (in(mx, my, cx, iy + 56, cw, 22)) { PryanyaVisualClient.showArmor = !PryanyaVisualClient.showArmor; return true; }
        } else if (tab == 1) {
            if (in(mx, my, cx, iy, cw, 22)) { PryanyaVisualClient.showWatermark = !PryanyaVisualClient.showWatermark; return true; }
            if (in(mx, my, cx, iy + 28, cw, 22)) { PryanyaVisualClient.showEffects = !PryanyaVisualClient.showEffects; return true; }
            if (in(mx, my, cx, iy + 56, cw, 22)) { PryanyaVisualClient.showKeystrokes = !PryanyaVisualClient.showKeystrokes; return true; }
            if (in(mx, my, cx, iy + 84, cw, 22)) { PryanyaVisualClient.themeIndex = (PryanyaVisualClient.themeIndex + 1) % 4; return true; }
        } else if (tab == 2) {
            if (in(mx, my, cx, iy, cw, 22)) { PryanyaVisualClient.autoSprint = !PryanyaVisualClient.autoSprint; return true; }
            if (in(mx, my, cx, iy + 28, cw, 22)) { PryanyaVisualClient.fullBright = !PryanyaVisualClient.fullBright; return true; }
        } else if (tab == 3) {
            if (in(mx, my, cx, iy, cw, 22)) { PryanyaVisualClient.viewModelEnabled = !PryanyaVisualClient.viewModelEnabled; return true; }
            if (in(mx, my, cx, iy + 28, cw, 22)) { PryanyaVisualClient.swingMode = (PryanyaVisualClient.swingMode + 1) % 4; return true; }
            float s = (btn == 1) ? -0.05f : 0.05f;
            if (in(mx, my, cx, iy + 56, cw, 22)) { PryanyaVisualClient.handX = Mth.clamp(PryanyaVisualClient.handX + s, -0.8f, 0.8f); return true; }
            if (in(mx, my, cx, iy + 84, cw, 22)) { PryanyaVisualClient.handY = Mth.clamp(PryanyaVisualClient.handY + s, -0.8f, 0.8f); return true; }
            if (in(mx, my, cx, iy + 112, cw, 22)) { PryanyaVisualClient.handZ = Mth.clamp(PryanyaVisualClient.handZ + s, -0.8f, 0.8f); return true; }
        }
        return super.mouseClicked(mx, my, btn);
    }

    private boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}

