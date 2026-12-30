package com.potz.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PotzState extends LivingEntityRenderState {
	/** Memoria de animación de la criatura dibujada; {@code birth} baja de 1 a 0 mientras un jefe despierta. */
	Rig rig;
	float birth;
	boolean hidden;
}
