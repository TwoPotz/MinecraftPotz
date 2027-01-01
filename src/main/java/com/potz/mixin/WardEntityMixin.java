package com.potz.mixin;

import com.potz.Ward;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Vale para todo lo que se puede romper a golpes: gente, animales, marcos, soportes, barcos y objetos sueltos. */
@Mixin(net.minecraft.world.entity.Entity.class)
abstract class WardEntityMixin {
	@Inject(method = "isInvulnerableToBase", at = @At("HEAD"), cancellable = true)
	private void potz$shield(net.minecraft.world.damagesource.DamageSource s, CallbackInfoReturnable<Boolean> ci) { if (Ward.shields((net.minecraft.world.entity.Entity) (Object) this, s)) ci.setReturnValue(true); }
}
