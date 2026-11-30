package com.example.combatassist;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

import java.util.function.Predicate;

public final class CombatHandler {
    private static final double MELEE_RANGE = 3.0;
    private static final double SPEAR_RANGE = 4.6;

    private CombatHandler() {}

    public static void tick(MinecraftClient mc) {
        if (!Config.C.autoAttack) return;
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.interactionManager == null) return;
        if (p.getAttackCooldown() < 0.98f) return;

        double reach = Config.C.autoSpear ? SPEAR_RANGE : MELEE_RANGE;
        LivingEntity target = findTarget(mc, p, reach);
        if (target == null) {
            if (Config.C.critMode && p.isOnGround() && findTarget(mc, p, MELEE_RANGE) != null) p.jump();
            return;
        }

        double dist = p.distanceTo(target);

        if (Config.C.maceSmash && p.fallDistance > 3.0 && p.getVelocity().y < -0.15) {
            select(mc, p, findSlot(p, s -> id(s).endsWith("_mace") || id(s).equals("mace")));
        } else if (dist > MELEE_RANGE) {
            if (!Config.C.autoSpear) return;
            int spear = findSlot(p, s -> id(s).endsWith("_spear"));
            if (spear < 0) return;
            select(mc, p, spear);
        } else if (shielding(target) && Config.C.shieldBreak && Config.C.autoAxe) {
            select(mc, p, findSlot(p, s -> id(s).endsWith("_axe")));
        }

        if (Config.C.critMode) {
            boolean falling = !p.isOnGround() && p.getVelocity().y < -0.05;
            if (!falling) {
                if (p.isOnGround()) p.jump();
                return;
            }
        }

        look(p, target);
        mc.doAttack();
        p.swingHand(Hand.MAIN_HAND);
    }

    private static boolean shielding(LivingEntity e) {
        if (!(e instanceof PlayerEntity pl)) return false;
        return pl.isBlocking() || (pl.isUsingItem() && pl.getActiveItem().isOf(Items.SHIELD));
    }

    private static String id(ItemStack s) {
        return Registries.ITEM.getId(s.getItem()).getPath();
    }

    private static int findSlot(ClientPlayerEntity p, Predicate<ItemStack> want) {
        for (int i = 0; i < 9; i++) if (want.test(p.getInventory().getStack(i))) return i;
        return -1;
    }

    private static void select(MinecraftClient mc, ClientPlayerEntity p, int slot) {
        if (slot < 0 || p.getInventory().getSelectedSlot() == slot) return;
        p.getInventory().setSelectedSlot(slot);
        mc.interactionManager.syncSelectedSlot();
    }

    private static void look(ClientPlayerEntity p, Entity t) {
        Vec3d eye = p.getEyePos();
        Vec3d tp = t.getPos().add(0, t.getHeight() * 0.6, 0);
        double dx = tp.x - eye.x, dy = tp.y - eye.y, dz = tp.z - eye.z;
        double flat = Math.sqrt(dx * dx + dz * dz);
        p.setYaw((float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0));
        p.setPitch((float) -Math.toDegrees(Math.atan2(dy, flat)));
    }

    private static LivingEntity findTarget(MinecraftClient mc, ClientPlayerEntity p, double range) {
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        Vec3d look = p.getRotationVec(1.0f);
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || le == p || !le.isAlive()) continue;
            if (Config.C.playersOnly && !(le instanceof PlayerEntity)) continue;
            double d = p.distanceTo(le);
            if (d > range) continue;
            Vec3d dir = le.getPos().add(0, le.getHeight() * 0.5, 0).subtract(p.getEyePos()).normalize();
            if (dir.dotProduct(look) < 0.86) continue;
            if (d < bestDist) { bestDist = d; best = le; }
        }
        return best;
    }
}
