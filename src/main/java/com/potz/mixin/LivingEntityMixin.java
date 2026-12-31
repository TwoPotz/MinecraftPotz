package com.potz.mixin;

import com.potz.Stats;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Todo daño pasa por aquí una vez: ajustes, dificultad, joyas y talentos. */
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
	@ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
	private float potz$scale(float damage, ServerLevel level, DamageSource source) { return Stats.scale((LivingEntity) (Object) this, source, damage); }
}
