package com.fox.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Comparator;
import java.util.List;

public class KillAura {
    public boolean enabled = false;
    public boolean onlyCrits = true;
    public double range = 4.0;

    public void tick(PlayerEntity player, World world) {
        if (!enabled || player == null || world == null) return;

        // Only target other real players; never mobs, spectators, or creative players.
        List<PlayerEntity> targets = world.getEntitiesByClass(
            PlayerEntity.class,
            player.getBoundingBox().expand(range),
            target -> target != player
                && target.isAlive()
                && !target.isSpectator()
                && !target.isCreative()
                && player.squaredDistanceTo(target) <= range * range
        );

        PlayerEntity target = targets.stream()
            .min(Comparator.comparingDouble(player::squaredDistanceTo))
            .orElse(null);

        if (target == null) return;

        // Aim at the target's upper body so the attack does not depend on the user's crosshair.
        aimAt(player, target);

        // Wait for the normal attack cooldown instead of faking a fully charged hit.
        if (player.getAttackCooldownProgress(0.5f) < 1.0f) return;

        if (onlyCrits && !canCritNow(player)) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.interactionManager == null) return;

        client.interactionManager.attackEntity(player, target);
        player.swingHand(Hand.MAIN_HAND);
    }

    private void aimAt(PlayerEntity player, PlayerEntity target) {
        Vec3d from = player.getEyePos();
        Vec3d to = target.getPos().add(0.0, target.getHeight() * 0.85, 0.0);
        Vec3d direction = to.subtract(from);

        double horizontal = Math.sqrt(direction.x * direction.x + direction.z * direction.z);
        float yaw = (float) (MathHelper.atan2(direction.z, direction.x) * (180.0 / Math.PI)) - 90.0f;
        float pitch = (float) (-(MathHelper.atan2(direction.y, horizontal) * (180.0 / Math.PI)));

        player.setYaw(yaw);
        player.setPitch(pitch);
    }

    private boolean canCritNow(PlayerEntity player) {
        return player.fallDistance > 0.0f
            && player.getVelocity().y < 0.0
            && !player.isOnGround()
            && !player.isSprinting()
            && !player.isClimbing()
            && !player.isTouchingWater()
            && !player.hasVehicle();
    }
}
