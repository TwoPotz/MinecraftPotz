package com.potz.client;

import com.potz.Potz;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

/** Placa grande de logro: baja desde arriba, se abre desde el centro, un brillo recorre el marco y se recoge. */
public final class Plaque {
	private static final int W = 208, H = 44, IN = 620, OUT = 480;
	private static final Map<Object, AdvancementHolder> TOASTS = new WeakHashMap<>();
	private static final ArrayDeque<DisplayInfo> QUEUE = new ArrayDeque<>();
	private static DisplayInfo now;
	private static ItemStack icon = ItemStack.EMPTY;
	private static long start;
	private static float top = 6;

	/** El aviso de vanilla no enseña su logro: se apunta al crearlo. */
	public static void remember(Object toast, AdvancementHolder a) { if (a.id().getNamespace().equals(Potz.ID)) TOASTS.put(toast, a); }
	/** Verdadero si el aviso es del mod y pasa a ser placa. */
	public static boolean take(Object toast) { AdvancementHolder a = TOASTS.remove(toast); if (a == null || a.value().display().isEmpty()) return false; QUEUE.add(a.value().display().get()); return true; }
	/** Hasta dónde llega la placa, o 0 si no hay ninguna. */
	static int bottom(long ms) { return now == null ? 0 : Math.round(top) + H; }
	public static void clear() { QUEUE.clear(); now = null; }

	private static String kind(DisplayInfo d) { return d.type() == AdvancementType.CHALLENGE ? "challenge" : d.type() == AdvancementType.GOAL ? "goal" : "task"; }
	private static void play(SoundEvent s, float pitch, float vol) { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s, pitch, vol)); }

	public static void draw(GuiGraphicsExtractor g) {
		Minecraft mc = Minecraft.getInstance(); long ms = Util.getMillis();
		if (now == null) {
			if (QUEUE.isEmpty() || mc.player == null) return;
			now = QUEUE.poll(); icon = now.icon().create(); start = ms; top = BossHud.bottom(ms) + 5;
			switch (kind(now)) { case "challenge" -> play(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1, 1); case "goal" -> { play(SoundEvents.UI_TOAST_IN, .8f, 1); play(SoundEvents.PLAYER_LEVELUP, 1.1f, .55f); } default -> { play(SoundEvents.UI_TOAST_IN, 1, 1); play(SoundEvents.EXPERIENCE_ORB_PICKUP, .8f, .45f); } }
		}
		String kind = kind(now); boolean hard = kind.equals("challenge"); long t = ms - start;
		// con cola se acorta la espera para no acumular placas
		long hold = (long) ((hard ? 5200 : 3800) * mc.gui.toastManager().getNotificationDisplayTimeMultiplier() * (QUEUE.isEmpty() ? 1 : .6)), end = Math.max(IN, IN + hold);
		if (t >= end + OUT) { now = null; icon = ItemStack.EMPTY; return; }
		float in = Mth.clamp(t / (float) IN, 0, 1), out = Mth.clamp((t - end) / (float) OUT, 0, 1), e = 1 - (1 - in) * (1 - in) * (1 - in), o = out * out * (3 - 2 * out), a = Math.min(1, in * 2.2f) * (1 - o);
		top += (BossHud.bottom(ms) + 5 - top) * .12f; // si aparece una barra de jefe, la placa baja sin saltos
		float bounce = (float) Math.sin(in * Math.PI) * 3 * in, y = top - (1 - e) * (H + 14) + bounce - o * 18; int cut = Math.max(1, Math.round(W / 2f * Math.min(1, .18f + e * .85f)));
		float s = Math.min(1, (g.guiWidth() - 8) / (float) W);
		g.nextStratum(); g.pose().pushMatrix(); g.pose().translate(g.guiWidth() / 2f, y); g.pose().scale(s, s); g.pose().translate(-W / 2f, 0);
		g.enableScissor(W / 2 - cut, 0, W / 2 + cut, H);
		g.blitSprite(RenderPipelines.GUI_TEXTURED, Potz.id("plaque/" + kind), 0, 0, W, H, a);
		text(g, mc.font, hard, a * Mth.clamp((t - 260) / 320f, 0, 1));
		if (a > .35f) { float pop = 1.25f * (1 + .35f * (1 - Mth.clamp((t - 180) / 380f, 0, 1))); g.pose().pushMatrix(); g.pose().translate(22, 22); g.pose().scale(pop, pop); g.fakeItem(icon, -8, -8); g.pose().popMatrix(); }
		g.disableScissor(); shine(g, Potz.id("plaque/" + kind + "_glow"), t, a, hard, cut);
		g.pose().popMatrix();
	}

	private static void text(GuiGraphicsExtractor g, Font f, boolean hard, float a) {
		int al = Math.round(a * 255); if (al < 8) return;
		int gold = hard ? 0xFF9FB6 : now.type() == AdvancementType.GOAL ? 0xFFDF80 : 0xCFC2F0, room = W - 54; Component title = now.title();
		float k = Math.min(1, room / (float) Math.max(1, f.width(title)));
		g.pose().pushMatrix(); g.pose().translate(42, 9 + (1 - k) * 4); g.pose().scale(k, k); g.text(f, title, 0, 0, ARGB.color(al, gold), true); g.pose().popMatrix();
		var lines = f.split(now.description(), Math.round(room / .8f)); int n = Math.min(2, lines.size());
		for (int i = 0; i < n; i++) { FormattedCharSequence l = lines.get(i); g.pose().pushMatrix(); g.pose().translate(42, (n == 1 ? 26 : 22) + i * 8); g.pose().scale(.8f, .8f); g.text(f, l, 0, 0, ARGB.color(al, 0xEDE7F7), false); g.pose().popMatrix(); }
	}

	/** Franja de luz con bordes suaves que cruza el marco: una vez al entrar y luego cada par de segundos. */
	private static void shine(GuiGraphicsExtractor g, Identifier glow, long t, float a, boolean hard, int cut) {
		if (hard) { float pulse = .16f + .12f * Mth.sin(t / 260f); g.enableScissor(W / 2 - cut, 0, W / 2 + cut, H); g.blitSprite(RenderPipelines.GUI_TEXTURED, glow, 0, 0, W, H, pulse * a); g.disableScissor(); }
		float p = ((t - 350) % 2300) / 1150f; if (t < 350 || p > 1) return;
		int c = Math.round(-30 + p * (W + 60));
		for (int i = -4; i <= 4; i++) { int x0 = Math.max(W / 2 - cut, c + i * 6 - 3), x1 = Math.min(W / 2 + cut, c + i * 6 + 3); if (x1 <= x0) continue; g.enableScissor(x0, 0, x1, H); g.blitSprite(RenderPipelines.GUI_TEXTURED, glow, 0, 0, W, H, a * (1 - Math.abs(i) / 5f)); g.disableScissor(); }
	}
	private Plaque() { }
}
