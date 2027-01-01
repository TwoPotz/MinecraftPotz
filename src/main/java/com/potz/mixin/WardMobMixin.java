package com.potz.mixin;

import com.potz.Ward;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.world.entity.Mob.class)
abstract class WardMobMixin {
	@Inject(method = "asValidTarget", at = @At("HEAD"), cancellable = true)
	private void potz$calm(net.minecraft.world.entity.LivingEntity t, CallbackInfoReturnable<net.minecraft.world.entity.LivingEntity> ci) { if (t != null && Ward.shields(t, (net.minecraft.world.entity.Mob) (Object) this)) ci.setReturnValue(null); }
}
