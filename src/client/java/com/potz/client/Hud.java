package com.potz.client;

import static com.potz.client.Rescue.a;
import static com.potz.client.Rescue.band;
import static com.potz.client.Rescue.bar;
import static com.potz.client.Rescue.mix;
import static com.potz.client.Rescue.text;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.potz.Content;
import com.potz.Contracts;
import com.potz.Potz;
import com.potz.PotzWeapon;
import com.potz.Quests;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Lo que el mod pinta mientras se juega. Cada pieza se puede mover, agrandar u ocultar (Refugio, Interfaz); se guarda en config/potz-hud.json. */
public final class Hud {
	private static final int PALE = 0xF4EAD2, DIM = 0xB8AE9C, GOLD = 0xFFD070, OK = 0x8CF0A0, NIGHT = 0x0A0812;

	/** {@code w, h}: caja que ocupa a tamaño normal. El origen es el centro del borde de arriba. */
	public enum Piece {
		BOSS(214, 44), SIGN(300, 104), TRACK(126, 62), SKILL(112, 24), RESCUE(260, 56);
		final int w, h; boolean on = true; int dx, dy; float size = 1;
		/** Dónde quedó la última vez que se calculó. */
		float lastX, lastY;
		Piece(int w, int h) { this.w = w; this.h = h; }
		private int[] home(GuiGraphicsExtractor g) {
			int w = g.guiWidth(), h = g.guiHeight(); long ms = Util.getMillis(); Minecraft mc = Minecraft.getInstance();
			return switch (this) {
				case BOSS -> new int[] {w / 2, 3 + BossHud.others() * 19}; case SIGN -> new int[] {w / 2, Math.max(Math.max(BossHud.bottom(ms), Plaque.bottom(ms)) + 6, h / 9)}; case TRACK -> new int[] {4 + this.w / 2, h * 3 / 10}; case RESCUE -> new int[] {w / 2, Math.max(BossHud.bottom(ms) + 6, h / 2 - 82)};
				case SKILL -> { int x = w / 2 + 98; if (mc.options.mainHand().get() == HumanoidArm.LEFT) x += 30; else if (mc.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR) x += 24; yield x + this.w > w ? new int[] {w - this.w / 2 - 2, h - 66} : new int[] {x + this.w / 2, h - 25}; }
			};
		}
		/** Centro y borde de arriba, ya movidos y sin salirse de la pantalla. */
		float[] spot(GuiGraphicsExtractor g) { int[] p = this.home(g); float half = this.w * this.size / 2; this.lastX = clamp(p[0] + this.dx, half, g.guiWidth() - half); this.lastY = clamp(p[1] + this.dy, 0, g.guiHeight() - this.h * this.size); return new float[] {this.lastX, this.lastY}; }
		private static float clamp(float v, float lo, float hi) { return hi < lo ? (lo + hi) / 2 : Mth.clamp(v, lo, hi); }
		void at(GuiGraphicsExtractor g, Runnable draw) { float[] p = this.spot(g); g.pose().pushMatrix(); g.pose().translate(Math.round(p[0]), Math.round(p[1])); g.pose().scale(this.size, this.size); draw.run(); g.pose().popMatrix(); }
		boolean hits(GuiGraphicsExtractor g, Piece o) { float[] a = this.spot(g), b = o.spot(g); return Math.abs(a[0] - b[0]) < (this.w * this.size + o.w * o.size) / 2 - 4 && a[1] < b[1] + o.h * o.size && b[1] < a[1] + this.h * this.size; }
		/** La lleva a ese punto; si luego cambia el tamaño de la ventana, sigue a la misma distancia de su sitio. */
		void move(GuiGraphicsExtractor g, float x, float y) { int[] p = this.home(g); this.dx = Math.round(x) - p[0]; this.dy = Math.round(y) - p[1]; }
		void reset() { this.on = true; this.dx = this.dy = 0; this.size = 1; }
		public String label() { return I18n.get("potz.hud." + this.name().toLowerCase(Locale.ROOT)); }
	}

	// ---------------------------------------------------------------- ajustes
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("potz-hud.json"); }
	static void load() {
		try { if (!Files.exists(file())) return; JsonObject o = JsonParser.parseString(Files.readString(file())).getAsJsonObject(); for (Piece p : Piece.values()) { if (!(o.get(p.name().toLowerCase(Locale.ROOT)) instanceof JsonObject q)) continue; p.on = q.get("show").getAsBoolean(); p.dx = q.get("x").getAsInt(); p.dy = q.get("y").getAsInt(); p.size = Mth.clamp(q.get("size").getAsFloat(), .5f, 2); } }
		catch (Exception e) { Potz.LOG.warn("config/potz-hud.json no se pudo leer; la interfaz vuelve a su sitio", e); for (Piece p : Piece.values()) p.reset(); }
	}
	static void save() {
		JsonObject o = new JsonObject(); for (Piece p : Piece.values()) { JsonObject q = new JsonObject(); q.addProperty("show", p.on); q.addProperty("x", p.dx); q.addProperty("y", p.dy); q.addProperty("size", p.size); o.add(p.name().toLowerCase(Locale.ROOT), q); }
		try { Files.createDirectories(file().getParent()); Files.writeString(file(), GSON.toJson(o)); } catch (Exception e) { Potz.LOG.warn("config/potz-hud.json no se pudo guardar", e); }
	}

	static void register() {
		load(); HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Potz.id("track"), (g, d) -> { LocalPlayer p = player(); if (p != null && Piece.TRACK.on) { List<Line> l = lines(p); if (!l.isEmpty() && !(Signs.showing() && Piece.TRACK.hits(g, Piece.SIGN))) { float room = (g.guiHeight() - 46 - Piece.TRACK.spot(g)[1]) / Piece.TRACK.size; Piece.TRACK.at(g, () -> track(g, l, room)); }; } });
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Potz.id("skill"), (g, d) -> { LocalPlayer p = player(); if (p != null && Piece.SKILL.on && !p.isSpectator() && p.getMainHandItem().getItem() instanceof PotzWeapon) { float part = d.getGameTimeDeltaPartialTick(true); Piece.SKILL.at(g, () -> skill(g, p.getMainHandItem(), p.getCooldowns().getCooldownPercent(p.getMainHandItem(), part), seconds(p))); } });
	}
	private static LocalPlayer player() { return Minecraft.getInstance().player; }

	// ---------------------------------------------------------------- seguimiento
	record Line(String id, ItemStack icon, String name, int have, int need, boolean ready) { }
	private static final Map<String, Integer> SEEN = new HashMap<>(); private static final Map<String, Long> FLASH = new HashMap<>();
	private static List<Line> lines(LocalPlayer p) {
		List<Line> out = new ArrayList<>(); Quests.Progress q = Quests.of(p); List<Contracts.Task> today = null;
		for (int i = 0; i < 3; i++) if (q.get("pin:" + i) > 0) { if (today == null) today = Contracts.today(p); Contracts.Task t = today.get(i); int n = Contracts.progress(p, i); String mob = t.kind().equals("hunt") ? t.key().substring(5) : ""; out.add(new Line("c" + i + t.key(), new ItemStack(mob.isEmpty() ? emblem(t.kind()) : Content.item(mob + "_spawn_egg")), mob.isEmpty() ? I18n.get("potz.lodge.job." + t.kind()) : I18n.get("entity.potz." + mob), n, t.n(), n >= t.n())); }
		for (String k : q.counters().keySet()) if (k.startsWith("pin:") && q.get(k) > 0 && Quests.ALL.get(k.substring(4)) instanceof Quests.Quest t) { boolean time = t.type().equals("boss_time"), ok = Quests.done(q, t); out.add(new Line(t.id(), new ItemStack(BuiltInRegistries.ITEM.getValue(t.icon())), I18n.get("quest.potz." + t.id()), time ? ok ? 1 : 0 : Math.min(t.count(), q.get(Quests.key(t))), time ? 1 : t.count(), ok)); }
		out.sort(java.util.Comparator.comparing(Line::id)); return out;
	}
	private static net.minecraft.world.item.Item emblem(String kind) { return switch (kind) { case "boss" -> Content.item("altar_core"); case "horde" -> Content.item("horde_horn"); case "spawner" -> Items.SPAWNER; case "forge" -> Content.item("ruin_forge"); case "tower" -> Content.item("tower_key"); default -> Items.IRON_SWORD; }; }
	/** Cada línea: icono, nombre entero, barra y cuenta. Al avanzar se ilumina un momento. */
	static void track(GuiGraphicsExtractor g, List<Line> list, float room) {
		Font f = Minecraft.getInstance().font; int x = -Piece.TRACK.w / 2, y = 0; long ms = Util.getMillis();
		for (Line l : list) {
			Integer was = SEEN.put(l.id, l.have); if (was != null && l.have > was) FLASH.put(l.id, ms); float lit = Math.max(0, 1 - (ms - FLASH.getOrDefault(l.id, 0L)) / 900f); int rgb = l.ready ? GOLD : 0xB89CFF; var name = f.split(net.minecraft.network.chat.Component.literal(l.name), 96); int n = Math.min(3, name.size()), high = Math.max(20, n * 9 + 12); if (y > 0 && y + high > room) return;
			for (int i = 0; i < 12; i++) g.fill(x + i * 11, y, x + i * 11 + 11, y + high, a(.62 * (1 - i / 13.0) + .2 * lit * (1 - i / 13.0), mix(NIGHT, rgb, .12f + .5f * lit))); g.fill(x, y, x + 2, y + high, a(1, mix(rgb, 0xFFFFFF, lit)));
			if (l.ready) Veil.shine(g, Veil.GLOW, x + 13, y + high / 2f, 40, 0, GOLD, .35 + .25 * Math.sin(ms / 220.0)); g.item(l.icon, x + 5, y + high / 2 - 8);
			for (int i = 0; i < n; i++) g.text(f, name.get(i), x + 25, y + 2 + i * 9, a(1, l.ready ? GOLD : PALE)); int by = y + high - 8; String c = l.ready ? I18n.get("potz.hud.ready") : l.have + "/" + l.need;
			if (l.ready) small(g, f, c, x + 25, by, GOLD); else { bar(g, x + 26, by + 2, 62, 3, l.have / (float) Math.max(1, l.need), rgb, ms); small(g, f, c, x + 93, by, mix(DIM, 0xFFFFFF, lit)); } y += high + 2;
		}
	}
	private static void small(GuiGraphicsExtractor g, Font f, String s, float x, float y, int rgb) { float k = Math.min(.8f, 34f / f.width(s)); if (s.length() > 9) k = Math.min(.8f, 96f / f.width(s)); g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().scale(k, k); g.text(f, s, 0, 0, a(1, rgb)); g.pose().popMatrix(); }

	// ---------------------------------------------------------------- habilidad
	private static ItemStack watched = ItemStack.EMPTY; private static float from; private static int since, length; private static boolean busy; private static long ready;
	/** Segundos que quedan. El cliente solo sabe la fracción: la duración sale de medir cuánto baja por tick. */
	private static float seconds(LocalPlayer p) {
		ItemStack s = p.getMainHandItem(); float now = p.getCooldowns().getCooldownPercent(s, 0); if (!ItemStack.isSameItem(s, watched) || now > from) { watched = s; from = now; since = p.tickCount; length = 0; if (now <= 0) busy = false; }
		if (now > 0) { busy = true; if (length == 0 && p.tickCount > since && from > now) length = Math.round((p.tickCount - since) / (from - now)); return length * now / 20f; }
		if (busy) { busy = false; ready = Util.getMillis(); Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, 1.6f, .3f)); } from = 0; return 0;
	}
	static void skill(GuiGraphicsExtractor g, ItemStack s, float left, float seconds) {
		Font f = Minecraft.getInstance().font; int x = -Piece.SKILL.w / 2; long ms = Util.getMillis(); boolean on = left <= 0; float pop = Math.max(0, 1 - (ms - ready) / 600f); int rgb = on ? GOLD : 0x8890B0;
		for (int i = 0; i < 10; i++) g.fill(x + 24 + i * 9, 2, x + 33 + i * 9, 22, a(.55 * (1 - i / 10.0), NIGHT)); if (on) Veil.shine(g, Veil.GLOW, x + 12, 12, 46 + 50 * pop, 0, GOLD, .3 + .6 * pop); g.fill(x, 0, x + 24, 24, a(.78, NIGHT)); g.pose().pushMatrix(); g.pose().translate(x + 12, 12); g.pose().scale(1.25f, 1.25f); g.item(s, -8, -8); g.pose().popMatrix();
		if (!on) { int q = Math.round(22 * left); g.fill(x + 1, 1, x + 23, 1 + q, a(.5, NIGHT)); g.fill(x + 1, 1 + q, x + 23, 2 + q, a(.9, 0xC8D0FF)); if (seconds > 0) text(g, f, seconds >= 10 ? String.valueOf(Mth.ceil(seconds)) : String.format(Locale.ROOT, "%.1f", seconds), x + 12, 13, 1, a(1, 0xFFFFFF), 22); } g.outline(x, 0, 24, 24, a(on ? 1 : .6, mix(rgb, 0xFFFFFF, pop)));
		String id = BuiltInRegistries.ITEM.getKey(s.getItem()).getPath(), all = I18n.get("item.potz." + id + ".ability"); int cut = all.indexOf(':'); String name = cut > 0 ? all.substring(0, cut) : all; float k = Math.min(1, 84f / f.width(name)); g.pose().pushMatrix(); g.pose().translate(x + 28, 4 + (1 - k) * 4); g.pose().scale(k, k); g.text(f, name, 0, 0, a(1, on ? 0xFFFFFF : DIM)); g.pose().popMatrix();
		if (on) small(g, f, I18n.get("potz.hud.use"), x + 28, 14, GOLD); else bar(g, x + 29, 16, 70, 2, 1 - left, 0x8CA8FF, ms);
	}

	// ---------------------------------------------------------------- muestras para colocarlas
	static void sample(GuiGraphicsExtractor g, Piece p) {
		switch (p) {
			case BOSS -> BossHud.sample(g); case SIGN -> Signs.sample(g); case SKILL -> skill(g, new ItemStack(Content.item("void_blade")), .4f, 3.2f);
			case TRACK -> track(g, List.of(new Line("s1", new ItemStack(Content.item("pumpkin_imp_spawn_egg")), I18n.get("entity.potz.pumpkin_imp"), 3, 6, false), new Line("s2", new ItemStack(Content.item("horde_horn")), I18n.get("potz.lodge.job.horde"), 1, 1, true)), 999);
			case RESCUE -> { Minecraft mc = Minecraft.getInstance(); Rescue.panel(g, mc.font, mc, mc.player, Rescue.sample(), 0, Util.getMillis()); }
		}
	}
	private Hud() { }
}
