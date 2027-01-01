package com.potz.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

/** Apartado de la Crónica que explica el mod: temas a la izquierda, texto, objetos y recetas a la derecha. Lee /potz/guide.json. */
public final class Guide {
	private static final int INK = 0xFF120E1A, PANEL = 0xFF1C1628, TEXT = 0xFFE9E1F5, DIM = 0xFF8E83A6, GOLD = 0xFFFFC857, ROW = 0xFF261E37, HOVER = 0xFF33284B, PICK = 0xFF46356B, SLOT = 0xFF0C0912, RH = 22;
	/** Un paso de receta: nueve casillas, cada una con sus opciones. */
	private record Recipe(List<List<ItemStack>> grid, ItemStack out) { }
	/** h título, p párrafo, q cita, i objetos con texto, r recetas (cada una con variantes que se alternan). */
	private record Block(char kind, Component text, List<ItemStack> items, List<List<Recipe>> recipes) { }
	private record Page(String id, ItemStack icon, int color, List<Block> blocks) { }
	private static List<Page> all;
	public static int page; private double side, scroll; private int span, view;

	private static ItemStack item(String id) { return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(id))); }
	/** Deja la guía abierta por un tema. */
	public static void show(String id) { for (int i = 0; i < pages().size(); i++) if (pages().get(i).id.equals(id)) page = i; }
	public static int count() { return pages().size(); }
	private static List<Page> pages() {
		if (all != null) return all; List<Page> l = new ArrayList<>();
		try (var in = new InputStreamReader(Guide.class.getResourceAsStream("/potz/guide.json"), StandardCharsets.UTF_8)) {
			for (JsonElement e : JsonParser.parseReader(in).getAsJsonArray()) { JsonObject o = e.getAsJsonObject(); List<Block> b = new ArrayList<>();
				for (JsonElement f : o.getAsJsonArray("blocks")) { JsonObject q = f.getAsJsonObject(); char k = q.has("r") ? 'r' : q.has("i") ? 'i' : q.has("h") ? 'h' : q.has("q") ? 'q' : 'p'; String text = k == 'r' ? null : q.get(k == 'i' ? "p" : String.valueOf(k)).getAsString(); List<ItemStack> it = new ArrayList<>(); List<List<Recipe>> rs = new ArrayList<>();
					if (k == 'i') q.getAsJsonArray("i").forEach(x -> it.add(item(x.getAsString()))); if (k == 'r') for (JsonElement r : q.getAsJsonArray("r")) { List<Recipe> v = new ArrayList<>(); for (JsonElement x : r.getAsJsonObject().getAsJsonArray("v")) v.add(recipe(x.getAsJsonObject())); rs.add(v); }
					b.add(new Block(k, text == null ? null : Component.translatable(text), it, rs)); }
				l.add(new Page(o.get("id").getAsString(), item(o.get("icon").getAsString()), 0xFF000000 | Integer.parseInt(o.get("color").getAsString(), 16), b)); }
		} catch (Exception e) { throw new IllegalStateException("guide.json", e); } return all = l;
	}
	private static Recipe recipe(JsonObject o) { List<List<ItemStack>> g = new ArrayList<>(); for (JsonElement c : o.getAsJsonArray("grid")) { List<ItemStack> l = new ArrayList<>(); if (c instanceof JsonArray a) a.forEach(x -> l.add(item(x.getAsString()))); g.add(l); } ItemStack s = item(o.get("out").getAsString()); s.setCount(o.get("n").getAsInt()); return new Recipe(g, s); }

	int color() { return pages().get(page).color; }
	private double sideMax(int h) { return Math.max(0, pages().size() * RH - h); }
	private static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && my >= y && mx < x + w && my < y + h; }

	void draw(GuiGraphicsExtractor g, Font f, int px, int top, int left, int pw, int h, int mx, int my) {
		List<Page> l = pages(); this.side = Mth.clamp(this.side, 0, this.sideMax(h)); g.enableScissor(px, top, px + left, top + h);
		for (int i = 0; i < l.size(); i++) { int x = px + 4, y = top + i * RH - (int) this.side, w = left - 6; if (y < top - RH || y > top + h) continue; Page p = l.get(i); g.fill(x, y, x + w, y + RH - 1, i == page ? PICK : in(mx, my, x, y, w, RH - 1) && in(mx, my, px, top, left, h) ? HOVER : ROW); g.fill(x, y, x + 2, y + RH - 1, p.color); g.item(p.icon, x + 3, y + 2);
			if (left > 60) { String[] t = QuestScreen.lines(f, Component.translatable("guide.potz.page." + p.id).getString(), w - 24); for (int k = 0; k < t.length; k++) g.text(f, t[k], x + 21, y + (t.length == 1 ? 7 : 2 + k * 9), i == page ? TEXT : 0xFFC9BFDC); } }
		g.disableScissor(); bar(g, px + 1, top, h, l.size() * RH, this.side, color());
		int x = px + left, w = pw - left - 6, cw = w - 16; g.fill(x, top, x + w, top + h, PANEL); this.view = h - 6; this.span = this.body(null, f, x + 7, 0, cw, h, -1, -1); this.scroll = Mth.clamp(this.scroll, 0, Math.max(0, this.span - this.view));
		g.enableScissor(x, top + 1, x + w, top + h - 1); this.body(g, f, x + 7, top + 5 - (int) this.scroll, cw, h, in(mx, my, x, top, w, h) ? mx : -1, my); g.disableScissor(); if (this.span > this.view) bar(g, x + w - 4, top, h, this.span + 6, this.scroll, color());
	}
	private static void bar(GuiGraphicsExtractor g, int x, int y, int h, int total, double at, int ink) { if (total <= h) return; int b = Math.max(12, h * h / total), q = y + (int) ((h - b) * at / Math.max(1, total - h)); g.fill(x, y, x + 2, y + h, INK); g.fill(x, q, x + 2, q + b, ink); }

	/** Escribe la página y devuelve dónde acaba; con g nulo solo mide. */
	private int body(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h, int mx, int my) {
		int y0 = y; Page p = pages().get(page); if (g != null) { g.item(p.icon, x, y - 1); g.text(f, Component.translatable("guide.potz.page." + p.id), x + 21, y + 4, p.color); g.fill(x, y + 17, x + w, y + 18, p.color & 0x60FFFFFF); } y += 24;
		for (Block b : p.blocks) switch (b.kind) {
			case 'h' -> { if (g != null) g.text(f, b.text, x, y + 3, GOLD); y += 16; }
			case 'p' -> y = text(g, f, b.text, x, y, w, TEXT) + 6;
			case 'q' -> { int s = y; y = text(g, f, b.text.copy().withStyle(net.minecraft.ChatFormatting.ITALIC), x + 8, y + 1, w - 8, 0xFFD8C8F0); if (g != null) g.fill(x, s, x + 2, y, p.color); y += 7; }
			case 'i' -> { int n = b.items.size(), iw = n * 18 + 4, s = y; if (g != null) for (int i = 0; i < n; i++) slot(g, f, b.items.get(i), x + i * 18, y, mx, my); int rows = f.split(b.text, w - iw).size() * 10; y = Math.max(y + 20, text(g, f, b.text, x + iw, y + Math.max(0, (18 - rows) / 2), w - iw, TEXT)) + 4; }
			default -> { int cw = 104, per = Math.max(1, w / cw), i = 0; for (List<Recipe> v : b.recipes) { if (g != null) { Recipe r = v.get((int) (Util.getMillis() / 1600 % v.size())); int cx = x + i % per * cw, cy = y + i / per * 84; if (cy > -80 && cy < 4000) craft(g, f, r, cx, cy, mx, my); } i++; } y += (i + per - 1) / per * 84 + 4; }
		} return y - y0;
	}
	private static int text(GuiGraphicsExtractor g, Font f, Component c, int x, int y, int w, int ink) { for (var line : f.split(c, w)) { if (g != null) g.text(f, line, x, y, ink); y += 10; } return y; }
	private static void slot(GuiGraphicsExtractor g, Font f, ItemStack s, int x, int y, int mx, int my) { g.fill(x, y, x + 17, y + 17, SLOT); if (s.isEmpty()) return; g.item(s, x, y); g.itemDecorations(f, s, x, y); if (in(mx, my, x, y, 17, 17)) g.setTooltipForNextFrame(f, s, mx, my); }
	private static void craft(GuiGraphicsExtractor g, Font f, Recipe r, int x, int y, int mx, int my) {
		String n = r.out.getHoverName().getString(); String[] t2 = QuestScreen.lines(f, n, 100); for (int i = 0; i < t2.length; i++) g.text(f, t2[i], x, y + (t2.length == 1 ? 9 : i * 9), 0xFFC9BFDC); y += 20; long t = Util.getMillis() / 1100;
		for (int i = 0; i < 9; i++) { List<ItemStack> o = r.grid.get(i); slot(g, f, o.isEmpty() ? ItemStack.EMPTY : o.get((int) (t % o.size())), x + i % 3 * 18, y + i / 3 * 18, mx, my); }
		g.fill(x + 58, y + 25, x + 68, y + 28, DIM); for (int i = 0; i < 4; i++) g.fill(x + 68 + i, y + 23 + i, x + 69 + i, y + 30 - i, DIM); g.outline(x + 75, y + 17, 19, 19, GOLD); slot(g, f, r.out, x + 76, y + 18, mx, my);
	}
	boolean click(double mx, double my, int px, int top, int left, int h) { if (!in(mx, my, px + 4, top, left - 6, h)) return false; int i = (int) ((my - top + this.side) / RH); if (i >= pages().size()) return false; page = i; this.scroll = 0; return true; }
	void wheel(boolean list, double dy) { if (list) this.side -= dy * RH * 2; else this.scroll -= dy * 24; }
}
