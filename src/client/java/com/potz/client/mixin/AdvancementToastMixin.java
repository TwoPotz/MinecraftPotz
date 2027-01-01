package com.potz.client.mixin;

import com.potz.client.Plaque;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Apunta qué logro lleva cada aviso. */
@Mixin(AdvancementToast.class)
abstract class AdvancementToastMixin {
	@Inject(method = "<init>", at = @At("TAIL"), require = 0)
	private void potz$remember(AdvancementHolder a, CallbackInfo ci) { Plaque.remember(this, a); }
}
