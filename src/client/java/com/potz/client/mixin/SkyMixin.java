package com.potz.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.potz.client.OmenSky;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** El cielo, la niebla y la luz durante la Luna de Sangre, el Eclipse y la Lluvia de Estrellas. */
@Mixin(EnvironmentAttributeProbe.class)
abstract class SkyMixin {
	@ModifyReturnValue(method = "getValue", at = @At("RETURN"))
	private Object potz$omen(Object was, EnvironmentAttribute<?> a, float partial) { return OmenSky.tint(a, was); }
}
