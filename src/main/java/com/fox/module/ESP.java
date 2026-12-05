package com.fox.module;

import com.fox.render.RenderUtils;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

import java.util.List;

public class ESP {
    public boolean enabled = false;
    public boolean box = true;
    public boolean skeleton = true;
    
    public void render(PlayerEntity player, World world, WorldRenderContext context) {
        if (!enabled) return;
        
        List<LivingEntity> entities = world.getEntitiesByClass(LivingEntity.class, player.getBoundingBox().expand(64), 
            entity -> entity != player && entity.isAlive() && (entity instanceof Monster || entity instanceof PlayerEntity)
        );
        
        for (LivingEntity entity : entities) {
            if (box) {
                RenderUtils.drawBox(entity.getBoundingBox(), 1.0f, 0.0f, 0.0f, 0.5f);
            }
            if (skeleton) {
                RenderUtils.drawSkeleton(entity, 1.0f, 0.0f, 0.0f, 1.0f);
            }
        }
    }
}
