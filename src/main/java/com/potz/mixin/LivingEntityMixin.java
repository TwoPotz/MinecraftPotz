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
	/** Entre todas las criaturas no pueden hacer rebotar a un jugador; si ya no queda aguante, el golpe duele pero no mueve ni frena. */
	@org.spongepowered.asm.mixin.injection.Inject(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V", at = @At("HEAD"), cancellable = true)
	private void potz$recoil(double power, double x, double z, DamageSource source, float damage, boolean effect, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) { if (source != null && source.getEntity() instanceof com.potz.PotzMob m && !m.spec.boss() && power > 0) { potz$part = com.potz.Footing.recoil((LivingEntity) (Object) this, m, power); if (potz$part <= 0) ci.cancel(); } else potz$part = source != null && source.getEntity() instanceof com.potz.PotzMob b ? com.potz.Footing.recoil((LivingEntity) (Object) this, b, power) : power; }
	@org.spongepowered.asm.mixin.Unique private double potz$part;
	@ModifyVariable(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getAttributeValue(Lnet/minecraft/core/Holder;)D"), ordinal = 0, argsOnly = true)
	private double potz$power(double power) { return potz$part; }
	@org.spongepowered.asm.mixin.injection.Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
	private void potz$ward(net.minecraft.world.effect.MobEffectInstance e, net.minecraft.world.entity.Entity by, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> ci) { if (by != null && com.potz.Ward.shields((LivingEntity) (Object) this, by)) ci.setReturnValue(false); }
}
