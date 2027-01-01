package com.potz.mixin;

import com.potz.Revive;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Quien espera a que lo levanten está tumbado. */
@Mixin(Player.class)
abstract class PlayerMixin {
	@Inject(method = "getDesiredPose", at = @At("HEAD"), cancellable = true)
	private void potz$down(CallbackInfoReturnable<Pose> ci) { if (Revive.down((Player) (Object) this)) ci.setReturnValue(Pose.SWIMMING); }
}
