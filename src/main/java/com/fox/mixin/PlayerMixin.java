package com.fox.mixin;

import com.fox.FoxClient;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerEntity.class)
public class PlayerMixin {
    @Inject(method = "getAttackCooldownProgress", at = @At("RETURN"), cancellable = true)
    private void onCooldown(float baseTime, CallbackInfoReturnable<Float> cir) {
        if (FoxClient.KILL_AURA.enabled) {
            cir.setReturnValue(1.0F);
        }
    }
}
