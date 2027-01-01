package com.potz.mixin;

import com.potz.Ward;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** El fuego no consume ni se propaga dentro; una chimenea sigue ardiendo. */
@Mixin(net.minecraft.world.level.block.FireBlock.class)
abstract class WardFireMixin {
	@Inject(method = "checkBurnOut", at = @At("HEAD"), cancellable = true)
	private void potz$burn(net.minecraft.world.level.Level l, net.minecraft.core.BlockPos p, int c, net.minecraft.util.RandomSource r, int a, CallbackInfo ci) { if (Ward.safe(l, p)) ci.cancel(); }
	@Inject(method = "getIgniteOdds(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)I", at = @At("HEAD"), cancellable = true)
	private void potz$spread(net.minecraft.world.level.LevelReader l, net.minecraft.core.BlockPos p, CallbackInfoReturnable<Integer> ci) { if (l instanceof net.minecraft.server.level.ServerLevel s && Ward.safe(s, p)) ci.setReturnValue(0); }
}
