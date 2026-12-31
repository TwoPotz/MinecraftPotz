package com.potz.client.mixin;

import com.potz.client.Plaque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Los logros del mod salen como placa; el resto de avisos sigue igual. */
@Mixin(ToastManager.class)
abstract class ToastManagerMixin {
	@Inject(method = "addToast", at = @At("HEAD"), cancellable = true, require = 0)
	private void potz$plaque(Toast t, CallbackInfo ci) { if (Plaque.take(t)) ci.cancel(); }
	@Inject(method = "extractRenderState", at = @At("TAIL"), require = 0)
	private void potz$draw(GuiGraphicsExtractor g, CallbackInfo ci) { if (!Minecraft.getInstance().gui.hud.isHidden()) Plaque.draw(g); }
	@Inject(method = "clear", at = @At("TAIL"), require = 0)
	private void potz$clear(CallbackInfo ci) { Plaque.clear(); }
}
