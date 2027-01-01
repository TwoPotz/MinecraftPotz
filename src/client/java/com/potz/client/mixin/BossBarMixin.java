package com.potz.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.potz.client.BossHud;
import java.util.Collection;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Las barras del mod las pinta BossHud; las de los demás siguen igual. */
@Mixin(BossHealthOverlay.class)
abstract class BossBarMixin {
	@ModifyExpressionValue(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At(value = "INVOKE", target = "Ljava/util/Map;values()Ljava/util/Collection;"), require = 0)
	private Collection<LerpingBossEvent> potz$sift(Collection<LerpingBossEvent> all) { return BossHud.sift(all); }
	@Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At("RETURN"), require = 0)
	private void potz$bars(GuiGraphicsExtractor g, CallbackInfo ci) { BossHud.draw(g); }
}
