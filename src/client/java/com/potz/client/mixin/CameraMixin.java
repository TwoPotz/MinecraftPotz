package com.potz.client.mixin;

import com.potz.client.VfxClient;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sacudida de cámara en los impactos fuertes. */
@Mixin(Camera.class)
abstract class CameraMixin {
	@Shadow private float xRot;
	@Shadow private float yRot;
	@Shadow protected abstract void setRotation(float y, float x);
	@Inject(method = "alignWithEntity", at = @At("TAIL"))
	private void potz$shake(float partial, CallbackInfo ci) { float[] s = VfxClient.shake(partial); if (s != null) this.setRotation(this.yRot + s[0], this.xRot + s[1]); }
}
