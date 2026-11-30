package com.example.combatassist;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;

public final class ToolHandler {
    private ToolHandler() {}

    public static void tick(MinecraftClient mc) {
        if (!Config.C.autoTool) return;
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.interactionManager == null) return;
        if (!mc.options.attackKey.isPressed()) return;
        if (!(mc.crosshairTarget instanceof BlockHitResult bhr)) return;

        BlockState state = mc.world.getBlockState(bhr.getBlockPos());
        if (state.isAir()) return;

        float best = p.getMainHandStack().getMiningSpeedMultiplier(state);
        int bestSlot = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack s = p.getInventory().getStack(i);
            if (s.isEmpty()) continue;
            float sp = s.getMiningSpeedMultiplier(state);
            if (sp > best + 0.01f) { best = sp; bestSlot = i; }
        }
        if (bestSlot >= 0 && p.getInventory().getSelectedSlot() != bestSlot) {
            p.getInventory().setSelectedSlot(bestSlot);
            mc.interactionManager.syncSelectedSlot();
        }
    }
}
