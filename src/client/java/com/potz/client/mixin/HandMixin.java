package com.potz.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.potz.client.VfxClient;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** El gesto del conjuro en primera persona. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
abstract class HandMixin {
	@Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER))
	private void potz$gesture(PlayerRenderState ps, FirstPersonHandsAndItemsRenderState st, float partial, float xRot, InteractionHand hand, float attack, ItemStack item, float height, PoseStack pose, SubmitNodeCollector out, int light, CallbackInfo ci) {
		if (hand == InteractionHand.MAIN_HAND && ps.avatarRenderState != null && !item.isEmpty()) VfxClient.hand(pose, ps.avatarRenderState.mainArm);
	}
}
