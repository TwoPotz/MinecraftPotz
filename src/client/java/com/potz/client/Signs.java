package com.potz.client;

import static com.potz.client.Rescue.a;
import static com.potz.client.Rescue.band;
import static com.potz.client.Rescue.mix;
import static com.potz.client.Rescue.text;

import com.potz.Content;
import com.potz.Herald;
import com.potz.Herald.Sign;
import com.potz.Potz;
import java.util.ArrayDeque;
import java.util.Locale;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

/** Rótulos de ruina y horda: el emblema se enciende, el nombre se abre y las estrellas de dificultad caen una a una. */
final class Signs {
	/** De fácil a pesadilla. */
	static final int[] HEAT = {0x8CF0A0, 0xFFE070, 0xFFA040, 0xFF5040, 0xD868FF};
	private static final int PALE = 0xFFF4DC, IN = 900, STAR = 190, OUT = 700;
	private static final Identifier FULL = Veil.tex("star"), RIM = Veil.tex("star_rim");
	private static final ArrayDeque<Sign> QUEUE = new ArrayDeque<>();
	private static Sign now; private static long start; private static int rung;
	private Signs() { }

	static void register() {
		ClientPlayNetworking.registerGlobalReceiver(Sign.TYPE, (s, c) -> { if (QUEUE.size() > 2) QUEUE.poll(); QUEUE.add(s); });
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Potz.id("sign"), (g, d) -> draw(g));
	}
	private static void play(SoundEvent s, float pitch, float vol) { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s, pitch, vol)); }

	private static void draw(GuiGraphicsExtractor g) {
		if (Minecraft.getInstance().player == null) { QUEUE.clear(); now = null; return; } long ms = Util.getMillis();
		if (now == null) { if (QUEUE.isEmpty()) return; now = QUEUE.poll(); start = ms; rung = 0; if (Hud.Piece.SIGN.on) play(now.kind() == Herald.HORDE ? SoundEvents.WARDEN_HEARTBEAT : SoundEvents.AMETHYST_BLOCK_RESONATE, .7f, 1); }
		long t = ms - start, hold = IN + STAR * 5L + (QUEUE.isEmpty() ? 2600 : 1100); if (t > hold + OUT) { now = null; return; } if (!Hud.Piece.SIGN.on) return;
		int all = (now.stars() + 1) / 2, fell = Mth.clamp((int) ((t - IN) / STAR + 1), 0, all); if (t >= IN && fell > rung) { rung = fell; play(now.kind() == Herald.HORDE ? SoundEvents.ANVIL_LAND : SoundEvents.AMETHYST_BLOCK_CHIME, now.kind() == Herald.HORDE ? .5f + rung * .06f : .7f + rung * .14f, now.kind() == Herald.HORDE ? .22f : .8f); }
		Sign s = now; float out = Mth.clamp((t - hold) / (float) OUT, 0, 1); if (s.kind() == Herald.HORDE || s.kind() == Herald.LOST) edge(g, s.rgb(), Math.max(0, 1 - t / 1400f) * .55); Hud.Piece.SIGN.at(g, () -> paint(g, s, t, 1 - out * out));
	}
	/** Un destello del color del rótulo por los bordes. */
	private static void edge(GuiGraphicsExtractor g, int rgb, double v) { if (v < .02) return; int w = g.guiWidth(), h = g.guiHeight(); g.fillGradient(0, 0, w, h / 3, a(v, rgb), a(0, rgb)); g.fillGradient(0, h - h / 3, w, h, a(0, rgb), a(v, rgb)); }

	static boolean showing() { return now != null && Hud.Piece.SIGN.on; }
	static void sample(GuiGraphicsExtractor g) { paint(g, new Sign(Herald.PLACE, Component.translatable("potz.sign.ruin"), Component.translatable("dungeon.potz.4"), Component.translatable("potz.sign.boss", Component.translatable("entity.potz." + com.potz.Ruins.get(4).boss())), 6, com.potz.Ruins.get(4).color(), new ItemStack(Content.item("sigil_" + com.potz.Ruins.get(4).boss()))), 5000, 1); }

	/** {@code t}: milisegundos desde que salió; {@code alpha}: lo que queda al irse. */
	private static void paint(GuiGraphicsExtractor g, Sign s, long t, float alpha) {
		Font f = Minecraft.getInstance().font; float in = Mth.clamp(t / (float) IN, 0, 1), e = 1 - (float) Math.pow(1 - in, 3), al = Math.min(1, in * 2) * alpha, clock = t / 1000f; boolean war = s.kind() == Herald.HORDE; int rgb = mix(s.rgb() & 0xFFFFFF, 0xFFFFFF, .18f), half = (int) (150 * e), name = s.stars() > 0 ? 62 : 64;
		float jolt = war && t < 700 ? (float) (Math.sin(t / 19.0) * 3 * (1 - t / 700f)) : 0; g.pose().pushMatrix(); g.pose().translate(jolt, 0);
		band(g, 0, 40, half, 64, .74 * al, 0x08060C); band(g, 0, 40, half, 1, al, rgb); band(g, 0, 103, half, 1, al, rgb);
		// emblema: aro que gira, rayos si se ganó, tajos cruzados si es guerra
		Veil.shine(g, Veil.GLOW, 0, 20, 110, 0, rgb, .5 * al); if (war) for (int i = -1; i <= 1; i += 2) { g.pose().pushMatrix(); g.pose().translate(0, 20); g.pose().rotate(i * .62f); g.fillGradient(-1, (int) (-30 * e), 1, (int) (30 * e), a(al, 0xFFFFFF), a(al * .8, rgb)); g.pose().popMatrix(); }
		Veil.shine(g, s.kind() == Herald.WON ? Veil.FLARE : Veil.SEAL, 0, 20, s.kind() == Herald.WON ? 96 : 42 + 30 * (1 - e), clock * (war ? -.5f : .25f), rgb, .85 * al); float pop = 1.5f + 1.2f * (1 - Mth.clamp(t / 420f, 0, 1)); if (al > .3f) { g.pose().pushMatrix(); g.pose().translate(0, 20); g.pose().scale(pop, pop); g.item(s.icon(), -8, -8); g.pose().popMatrix(); }
		spaced(g, f, s.over().getString(), 0, 47, .8f, 2, a(al, rgb), 280); spaced(g, f, s.name().getString(), 0, name, 2, 1 + 7 * (1 - e), a(al, mix(PALE, 0xFFFFFF, 1 - in)), 290); Veil.rule(g, 0, name + 10, (int) (104 * e), rgb, al);
		float late = Mth.clamp((t - IN * .7f) / 500f, 0, 1) * alpha;
		if (s.stars() > 0) { int word = Herald.word(s.stars()), hot = HEAT[word]; String w = I18n.get("potz.sign.level." + word).toUpperCase(Locale.ROOT); int ww = f.width(w), x = -(60 + 6 + ww) / 2; stars(g, x + 30, 81, s.stars(), 11, a(alpha, hot), (t - IN) / (float) STAR, clock); g.text(f, w, x + 66, 77, a(late, hot)); text(g, f, s.under().getString(), 0, 94, 1, a(late, PALE), 280); }
		else text(g, f, s.under().getString(), 0, 86, 1, a(late, PALE), 280); g.pose().popMatrix();
	}

	/** Cinco estrellas centradas en x. {@code n}: medias encendidas; {@code fell}: cuántas han caído ya. */
	static void stars(GuiGraphicsExtractor g, float x, float y, int n, float size, int argb, float fell, float clock) {
		float al = (argb >>> 24) / 255f; if (al <= 0) al = 1; int rgb = argb & 0xFFFFFF;
		for (int i = 0; i < 5; i++) { float q = Mth.clamp(fell - i, 0, 1), cx = x + (i - 2) * size * 1.1f; int part = Mth.clamp(n - i * 2, 0, 2); star(g, RIM, cx, y, size, 64, a(al * .8, 0x6A6478)); if (part == 0 || q <= 0) continue; float z = size * (1 + 1.4f * (1 - q)); if (q < 1) Veil.shine(g, Veil.FLARE, cx, y, size * 4 * (1 - q) + size, 0, rgb, q); Veil.shine(g, Veil.GLOW, cx, y, size * 2.2f, 0, rgb, (.28 + .1 * Math.sin(clock * 3 + i)) * al); star(g, FULL, cx, y, z, part * 32, a(al * q, rgb)); }
	}
	private static void star(GuiGraphicsExtractor g, Identifier t, float x, float y, float size, int wide, int argb) { if ((argb >>> 24) < 8) return; g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().scale(size / 64, size / 64); g.blit(RenderPipelines.GUI_TEXTURED, t, -32, -32, 0, 0, wide, 64, 64, 64, argb); g.pose().popMatrix(); }
	/** Mayúsculas separadas; {@code gap}: hueco entre letras. */
	static void spaced(GuiGraphicsExtractor g, Font f, String s, float x, float y, float size, float gap, int argb, int max) {
		if ((argb >>> 24) < 8) return; s = s.toUpperCase(Locale.ROOT); int n = s.codePointCount(0, s.length()); float full = f.width(s) + (n - 1) * gap; size = Math.min(size, max / Math.max(1, f.width(s) + n - 1f)); g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().scale(size, size); float at = -full / 2;
		for (int i = 0; i < s.length(); ) { int c = s.codePointAt(i); String q = Character.toString(c); g.pose().pushMatrix(); g.pose().translate(at, 0); g.text(f, q, 0, -4, argb); g.pose().popMatrix(); at += f.width(q) + gap; i += Character.charCount(c); } g.pose().popMatrix();
	}
}
