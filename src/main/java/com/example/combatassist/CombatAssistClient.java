package com.example.combatassist;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class CombatAssistClient implements ClientModInitializer {
    public static KeyBinding openHud;

    @Override
    public void onInitializeClient() {
        Config.load();
        openHud = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.combatassist.hud",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_T,
                KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openHud.wasPressed()) {
                if (InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT)) {
                    client.setScreen(new HudScreen());
                }
            }
            if (client.player == null || client.world == null) return;
            if (client.currentScreen == null) {
                CombatHandler.tick(client);
                ToolHandler.tick(client);
            }
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.currentScreen != null) return;
            int on = Config.activeCount();
            if (on == 0) return;
            ctx.fill(8, 8, 132, 30, 0xB0121218);
            ctx.fill(8, 8, 10, 30, 0xFF35C46A);
            ctx.drawText(mc.textRenderer, "COMBAT ASSIST", 16, 12, 0xFF35C46A, false);
            ctx.drawText(mc.textRenderer, "активно: " + on + "   " + (Config.C.critMode ? "КРИТ" : "ОБЫЧН."),
                    16, 21, 0xFFCFCFDA, false);
        });
    }
}
