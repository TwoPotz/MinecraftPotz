package com.potz.client;

import static com.potz.client.Rescue.a;
import static com.potz.client.Rescue.band;
import static com.potz.client.Rescue.mix;
import static com.potz.client.Rescue.text;

import com.potz.Herald;
import com.potz.Potz;
import com.potz.PotzBoss;
import com.potz.Powers;
import com.potz.Ruins;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;

/** Barras de jefes, hordas y Torre: estrellas, vida con fases, postura y aviso del golpe que viene. */
public final class BossHud {
	private static final int[] LIGHT = {0xFF8AD0, 0x6CC4FF, 0xFF6A5A, 0x86F07A, 0xFFE070, 0xC68CFF, 0xF6F2FF}, DARK = {0x9C2070, 0x1C5AA8, 0x90141C, 0x1E7A2C, 0xB07410, 0x5A1E9C, 0x8A86A0};
	private static final int GOLD = 0xFFD860;
	private static final Map<UUID, Float> TRAIL = new HashMap<>();
	private static final List<BossEvent> MINE = new ArrayList<>();
	private static int others, bottom; private static long seen, last;

	/** Cuántas barras ajenas hay encima. */
	static int others() { return Util.getMillis() - seen < 200 ? others : 0; }
	/** Hasta dónde llegan las barras de jefe ahora mismo. */
	public static int bottom(long ms) { return ms - seen < 200 ? bottom : 0; }
	private static boolean mine(BossEvent e) { return e.getName().getContents() instanceof TranslatableContents c && (c.getKey().startsWith("entity.potz.") || c.getKey().startsWith("horde.potz.") || c.getKey().startsWith("potz.horde.")); }

	/** Aparta las nuestras; las demás las sigue pintando vanilla. */
	public static <T extends BossEvent> Collection<T> sift(Collection<T> all) {
		MINE.clear(); seen = Util.getMillis(); if (!Hud.Piece.BOSS.on) { others = all.size(); bottom = others * 19; return all; }
		List<T> rest = new ArrayList<>(); for (T e : all) if (mine(e)) MINE.add(e); else rest.add(e); others = rest.size(); bottom = others * 19; return rest;
	}
	public static void draw(GuiGraphicsExtractor g) {
		if (MINE.isEmpty()) return; long ms = Util.getMillis(); float dt = Math.min(100, ms - last) / 1000f; last = ms; if (TRAIL.size() > 32) TRAIL.clear(); int[] y = {0};
		Hud.Piece.BOSS.at(g, () -> { for (BossEvent e : MINE) { if (y[0] > g.guiHeight() / 3) break; y[0] += one(g, e, y[0], dt, ms); } }); float[] p = Hud.Piece.BOSS.spot(g); if (p[1] < g.guiHeight() / 4f) bottom = Math.max(bottom, Math.round(p[1] + y[0] * Hud.Piece.BOSS.size)); MINE.clear();
	}

	/** El jefe que lleva esa barra: el más cercano de su especie. */
	private static PotzBoss find(String id) { Minecraft mc = Minecraft.getInstance(); PotzBoss best = null; if (mc.level != null && mc.player != null) for (Entity e : mc.level.entitiesForRendering()) if (e instanceof PotzBoss b && b.spec.id().equals(id) && (best == null || b.distanceTo(mc.player) < best.distanceTo(mc.player))) best = b; return best; }
	private static int num(Object[] a, int i) { return i < a.length && a[i] instanceof Number n ? n.intValue() : 0; }

	private static int one(GuiGraphicsExtractor g, BossEvent e, int y, float dt, long ms) {
		TranslatableContents c = (TranslatableContents) e.getName().getContents(); String key = c.getKey(); Object[] arg = c.getArgs(); float p = Mth.clamp(e.getProgress(), 0, 1), trail = TRAIL.getOrDefault(e.getId(), p); trail = trail < p ? p : Math.max(p, trail - dt * .22f); TRAIL.put(e.getId(), trail); int k = e.getColor().ordinal();
		if (key.startsWith("entity.potz.")) { String id = key.substring(12); PotzBoss b = find(id); Ruins.Site s = Ruins.byBoss(id); int rank = 0; for (Component q : e.getName().getSiblings()) if (q.getContents() instanceof TranslatableContents t) rank = Math.max(rank, t.getKey().equals("potz.rank.heroic") ? 1 : t.getKey().equals("potz.rank.mythic") ? 2 : 0); return boss(g, e.getName(), y, p, trail, k, s == null ? 0 : Herald.stars(s, rank), b == null ? null : Plight.of(b), ms); }
		// potz.horde.bar: nombre, oleada, oleadas, estrellas; potz.horde.siege.bar: oleada, oleadas, estandarte, estrellas; potz.horde.tower: piso, estrellas
		int wave = key.endsWith("siege.bar") ? num(arg, 0) : key.endsWith("horde.bar") ? num(arg, 1) : 0, waves = key.endsWith("siege.bar") ? num(arg, 1) : key.endsWith("horde.bar") ? num(arg, 2) : 0, stars = key.endsWith("bar") ? num(arg, 3) : key.endsWith("tower") ? num(arg, 1) : 0;
		return horde(g, key.endsWith("horde.bar") && arg[0] instanceof Component n ? n : e.getName(), y, p, trail, k, stars, wave, waves, ms);
	}

	/** Lo que se sabe del combate: fase, postura, estado y golpe en camino (estilo y lo que falta, de 1 a 0). */
	private record Plight(int phase, float poise, int state, int style, float left) {
		static Plight of(PotzBoss b) { Powers.Power p = b.cast() == 0 ? null : b.casting(); int w = p == null ? 0 : b.windup(p); boolean warn = p != null && w >= 14 && b.castTicks < w && b.plight() != PotzBoss.DAZED; return new Plight(b.phase(), b.poised(), b.plight(), warn ? p.style() : b.cast() == Powers.GUARD || b.cast() == Powers.BURIED ? b.cast() : 0, warn ? 1 - b.castTicks / (float) w : 0); }
	}

	private static void life(GuiGraphicsExtractor g, int y, float p, float trail, int k) {
		int x = -91, w = Math.round(182 * p), wt = Math.round(182 * trail); g.fill(x, y, x + 182, y + 5, 0xE0120C18); if (wt > w) g.fill(x + w, y, x + wt, y + 5, 0xC0FFF0D0); if (w > 0) { g.fillGradient(x, y, x + w, y + 5, a(1, LIGHT[k]), a(1, DARK[k])); g.fill(x, y, x + w, y + 1, 0x50FFFFFF); if (w > 1) g.fill(x + w - 1, y, x + w, y + 5, 0xB0FFFFFF); } g.blitSprite(RenderPipelines.GUI_TEXTURED, Potz.id("plaque/boss"), x - 12, y - 4, 206, 13);
	}
	/** Nombre con sus estrellas a la derecha, todo centrado. */
	private static void head(GuiGraphicsExtractor g, Font f, Component name, int y, int stars, int rgb) {
		int nw = f.width(name), sw = stars > 0 ? 44 : 0; float q = Math.min(1, (210 - sw) / (float) nw); int all = Math.round(nw * q) + sw; band(g, 0, y - 1, 120, 12, .5, 0x08060C); g.pose().pushMatrix(); g.pose().translate(-all / 2f, y + 1 + (1 - q) * 4); g.pose().scale(q, q); g.text(f, name, 0, 0, -1); g.pose().popMatrix(); if (stars > 0) Signs.stars(g, all / 2f - 18, y + 4.5f, stars, 7, Signs.HEAT[Herald.word(stars)], 99, 0);
	}

	private static int boss(GuiGraphicsExtractor g, Component name, int y, float p, float trail, int k, int stars, Plight s, long ms) {
		Font f = Minecraft.getInstance().font; head(g, f, name, y, stars, LIGHT[k]); int by = y + 15; life(g, by, p, trail, k); int phase = s == null ? p < .33f ? 2 : p < .66f ? 1 : 0 : s.phase;
		// una marca se apaga cuando esa fase ya ha empezado
		for (int i = 1; i < 3; i++) { int m = -91 + Math.round(182 * i / 3f); g.fill(m - 1, by - 2, m + 2, by + 7, 0xFF17101C); g.fill(m, by - 1, m + 1, by + 6, p > i / 3f ? 0xFFFFE9A0 : 0xFF6A5060); }
		if (s == null) return 28; int py = by + 11; boolean dazed = s.state == PotzBoss.DAZED; float pulse = .5f + .5f * (float) Math.sin(ms / 90.0);
		// postura: crece desde el centro; al llenarse, el jefe cae aturdido
		int half = Math.round(56 * (dazed ? 1 : s.poise)), ink = dazed ? mix(GOLD, 0xFFFFFF, pulse) : s.poise > .7f ? mix(0xFF9030, 0xFFE080, pulse) : 0xE0B040; g.fill(-58, py - 1, 58, py + 4, 0xC0120C18); if (half > 0) g.fillGradient(-half, py, half, py + 3, a(1, mix(ink, 0xFFFFFF, .4f)), a(1, ink)); g.fill(-59, py, -58, py + 3, 0xFF8A7040); g.fill(58, py, 59, py + 3, 0xFF8A7040);
		small(g, f, I18n.get("potz.bar.phase", phase + 1), -62, py - 1, 1, 0xD8CCF0); small(g, f, I18n.get("potz.bar.poise"), 62, py - 1, 0, 0xD8C088);
		// qué hacer ahora mismo
		String say = null; int rgb = GOLD; float left = 0; if (dazed) say = I18n.get("potz.bar.dazed"); else if (s.state == PotzBoss.WARDED) { say = I18n.get("potz.bar.warded"); rgb = 0xB0A8FF; } else if (s.style > 0) { say = I18n.get("potz.bar.style." + s.style); rgb = s.style == Powers.GUARD || s.style == Powers.BURIED ? 0x90C8FF : 0xFF6048; left = s.left; } else if (s.state == PotzBoss.SOLD) say = I18n.get("potz.bar.sold");
		if (say != null) { int sy = py + 7; band(g, 0, sy, 104, 12, .8, mix(0x08060C, rgb, .3f)); if (left > 0) { int q = Math.round(96 * left); g.fill(-q, sy + 11, q, sy + 12, a(1, rgb)); } text(g, f, say, 0, sy + 6, 1, a(1, mix(rgb, 0xFFFFFF, .25f + .4f * pulse)), 206); } return 48;
	}
	private static int horde(GuiGraphicsExtractor g, Component name, int y, float p, float trail, int k, int stars, int wave, int waves, long ms) {
		Font f = Minecraft.getInstance().font; head(g, f, name, y, stars, LIGHT[k]); life(g, y + 15, p, trail, k); if (waves <= 0) return 28; int py = y + 29; String s = I18n.get("potz.siege.wave", wave, waves); int w = Math.round(f.width(s) * .8f), all = waves * 10 + 4 + w, x = -all / 2;
		for (int i = 0; i < waves; i++) { boolean now = i + 1 == wave; if (now) Veil.shine(g, Veil.GLOW, x + 4 + i * 10, py, 20, 0, 0xFF6048, .5 + .4 * Math.sin(ms / 160.0)); Veil.gem(g, x + 4 + i * 10, py, now ? 3.4f : 2.6f, i < wave ? a(1, now ? 0xFF7050 : 0xC04838) : 0xFF4A4050); } small(g, f, s, x + waves * 10 + 4, py - 3, 0, 0xFFE0D0); return 38;
	}
	/** {@code side}: 0 empieza en x, 1 acaba en x. */
	private static void small(GuiGraphicsExtractor g, Font f, String s, float x, float y, int side, int rgb) { g.pose().pushMatrix(); g.pose().translate(x - side * f.width(s) * .7f, y); g.pose().scale(.7f, .7f); g.text(f, s, 0, 0, a(1, rgb)); g.pose().popMatrix(); }

	static void sample(GuiGraphicsExtractor g) { boss(g, Component.translatable("entity.potz." + Ruins.get(4).boss()), 0, .55f, .6f, 2, 5, new Plight(1, .6f, 0, Powers.SLAM, .7f), Util.getMillis()); }
	private BossHud() { }
}
