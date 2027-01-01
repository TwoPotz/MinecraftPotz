package com.potz.mixin;

import com.potz.Ward;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Zonas seguras: se anota qué entidad está actuando para saber quién toca cada bloque. */
@Mixin(net.minecraft.server.level.ServerLevel.class)
abstract class WardTickMixin {
	@Inject(method = {"tickNonPassenger", "tickPassenger"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;commonTick()V"))
	private void potz$begin(CallbackInfo ci, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true, name = "entity") net.minecraft.world.entity.Entity e) { Ward.begin(e); }
	@Inject(method = {"tickNonPassenger", "tickPassenger"}, at = @At("RETURN"))
	private void potz$end(CallbackInfo ci) { Ward.end(); }
}
