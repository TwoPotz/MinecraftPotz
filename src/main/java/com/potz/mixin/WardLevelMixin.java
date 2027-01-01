package com.potz.mixin;

import com.potz.Ward;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.world.level.Level.class)
abstract class WardLevelMixin {
	@Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("HEAD"), cancellable = true)
	private void potz$set(net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState s, int f, int n, CallbackInfoReturnable<Boolean> ci) { if (Ward.refuse((net.minecraft.world.level.Level) (Object) this, p)) ci.setReturnValue(false); }
	@Inject(method = "destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z", at = @At("HEAD"), cancellable = true)
	private void potz$destroy(net.minecraft.core.BlockPos p, boolean drop, net.minecraft.world.entity.Entity by, int n, CallbackInfoReturnable<Boolean> ci) { if (Ward.refuse((net.minecraft.world.level.Level) (Object) this, p)) ci.setReturnValue(false); }
}
