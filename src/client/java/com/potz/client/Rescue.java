package com.potz.client;

import com.potz.Potz;
import com.potz.Revive;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Letreros de rescate: marcador sobre cada caído, panel con la tecla y la cuenta atrás al llegar a su lado, y pantalla propia para quien espera en el suelo. */
public final class Rescue {
	private static final int RED = 0xFF4038, AMBER = 0xFFB040, GOLD = 0xFFD868, PALE = 0xFFF6DC;
	private record Seen(Revive.State s, String name) { }
	private static final Map<UUID, Seen> LAST = new HashMap<>();
	private static long flash; private static String cheer = "";
	private Rescue() { }

	static void register() { HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT, Potz.id("rescue"), (g, d) -> draw(g, d.getGameTimeDeltaPartialTick(true))); }

	private static void draw(GuiGraphicsExtractor g, float part) {
		Minecraft mc = Minecraft.getInstance(); LocalPlayer me = mc.player; if (me == null || mc.level == null) { LAST.clear(); return; } Font f = mc.font; int w = g.guiWidth(), h = g.guiHeight(); long ms = Util.getMillis(); Revive.State mine = Revive.state(me);
		Player near = null; for (Player p : mc.level.players()) { Revive.State s = Revive.state(p); Seen was = LAST.get(p.getUUID()); if (s != null) { LAST.put(p.getUUID(), new Seen(s, p.getName().getString())); if (p != me && p.distanceTo(me) < Revive.REACH && (near == null || p.distanceTo(me) < near.distanceTo(me))) near = p; }
			else if (was != null) { LAST.remove(p.getUUID()); if (p.isAlive() && was.s.help() >= Revive.RAISE - 6 && (p == me || was.s.helper() == me.getId())) { flash = ms; cheer = p == me ? I18n.get("potz.revive.back") : I18n.get("potz.revive.saved", was.name); } } }
		if (ms - flash < 1800) cheer(g, f, w, h, (ms - flash) / 1800f);
		if (mine != null) { fallen(g, f, w, h, mc, me, mine, part, ms); return; } if (me.isSpectator() || !me.isAlive()) return;
		if (!Hud.Piece.RESCUE.on) return;
		for (Player p : mc.level.players()) { Revive.State s = p == me ? null : Revive.state(p); if (s != null && p != near) marker(g, f, w, h, mc, me, p, s, part, ms); } if (near != null) { Player who = near; Hud.Piece.RESCUE.at(g, () -> panel(g, f, mc, who, Revive.state(who), part, ms)); }
	}

	// ---------------------------------------------------------------- piezas
	static int a(double alpha, int rgb) { return (int) (Mth.clamp(alpha, 0, 1) * 255) << 24 | rgb; }
	static int mix(int a, int b, float t) { int r = 0; for (int i = 0; i < 24; i += 8) r |= (int) Mth.lerp(t, a >> i & 255, b >> i & 255) << i; return r; }
	private static String key(Minecraft mc) { return mc.options.keyShift.isDefault() ? "SHIFT" : mc.options.keyShift.getTranslatedKeyMessage().getString().toUpperCase(Locale.ROOT); }
	private static float left(Revive.State s, float part) { return Math.max(0, s.left() - (s.help() > 0 ? 0 : part)); }
	/** Late más deprisa cuanto menos queda. */
	private static float beat(float left, long ms) { double t = ms % (left < 100 ? 450 : left < 200 ? 700 : 1000) / 1000.0; return (float) Math.exp(-t * 6); }
	/** Texto centrado a cualquier escala; encoge si no cabe. */
	static void text(GuiGraphicsExtractor g, Font f, String s, float x, float y, float k, int argb, int max) { if ((argb >>> 24) < 8) return; k = Math.min(k, max / (float) Math.max(1, f.width(s))); g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().scale(k, k); g.text(f, s, -f.width(s) / 2, -4, argb); g.pose().popMatrix(); }
	/** Aro de muescas: las encendidas son lo que queda. */
	private static void ring(GuiGraphicsExtractor g, float x, float y, int r, int thick, float full, int rgb, float glow) {
		int n = r * 3; for (int i = 0; i < n; i++) { boolean on = i < full * n; boolean tip = on && i + 1 >= full * n; g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().rotate((float) (i * Math.PI * 2 / n)); g.fill(-1, -r - 1, 1, -r + thick + 1, 0xA0080508); if (on) { g.fill(-1, -r, 1, -r + thick, a(1, tip ? 0xFFFFFF : mix(rgb, 0xFFFFFF, glow * .5f))); if (glow > .05f) g.fill(-1, -r - 3, 1, -r, a(glow * .5, rgb)); } else g.fill(-1, -r + 1, 1, -r + thick - 1, 0x50FFFFFF); g.pose().popMatrix(); }
	}
	private static void disc(GuiGraphicsExtractor g, int x, int y, int r, int argb) { for (int i = -r; i < r; i++) { int q = (int) Math.sqrt(r * r - (i + .5) * (i + .5)); g.fill(x - q, y + i, x + q, y + i + 1, argb); } }
	/** Franja que se desvanece hacia los lados. */
	static void band(GuiGraphicsExtractor g, int x, int y, int half, int h, double alpha, int rgb) { int n = 24; for (int i = 0; i < n; i++) { int q = half * i / n, e = half * (i + 1) / n, c = a(alpha * (1 - Math.pow(i / (double) n, 2)), rgb); g.fill(x + q, y, x + e, y + h, c); g.fill(x - e, y, x - q, y + h, c); } }
	/** Tecla en relieve; pulsada, se hunde y brilla. Devuelve su ancho. */
	static int cap(GuiGraphicsExtractor g, Font f, String s, int x, int y, boolean down, float pulse) {
		int w = Math.max(18, f.width(s) + 10), d = down ? 2 : 0; if (!down) g.fill(x, y + 2, x + w, y + 16, 0xFF5A4A30); g.fill(x, y + d, x + w, y + 14 + d, 0xFF17111C); g.fill(x + 1, y + 1 + d, x + w - 1, y + 13 + d, down ? 0xFFFFD868 : a(1, mix(0xE8DCC4, 0xFFFFFF, pulse))); g.fill(x + 1, y + 11 + d, x + w - 1, y + 13 + d, down ? 0xFFC89028 : 0xFFB8A888); g.text(f, s, x + (w - f.width(s)) / 2, y + 3 + d, 0xFF1C1420, false); if (!down) g.outline(x - 2, y - 2, w + 4, 20, a(pulse * .8, GOLD)); return w;
	}
	static void bar(GuiGraphicsExtractor g, int x, int y, int w, int h, float k, int rgb, long ms) { g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xE0120C18); int q = Math.round(w * k); if (q <= 0) return; g.fillGradient(x, y, x + q, y + h, a(1, mix(rgb, 0xFFFFFF, .45f)), a(1, rgb)); int s = (int) (ms / 6 % (w + 30)) - 15; for (int i = -7; i <= 7; i++) if (s + i >= 0 && s + i < q) g.fill(x + s + i, y, x + s + i + 1, y + h, a(.55 * (1 - Math.abs(i) / 8.0), 0xFFFFFF)); g.fill(x + q - 1, y - 1, x + q + 1, y + h + 1, 0xFFFFFFFF); }

	static Revive.State sample() { return new Revive.State(260, 400, 24, -1); }
	// ---------------------------------------------------------------- escenas
	/** Sobre el caído; si no se le ve, pegado al borde de la pantalla en su dirección. */
	private static void marker(GuiGraphicsExtractor g, Font f, int w, int h, Minecraft mc, LocalPlayer me, Player p, Revive.State s, float part, long ms) {
		Vec3 at = p.getPosition(part).add(0, 1.5, 0), n = mc.gameRenderer.projectPointToScreen(at); var cam = mc.gameRenderer.mainCamera(); boolean back = at.subtract(cam.position()).dot(new Vec3(cam.forwardVector())) <= 0; double nx = back ? -n.x : n.x, ny = back ? -n.y : n.y; boolean out = back || Math.abs(nx) > .86 || Math.abs(ny) > .7;
		if (out) { double k = Math.max(Math.abs(nx) / .86, Math.abs(ny) / .7); if (k < 1e-4) { ny = -.7; k = 1; } nx /= k; ny /= k; } int x = (int) ((nx + 1) / 2 * w), y = (int) ((1 - ny) / 2 * h); float left = left(s, part), beat = beat(left, ms); boolean help = s.help() > 0; int rgb = help ? GOLD : mix(RED, AMBER, left / s.total());
		if (!out) for (int i = 0; i < 3; i++) g.fill(x - 2 + i, y + 19 + i, x + 3 - i, y + 20 + i, a(1, rgb)); disc(g, x, y, 13, 0xB0100810); ring(g, x, y, 15, 4, help ? s.help() / (float) Revive.RAISE : left / s.total(), rgb, beat); text(g, f, String.valueOf(Mth.ceil(left / 20)), x, y, 1.3f + beat * .25f, a(1, PALE), 40);
		if (out) { double l = Math.max(1e-4, Math.hypot(nx * w, ny * h)); g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().rotate((float) Math.atan2(-ny * h / l, nx * w / l)); for (int i = 0; i < 5; i++) g.fill(21 + i, -5 + i, 22 + i, 5 - i, a(.6 + beat * .4, rgb)); g.pose().popMatrix(); }
		int ty = out && y > h / 2 ? y - 38 : y + 27; int tw = Math.min(50, Math.max(f.width(p.getName()), 30) / 2) + 4, tx = Mth.clamp(x, tw, w - tw); text(g, f, p.getName().getString(), tx, ty, 1, a(1, 0xFFFFFF), 100); text(g, f, help ? I18n.get("potz.revive.raising") : I18n.get("potz.revive.far", (int) p.distanceTo(me)), tx, ty + 10, 1, a(1, rgb), 100);
	}

	/** A su lado: quién es, qué tecla y cuánto queda. */
	static void panel(GuiGraphicsExtractor g, Font f, Minecraft mc, Player p, Revive.State s, float part, long ms) {
		boolean help = s.help() > 0; float left = left(s, part), beat = beat(left, ms), k = Mth.clamp((s.help() + (help ? part : 0)) / Revive.RAISE, 0, 1); int rgb = help ? GOLD : mix(RED, AMBER, left / s.total()), x = 0, y = 0, half = Math.min(170, g.guiWidth() / 2 - 4);
		band(g, x, y, half, 56, .78, 0x0E0812); band(g, x, y, half, 1, 1, rgb); band(g, x, y + 55, half, 1, 1, rgb); if (help) band(g, x, y + 1, (int) (half * k), 54, .22 + beat * .1, GOLD);
		int cx = x - 76; ring(g, cx, y + 28, 21, 5, left / s.total(), mix(RED, AMBER, left / s.total()), help ? 0 : beat); text(g, f, String.valueOf(Mth.ceil(left / 20)), cx, y + 26, 2 + (help ? 0 : beat * .35f), a(1, PALE), 34); text(g, f, I18n.get("potz.revive.sec"), cx, y + 38, .6f, a(.8, PALE), 30);
		int tx = x + 26; text(g, f, I18n.get("potz.revive.raise", p.getName().getString()).toUpperCase(Locale.ROOT), tx, y + 11, 1.3f, a(1, help ? GOLD : 0xFFFFFF), 150);
		String key = key(mc), hint = I18n.get(help ? "potz.revive.hold.on" : "potz.revive.hold"); int cw = Math.max(18, f.width(key) + 10), all = cw + 6 + f.width(hint); float fit = Math.min(1, 156f / all); g.pose().pushMatrix(); g.pose().translate(tx - all * fit / 2, y + 21); g.pose().scale(fit, fit); cap(g, f, key, 0, 0, mc.options.keyShift.isDown() || help, .5f + .5f * Mth.sin(ms / 160f)); g.text(f, hint, cw + 6, 4, a(1, help ? GOLD : PALE)); g.pose().popMatrix(); bar(g, tx - 72, y + 44, 144, 5, k, GOLD, ms);
	}

	/** Quien espera: la vista se cierra en rojo al ritmo del corazón, y se vuelve dorada cuando alguien lo levanta. */
	private static void fallen(GuiGraphicsExtractor g, Font f, int w, int h, Minecraft mc, LocalPlayer me, Revive.State s, float part, long ms) {
		boolean help = s.help() > 0; float left = left(s, part), beat = beat(left, ms), k = Mth.clamp((s.help() + (help ? part : 0)) / Revive.RAISE, 0, 1); int dark = help ? 0xB87818 : 0x8C0A10, rgb = help ? GOLD : mix(RED, AMBER, left / s.total()); double v = .5 + beat * .3 + (1 - left / s.total()) * .2;
		g.fillGradient(0, 0, w, h / 3, a(v, dark), a(0, dark)); g.fillGradient(0, h - h / 3, w, h, a(0, dark), a(v, dark)); int side = w / 5, n = 30; for (int i = 0; i < n; i++) { int c = a(v * .8 * Math.pow(1 - i / (double) n, 1.6), dark), x0 = side * i / n, x1 = side * (i + 1) / n; g.fill(x0, 0, x1, h, c); g.fill(w - x1, 0, w - x0, h, c); }
		int x = w / 2, y = h / 2 - 4; text(g, f, I18n.get(help ? "potz.revive.up" : "potz.revive.title").toUpperCase(Locale.ROOT), x, y - 62, 3 + beat * .12f, a(1, help ? GOLD : 0xFF5048), w - 30); band(g, x, y - 46, 110, 1, 1, rgb);
		band(g, x, y + 40, Math.min(190, w / 2 - 4), 34, .6, 0x0E0812); disc(g, x, y, 24, 0x90100810); ring(g, x, y, 30, 6, left / s.total(), mix(RED, AMBER, left / s.total()), help ? 0 : beat); if (help) ring(g, x, y, 38, 4, k, GOLD, .6f); text(g, f, String.valueOf(Mth.ceil(left / 20)), x, y, 3 + beat * .4f, a(1, PALE), 46);
		Player who = help && mc.level.getEntity(s.helper()) instanceof Player q ? q : null, near = null; for (Player p : mc.level.players()) if (p != me && p.isAlive() && !p.isSpectator() && Revive.state(p) == null && (near == null || p.distanceTo(me) < near.distanceTo(me))) near = p;
		if (who != null) { text(g, f, I18n.get("potz.revive.by", who.getName().getString()), x, y + 52, 1.3f, a(1, GOLD), w - 30); bar(g, x - 80, y + 64, 160, 5, k, GOLD, ms); } else { text(g, f, I18n.get("potz.revive.wait", key(mc)), x, y + 46, 1, a(1, PALE), w - 30); if (near != null) text(g, f, I18n.get("potz.revive.near", near.getName().getString(), (int) near.distanceTo(me)), x, y + 59, 1, a(1, AMBER), w - 30); }
	}

	private static void cheer(GuiGraphicsExtractor g, Font f, int w, int h, float t) {
		double v = Math.pow(1 - t, 2); g.fill(0, 0, w, h, a(v * .45 * Math.max(0, 1 - t * 2.5), PALE)); g.fillGradient(0, 0, w, h / 3, a(v * .7, GOLD), a(0, GOLD)); g.fillGradient(0, h - h / 3, w, h, a(0, GOLD), a(v * .7, GOLD)); double s = Mth.clamp((1 - t) * 3, 0, 1); int y = h / 3; band(g, w / 2, y - 14, (int) (150 * Math.min(1, t * 6)), 28, .6 * s, 0x1A1008); text(g, f, cheer.toUpperCase(Locale.ROOT), w / 2f, y, 2 + .8f * (float) Math.exp(-t * 14), a(s, GOLD), w - 40);
	}
}
