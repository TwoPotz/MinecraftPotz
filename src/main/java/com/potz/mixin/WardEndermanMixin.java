package com.potz.mixin;

import com.potz.Ward;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Si no pudo llevarse el bloque, el enderman no se queda con una copia. */
@Mixin(net.minecraft.world.entity.monster.Enderman.class)
abstract class WardEndermanMixin {
	@Inject(method = "setCarriedBlock", at = @At("HEAD"), cancellable = true)
	private void potz$carry(net.minecraft.world.level.block.state.BlockState s, CallbackInfo ci) { if (Ward.refused()) ci.cancel(); }
}
