package com.example.combatassist;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public class HudScreen extends Screen {
    private static final int W = 260;
    private static final int ROW_H = 24;
    private int x, y;
    private final List<Row> rows = new ArrayList<>();

    private record Row(String label, BooleanSupplier state, Runnable flip) {}

    public HudScreen() {
        super(Text.literal("Combat Assist"));
        rows.add(new Row("Авто-атака", () -> Config.C.autoAttack, () -> Config.C.autoAttack ^= true));
        rows.add(new Row("Критические удары", () -> Config.C.critMode, () -> Config.C.critMode ^= true));
        rows.add(new Row("Авто-топор", () -> Config.C.autoAxe, () -> Config.C.autoAxe ^= true));
        rows.add(new Row("Сбив щита", () -> Config.C.shieldBreak, () -> Config.C.shieldBreak ^= true));
        rows.add(new Row("Авто-копьё", () -> Config.C.autoSpear, () -> Config.C.autoSpear ^= true));
        rows.add(new Row("Булава от падения", () -> Config.C.maceSmash, () -> Config.C.maceSmash ^= true));
        rows.add(new Row("Авто-инструмент", () -> Config.C.autoTool, () -> Config.C.autoTool ^= true));
        rows.add(new Row("Только по игрокам", () -> Config.C.playersOnly, () -> Config.C.playersOnly ^= true));
    }

    private int panelH() { return 46 + rows.size() * ROW_H + 26; }

    @Override
    protected void init() {
        x = (width - W) / 2;
        y = (height - panelH()) / 2;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        int h = panelH();

        ctx.fill(x - 3, y - 3, x + W + 3, y + h + 3, 0x40000000);
        ctx.fill(x, y, x + W, y + h, 0xF0121218);
        ctx.drawBorder(x, y, W, h, 0xFF2E2E3A);
        ctx.fill(x, y, x + W, y + 2, 0xFF35C46A);

        ctx.drawText(textRenderer, "COMBAT ASSIST", x + 12, y + 12, 0xFF35C46A, false);
        ctx.drawText(textRenderer, "RightShift + T  или  Esc — закрыть", x + 12, y + 26, 0xFF6E6E80, false);

        int cy = y + 46;
        for (Row r : rows) {
            boolean on = r.state().getAsBoolean();
            boolean hover = mouseX >= x + 8 && mouseX <= x + W - 8 && mouseY >= cy - 2 && mouseY <= cy + ROW_H - 5;
            ctx.fill(x + 8, cy - 2, x + W - 8, cy + ROW_H - 5, hover ? 0xFF1C1C26 : 0xFF16161E);
            ctx.drawText(textRenderer, r.label(), x + 14, cy + 5, on ? 0xFFFFFFFF : 0xFF9A9AAA, false);

            int sx = x + W - 48;
            ctx.fill(sx, cy + 3, sx + 34, cy + 17, on ? 0xFF35C46A : 0xFF3A3A48);
            if (on) ctx.fill(sx + 18, cy + 5, sx + 32, cy + 15, 0xFFFFFFFF);
            else ctx.fill(sx + 2, cy + 5, sx + 16, cy + 15, 0xFFFFFFFF);

            cy += ROW_H;
        }
        ctx.drawText(textRenderer, "ЛКМ — переключить, автосохранение", x + 12, cy + 5, 0xFF5A5A6A, false);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            int cy = y + 46;
            for (Row r : rows) {
                if (mx >= x + 8 && mx <= x + W - 8 && my >= cy - 2 && my <= cy + ROW_H - 5) {
                    r.flip().run();
                    Config.save();
                    return true;
                }
                cy += ROW_H;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        if (keyCode == GLFW.GLFW_KEY_T && (modifiers & GLFW.GLFW_MOD_SHIFT) != 0) { close(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
}
