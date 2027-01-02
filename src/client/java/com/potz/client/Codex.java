package com.potz.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.systems.RenderSystem;
import com.potz.Potz;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** La ficha que sale con Shift sobre cualquier objeto del mod: para qué sirve y de dónde sale. Lee /potz/codex.json, hecho con las recetas y botines reales. */
public final class Codex {
	private static final int WIDE = 210, GOLD = 0xFFD070, MINT = 0x8CF0C0, PALE = 0xE6DEF6, DIM = 0x9C94B4, VIOLET = 0xB89CFF;
	/** Cinzel para los títulos y las runas de los ilagers como adorno. */
	static final FontDescription RUNE = new FontDescription.Resource(Potz.id("rune")), OLD = new FontDescription.Resource(Identifier.withDefaultNamespace("illageralt"));
	private static JsonObject all;
	private Codex() { }
	private static JsonObject all() {
		if (all != null) return all; try (var in = new InputStreamReader(Codex.class.getResourceAsStream("/potz/codex.json"), StandardCharsets.UTF_8)) { return all = JsonParser.parseReader(in).getAsJsonObject(); } catch (Exception e) { Potz.LOG.error("codex.json", e); return all = new JsonObject(); }
	}
	/** El índice de búsqueda del inventario creativo pide estos textos desde otro hilo, donde no se puede mirar el teclado. */
	static void add(ItemStack s, List<Component> l) {
		Identifier id = BuiltInRegistries.ITEM.getKey(s.getItem()); if (!id.getNamespace().equals(Potz.ID) || !RenderSystem.isOnRenderThread()) return; JsonObject o = all().getAsJsonObject(id.getPath()); if (o == null) return;
		if (!Minecraft.getInstance().hasShiftDown()) { l.add(Component.literal("✦ ").withColor(GOLD).append(Component.translatable("potz.codex.hint").withColor(DIM))); return; }
		Font f = Minecraft.getInstance().font; head(l, "potz.codex.use", GOLD); for (JsonElement e : o.getAsJsonArray("u")) wrap(f, l, line(e.getAsJsonArray()), "", PALE); head(l, "potz.codex.get", MINT); for (JsonElement e : o.getAsJsonArray("g")) wrap(f, l, line(e.getAsJsonArray()), "◆ ", PALE);
	}
	/** El juego no parte las líneas de los avisos: una habilidad larga se salía de la pantalla. */
	static void fit(ItemStack s, List<Component> l) {
		if (!RenderSystem.isOnRenderThread() || !BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals(Potz.ID)) return; Font f = Minecraft.getInstance().font;
		for (int i = 0; i < l.size(); i++) { if (f.width(l.get(i)) <= WIDE + 20) continue; List<Component> cut = new ArrayList<>(); for (var t : f.getSplitter().splitLines(l.get(i), WIDE, net.minecraft.network.chat.Style.EMPTY)) { MutableComponent c = Component.empty(); t.visit((st, w) -> { c.append(Component.literal(w).withStyle(st)); return java.util.Optional.empty(); }, net.minecraft.network.chat.Style.EMPTY); cut.add(c); } l.remove(i); l.addAll(i, cut); i += cut.size() - 1; }
	}
	private static void head(List<Component> l, String key, int rgb) {
		MutableComponent t = Component.literal(I18n.get(key)).withStyle(s -> s.withColor(rgb).withFont(RUNE)); l.add(Component.empty()); l.add(Component.empty().append(Component.literal("ae ").withStyle(s -> s.withColor(VIOLET).withFont(OLD))).append(t).append(Component.literal(" ea").withStyle(s -> s.withColor(VIOLET).withFont(OLD))));
	}
	private static String line(JsonArray a) { Object[] v = new Object[a.size() - 1]; for (int i = 1; i < a.size(); i++) v[i - 1] = word(a.get(i)); return I18n.get(a.get(0).getAsString(), v); }
	/** "i:" objeto, "e:" criatura, "k:" clave; ["n", 3, x] es «x ×3»; {l, more} es una lista. */
	private static String word(JsonElement e) {
		if (e.isJsonArray()) { JsonArray a = e.getAsJsonArray(); int n = a.get(1).getAsInt(); return word(a.get(2)) + (n > 1 ? " ×" + n : ""); }
		if (e.isJsonObject()) { List<String> w = new ArrayList<>(); for (JsonElement x : e.getAsJsonObject().getAsJsonArray("l")) w.add(word(x)); int more = e.getAsJsonObject().get("more").getAsInt(); String t = String.join(", ", w); return more > 0 ? I18n.get("potz.codex.more", t, more) : t; }
		String s = e.getAsString(); if (s.startsWith("i:")) return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(s.substring(2)))).getHoverName().getString(); return s.startsWith("e:") ? I18n.get("entity.potz." + s.substring(2)) : s.startsWith("k:") ? I18n.get(s.substring(2)) : s;
	}
	/** Los avisos de objeto no parten las líneas: se parten aquí. Lo que va antes de los dos puntos, en otro tono. */
	private static void wrap(Font f, List<Component> l, String s, String dot, int rgb) {
		int cut = dot.isEmpty() ? -1 : s.indexOf(": "), lead = f.width(dot); StringBuilder row = new StringBuilder(); int from = 0; boolean first = true;
		for (String w : s.split(" ")) { if (!row.isEmpty() && f.width(row + " " + w) > WIDE - lead) { l.add(row(f, row.toString(), from, cut, dot, lead, first, rgb)); from += row.length() + 1; row.setLength(0); first = false; } if (!row.isEmpty()) row.append(' '); row.append(w); } l.add(row(f, row.toString(), from, cut, dot, lead, first, rgb));
	}
	private static Component row(Font f, String s, int from, int cut, String dot, int lead, boolean first, int rgb) {
		MutableComponent c = Component.empty(); if (!dot.isEmpty()) c.append(first ? Component.literal(dot).withColor(MINT) : Component.literal(" ".repeat(Math.round(lead / (float) f.width(" "))))); int n = Math.clamp(cut + 1 - from, 0, s.length()); if (n > 0) c.append(Component.literal(s.substring(0, n)).withColor(DIM)); return c.append(Component.literal(s.substring(n)).withColor(rgb));
	}
}
