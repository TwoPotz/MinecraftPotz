package com.potz.client.mixin;

import com.potz.client.BossHud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.world.BossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Marco propio para las barras de los jefes del mod. */
@Mixin(BossHealthOverlay.class)
abstract class BossBarMixin {
	@Inject(method = "extractBar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/world/BossEvent;)V", at = @At("HEAD"), cancellable = true, require = 0)
	private void potz$bar(GuiGraphicsExtractor g, int x, int y, BossEvent e, CallbackInfo ci) { if (BossHud.draw(g, x, y, e)) ci.cancel(); }
}
