package com.potz.mixin;

import com.potz.Ward;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Dentro no nacen monstruos por su cuenta; un generador que el jugador tenga en su granja sí funciona. */
@Mixin(net.minecraft.world.entity.SpawnPlacements.class)
abstract class WardSpawnMixin {
	@Inject(method = "checkSpawnRules", at = @At("HEAD"), cancellable = true)
	private static void potz$spawn(net.minecraft.world.entity.EntityType<?> t, net.minecraft.world.level.ServerLevelAccessor l, net.minecraft.world.entity.EntitySpawnReason why, net.minecraft.core.BlockPos p, net.minecraft.util.RandomSource r, CallbackInfoReturnable<Boolean> ci) { if (t.getCategory() == net.minecraft.world.entity.MobCategory.MONSTER && why != net.minecraft.world.entity.EntitySpawnReason.SPAWNER && l instanceof net.minecraft.server.level.ServerLevel s && Ward.safe(s, p)) ci.setReturnValue(false); }
}
