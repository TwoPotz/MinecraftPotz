package com.potz.client;

import com.potz.Omen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Tiñe el cielo del mundo normal según el evento, entrando y saliendo en unos segundos. */
public final class OmenSky {
	/** Por evento: cielo, niebla, luz; y cuánto pesa cada uno. */
	private static final float[][][] LOOK = {null, {{.42f, .02f, .04f}, {.34f, .05f, .06f}, {1, .36f, .34f}}, {{.05f, .03f, .1f}, {.2f, .1f, .16f}, {.5f, .42f, .62f}}, {{.05f, .07f, .24f}, {.1f, .14f, .32f}, {.72f, .84f, 1}}};
	private static final float[] WEIGHT = {0, .85f, .9f, .6f};
	private static int kind, shown; private static float k;
	private OmenSky() { }

	static void register() {
		ClientPlayNetworking.registerGlobalReceiver(Omen.Sky.TYPE, (m, c) -> kind = Math.clamp(m.kind(), 0, 3)); ClientPlayConnectionEvents.DISCONNECT.register((h, c) -> { kind = shown = 0; k = 0; });
		ClientTickEvents.END_CLIENT_TICK.register(c -> { if (kind != 0 && k <= 0) shown = kind; k = Math.clamp(k + (kind == shown && kind != 0 ? .012f : -.012f), 0, 1); });
	}
	public static Object tint(EnvironmentAttribute<?> a, Object was) {
		if (k <= 0 || shown == 0) return was; Minecraft c = Minecraft.getInstance(); if (c.level == null || c.level.dimension() != Level.OVERWORLD) return was; float w = k * WEIGHT[shown];
		if (was instanceof Vector3fc v) { int i = a == EnvironmentAttributes.SKY_COLOR ? 0 : a == EnvironmentAttributes.FOG_COLOR ? 1 : a == EnvironmentAttributes.SKY_LIGHT_COLOR ? 2 : -1; if (i < 0) return was; float[] t = LOOK[shown][i]; return new Vector3f(v).lerp(new Vector3f(t[0], t[1], t[2]), w); }
		if (was instanceof Float f) { if (a == EnvironmentAttributes.STAR_BRIGHTNESS) return Math.max(f, shown == 1 ? 0 : k * (shown == 3 ? 1 : .7f)); if (a == EnvironmentAttributes.SKY_LIGHT_FACTOR && shown == 2) return f * (1 - .55f * k); } return was;
	}
}
