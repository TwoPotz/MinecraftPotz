package com.potz.mixin;

import com.potz.Ward;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Ninguna explosión rompe ni prende bloques en una zona segura. */
@Mixin(net.minecraft.world.level.ServerExplosion.class)
abstract class WardExplosionMixin {
	@org.spongepowered.asm.mixin.Shadow public abstract net.minecraft.server.level.ServerLevel level();
	@com.llamalad7.mixinextras.injector.ModifyReturnValue(method = "calculateExplodedPositions", at = @At("RETURN"))
	private java.util.List<net.minecraft.core.BlockPos> potz$spare(java.util.List<net.minecraft.core.BlockPos> l) { if (l.stream().noneMatch(p -> Ward.safe(this.level(), p))) return l; java.util.List<net.minecraft.core.BlockPos> k = new java.util.ArrayList<>(l); k.removeIf(p -> Ward.safe(this.level(), p)); return k; }
}
