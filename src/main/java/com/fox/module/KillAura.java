package com.fox.module;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.List;

public class KillAura {
    public boolean enabled = false;
    public boolean onlyCrits = true;
    public double range = 4.0;

    public void tick(PlayerEntity player, World world) {
        if (!enabled) return;

        List<LivingEntity> targets = world.getEntitiesByClass(
            LivingEntity.class,
            player.getBoundingBox().expand(range),
            entity -> entity != player && entity.isAlive()
                && (entity instanceof Monster || entity instanceof PlayerEntity)
        ).stream().sorted((a, b) ->
            Float.compare(player.distanceTo(a), player.distanceTo(b))
        ).toList();

        for (LivingEntity target : targets) {
            if (onlyCrits && !canCrit(player)) {
                return;
            }

            // Do not swing until the vanilla attack cooldown is fully charged.
            if (player.getAttackCooldownProgress(0.5f) < 1.0f) {
                return;
            }

            player.attack(target);
            player.swingHand(Hand.MAIN_HAND);
            return;
        }
    }

    private boolean canCrit(PlayerEntity player) {
        return player.fallDistance > 0.0f
            && !player.isOnGround()
            && !player.isClimbing()
            && !player.isTouchingWater()
            && !player.hasVehicle();
    }
}
