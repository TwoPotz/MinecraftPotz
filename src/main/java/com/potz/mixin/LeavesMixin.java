package com.potz.mixin;

import com.potz.Realms;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Las copas de un reino son decorado: si se pudren, la sala se deshace y se llena de brotes y palos por el suelo. Sirve para reinos ya generados. */
@Mixin(LeavesBlock.class)
public class LeavesMixin {
	@Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
	private void potz$keep(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) { if (Realms.of(level) >= 0) ci.cancel(); }
}
