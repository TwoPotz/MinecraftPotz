package com.potz.client;

import com.potz.Quests;
import com.potz.Quests.Progress;
import com.potz.Quests.Quest;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/** La Crónica: capítulos a la izquierda, misiones en el centro y detalle a la derecha. */
public class QuestScreen extends Screen {
	private static final int INK = 0xFF120E1A, PANEL = 0xFF1C1628, LINE = 0xFF3B2F55, TEXT = 0xFFE9E1F5, DIM = 0xFF8E83A6, GOLD = 0xFFFFC857, OK = 0xFF7CE38B, ROW = 0xFF261E37, HOVER = 0xFF33284B, PICK = 0xFF46356B;
	/** 0-49 ruinas, 50 mitos griegos, 51 magia y hordas, 52 oficio de cazador. */
	private static final int CHAPTERS = 53, RH = 25;
	private static final List<List<Quest>> BY_CHAPTER = java.util.stream.IntStream.range(0, CHAPTERS).mapToObj(c -> Quests.ALL.values().stream().filter(q -> q.chapter() == c).toList()).toList();
	private static double side;
	private static int chapter = -1;
	private static String picked;
	private double scroll, read;
	private String reading;
	private int px, py, pw, ph, left, mid;
	/** Pestaña abierta: misiones o guía. */
	public static boolean guide;
	private final Guide pages = new Guide();

	public QuestScreen() { super(Component.translatable("potz.quest.title")); }

	/** Abierta por un capítulo concreto. */
	static QuestScreen at(int c) { chapter = c; picked = null; side = Math.max(0, c * RH - 60); return new QuestScreen(); }

	@Override
	protected void init() {
		this.pw = Math.min(this.width - 12, 440); this.ph = Math.min(this.height - 12, 250); this.px = (this.width - this.pw) / 2; this.py = (this.height - this.ph) / 2; this.left = this.pw < 380 ? 26 : 118; this.mid = (this.pw - this.left) * 52 / 100;
		if (chapter < 0) { Progress p = this.progress(); chapter = 0; for (int i = 0; i < 9; i++) if (p.claimed().contains("boss_" + com.potz.Spec.BOSSES.get(i))) chapter = i + 1; side = chapter * RH - this.listHeight() / 3.0; }
	}

	private Progress progress() { return this.minecraft.player == null ? Progress.EMPTY : Quests.of(this.minecraft.player); }
	private static List<Quest> of(int c) { return BY_CHAPTER.get(c); }
	private static int color(int c) { return c < 50 ? 0xFF000000 | com.potz.Ruins.get(c).color() : c == 50 ? 0xFFF0E0A0 : c == 51 ? 0xFFFF7A18 : 0xFFD8A030; }
	private static ItemStack emblem(int c) { return icon(com.potz.Potz.id(c < 50 ? "sigil_" + com.potz.Ruins.get(c).boss() : c == 50 ? "labrys" : c == 51 ? "ember_wand" : "hunter_mark")); }
	private double sideMax() { return Math.max(0, CHAPTERS * RH - this.listHeight()); }
	/** Primero lo reclamable, luego lo activo, después lo bloqueado y al final lo completado. */
	private List<Quest> sorted(Progress p) { List<Quest> l = new ArrayList<>(of(chapter)); l.sort(java.util.Comparator.comparingInt(q -> Quests.ready(p, q) ? 0 : p.claimed().contains(q.id()) ? 3 : Quests.unlocked(p, q) ? 1 : 2)); return l; }
	private static ItemStack icon(net.minecraft.resources.Identifier id) { return new ItemStack(BuiltInRegistries.ITEM.getValue(id)); }
	private static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && my >= y && mx < x + w && my < y + h; }
	private int listTop() { return this.py + 24; }
	private int listHeight() { return this.ph - 30; }

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		super.extractRenderState(g, mx, my, a);
		Progress p = this.progress(); int accent = guide ? this.pages.color() : color(chapter);
		g.fill(this.px - 2, this.py - 2, this.px + this.pw + 2, this.py + this.ph + 2, LINE); g.fill(this.px, this.py, this.px + this.pw, this.py + this.ph, INK); g.fill(this.px, this.py, this.px + this.pw, this.py + 18, PANEL); g.fill(this.px, this.py + 18, this.px + this.pw, this.py + 19, accent);
		int tx = this.px + 5; for (int i = 0; i < 2; i++) { Component c = Component.translatable(i == 0 ? "potz.quest.tab" : "potz.guide.tab"); int w = this.font.width(c) + 12; boolean on = guide == (i == 1); g.fill(tx, this.py + 3, tx + w, this.py + 18, on ? PICK : in(mx, my, tx, this.py + 3, w, 15) ? HOVER : ROW); if (on) g.fill(tx, this.py + 3, tx + w, this.py + 4, accent); g.text(this.font, c, tx + 6, this.py + 7, on ? GOLD : DIM); tx += w + 3; }
		if (guide) { this.pages.draw(g, this.font, this.px, this.listTop(), this.left, this.pw, this.listHeight(), mx, my); return; }
		Component total = Component.translatable("potz.quest.total", p.claimed().size(), Quests.ALL.size()); int all = this.px + this.pw - 7 - this.font.width(total); g.text(this.font, total, all, this.py + 5, DIM);
		if (Quests.ALL.values().stream().anyMatch(q -> Quests.ready(p, q))) { Component c = Component.translatable("potz.quest.claimall"); int w = this.font.width(c) + 10; this.button(g, all - w - 8, this.py + 2, w, 14, c, mx, my); }
		// capítulos
		int rh = RH, st = this.listTop(), sh = this.listHeight(); side = Mth.clamp(side, 0, this.sideMax()); g.enableScissor(this.px, st, this.px + this.left, st + sh); boolean inside = in(mx, my, this.px, st, this.left, sh);
		for (int i = 0; i < CHAPTERS; i++) {
			int x = this.px + 4, y = st + i * rh - (int) side, w = this.left - 6; if (y < st - rh || y > st + sh) continue; List<Quest> qs = of(i); long done = qs.stream().filter(q -> p.claimed().contains(q.id())).count(); boolean ready = qs.stream().anyMatch(q -> Quests.ready(p, q));
			g.fill(x, y, x + w, y + rh - 1, i == chapter ? PICK : inside && in(mx, my, x, y, w, rh - 1) ? HOVER : ROW); g.fill(x, y, x + 2, y + rh - 1, color(i)); g.item(emblem(i), x + 3, y + (rh - 17) / 2);
			if (this.left > 60) { this.title(g, Component.translatable("chapter.potz." + i), x + 21, y + 1, w - 24, i == chapter ? TEXT : 0xFFC9BFDC, true); g.fill(x + 21, y + rh - 4, x + w - 4, y + rh - 2, INK); g.fill(x + 21, y + rh - 4, x + 21 + (int) ((w - 25) * done / qs.size()), y + rh - 2, color(i)); }
			if (ready) g.fill(x + w - 5, y + 2, x + w - 2, y + 5, GOLD);
		}
		g.disableScissor(); int sb = Math.max(12, sh * sh / (CHAPTERS * rh)), sy = st + (int) ((sh - sb) * side / Math.max(1, this.sideMax())); g.fill(this.px + 1, st, this.px + 3, st + sh, PANEL); g.fill(this.px + 1, sy, this.px + 3, sy + sb, accent);
		// lista
		List<Quest> list = this.sorted(p); int lx = this.px + this.left, lw = this.mid, lt = this.listTop(), lh = this.listHeight(); int max = Math.max(0, list.size() * 24 - lh); this.scroll = Mth.clamp(this.scroll, 0, max);
		if (picked == null || list.stream().noneMatch(q -> q.id().equals(picked))) picked = list.getFirst().id();
		g.enableScissor(lx, lt, lx + lw, lt + lh);
		for (int i = 0; i < list.size(); i++) {
			Quest q = list.get(i); int y = lt + i * 24 - (int) this.scroll; if (y < lt - 24 || y > lt + lh) continue; boolean claimed = p.claimed().contains(q.id()), open = Quests.unlocked(p, q), ready = Quests.ready(p, q);
			g.fill(lx, y, lx + lw - 6, y + 23, q.id().equals(picked) ? PICK : in(mx, my, lx, y, lw - 6, 23) && in(mx, my, lx, lt, lw, lh) ? HOVER : ROW); if (ready) g.outline(lx, y, lw - 6, 23, GOLD);
			g.item(icon(q.icon()), lx + 3, y + 3); if (!open && !claimed) g.fill(lx + 3, y + 3, lx + 19, y + 19, 0xA0120E1A);
			// el estado va debajo del título; si este ocupa dos líneas, a su derecha cuando cabe (el detalle lo muestra siempre)
			Component state = this.status(p, q), name = Component.translatable("quest.potz." + q.id()); boolean locked = !open && !claimed; int ink = claimed ? DIM : ready ? GOLD : open ? TEXT : DIM, sc = claimed || ready ? OK : DIM, full = lw - 32, sw = this.font.width(state);
			if (locked) lock(g, lx + 13, y + 12); if (!this.title(g, name, lx + 23, y + 3, full, ink, false)) g.text(this.font, state, lx + 23, y + 13, sc);
			else if (!locked && this.font.width(lines(this.font, name.getString(), full)[1]) + sw + 4 <= full) g.text(this.font, state, lx + lw - 9 - sw, y + 13, sc);
		}
		g.disableScissor(); if (max > 0) { int bar = Math.max(12, lh * lh / (list.size() * 24)), by = lt + (int) ((lh - bar) * this.scroll / max); g.fill(lx + lw - 4, lt, lx + lw - 2, lt + lh, PANEL); g.fill(lx + lw - 4, by, lx + lw - 2, by + bar, accent); }
		// detalle
		Quest q = Quests.ALL.get(picked); int dx = lx + lw + 2, dw = this.px + this.pw - dx - 6, y = lt; g.fill(dx - 2, lt, dx + dw + 2, lt + lh, PANEL); dx += 3; dw -= 6;
		// el texto entero cabe siempre: si es más alto que el panel, se desplaza con la rueda
		if (!q.id().equals(this.reading)) { this.reading = q.id(); this.read = 0; }
		int view = lh - 64, high = this.page(null, p, q, dx, 0, dw, accent), over = Math.max(0, high - view); if (over > 0) { dw -= 4; over = Math.max(0, this.page(null, p, q, dx, 0, dw, accent) - view); } this.read = Mth.clamp(this.read, 0, over);
		g.enableScissor(dx - 3, lt + 1, dx + dw + 6, lt + view); this.page(g, p, q, dx, y - (int) this.read, dw, accent); g.disableScissor();
		if (over > 0) { dw += 4; int bar = Math.max(12, view * view / (view + over)), at = lt + (int) ((view - bar) * this.read / over); g.fill(dx + dw, lt + 1, dx + dw + 2, lt + view, INK); g.fill(dx + dw, at + 1, dx + dw + 2, at + bar, accent); }
		int by = lt + lh - 18, ry = by - 40; g.fill(dx, ry - 3, dx + dw, ry - 2, LINE); g.text(this.font, Component.translatable("potz.quest.rewards"), dx, ry + 1, GOLD); Component xp = Component.translatable("potz.quest.xp", q.xp()); if (this.font.width(xp) + this.font.width(Component.translatable("potz.quest.rewards")) + 8 < dw) g.text(this.font, xp, dx + dw - this.font.width(xp), ry + 1, OK);
		for (int i = 0; i < q.rewards().size(); i++) { ItemStack s = icon(q.rewards().get(i).item()); s.setCount(q.rewards().get(i).count()); int ix = dx + i * 24; g.fill(ix, ry + 13, ix + 20, ry + 33, INK); g.item(s, ix + 2, ry + 15); g.itemDecorations(this.font, s, ix + 2, ry + 15); if (in(mx, my, ix, ry + 13, 20, 20)) g.setTooltipForNextFrame(this.font, s, mx, my); }
		if (Quests.ready(p, q)) this.button(g, dx, by, dw, 14, Component.translatable("potz.quest.claim"), mx, my);
		else { int full = dw; if (this.pinnable(p, q)) { dw -= 48; this.button(g, dx + dw + 4, by, 44, 14, Component.translatable(p.get("pin:" + q.id()) > 0 ? "potz.hud.unpin.short" : "potz.hud.pin.short"), mx, my); } g.fill(dx, by, dx + dw, by + 14, INK); float f = p.claimed().contains(q.id()) ? 1 : q.type().equals("boss_time") ? 0 : Mth.clamp((float) p.get(Quests.key(q)) / q.count(), 0, 1); g.fill(dx + 1, by + 1, dx + 1 + (int) ((dw - 2) * f), by + 13, 0xFF3F6B48); g.centeredText(this.font, this.status(p, q), dx + dw / 2, by + 3, TEXT); dw = full; }
	}

	/** Escribe el detalle de una misión y devuelve dónde acaba; con g nulo solo mide. */
	private int page(GuiGraphicsExtractor g, Progress p, Quest q, int x, int y, int w, int accent) {
		y = this.block(g, Component.translatable("quest.potz." + q.id()), x, y + 5, w, accent); String boss = q.type().equals("kill") && q.id().startsWith("boss_") ? "boss.potz." + q.target() : null;
		if (boss != null) y = this.block(g, Component.translatable(boss + ".epithet").withStyle(net.minecraft.ChatFormatting.ITALIC), x, y + 1, w, 0xFFC9BFDC);
		y = this.block(g, Component.translatable("quest.potz." + q.id() + ".desc"), x, y + 4, w, TEXT);
		if (boss != null) { y = this.block(g, Component.translatable("potz.quest.tip"), x, y + 4, w, GOLD); y = this.block(g, Component.translatable(boss + ".tip"), x, y, w, 0xFFBFE8C8); }
		if (!Quests.unlocked(p, q)) { y += 4; for (String r : q.requires()) if (!p.claimed().contains(r)) y = this.block(g, Component.translatable("potz.quest.requires", Component.translatable("quest.potz." + r)), x, y, w, 0xFFFF8080); }
		return y;
	}
	private int block(GuiGraphicsExtractor g, Component c, int x, int y, int w, int ink) { for (var line : this.font.split(c, w)) { if (g != null) g.text(this.font, line, x, y, ink); y += 10; } return y; }
	private Component status(Progress p, Quest q) {
		if (p.claimed().contains(q.id())) return Component.translatable("potz.quest.claimed"); int n = p.get(Quests.key(q)); if (!Quests.unlocked(p, q)) return Component.translatable("potz.quest.locked");
		return Component.literal(q.type().equals("boss_time") ? (n == 0 ? "—" : n + " s") + " / " + q.count() + " s" : Math.min(n, q.count()) + " / " + q.count());
	}
	private net.minecraft.util.FormattedCharSequence clip(Component c, int w) { return this.font.width(c) <= w ? c.getVisualOrderText() : Component.literal(this.font.plainSubstrByWidth(c.getString(), w - this.font.width("…")) + "…").getVisualOrderText(); }
	/** Parte un título en una línea si cabe en w1 y si no en dos, por palabras. */
	public static String[] lines(net.minecraft.client.gui.Font f, String s, int w1) {
		if (f.width(s) <= w1) return new String[] {s}; int cut = s.indexOf(' '); if (cut < 0) return new String[] {s};
		for (int n = s.indexOf(' ', cut + 1); n > 0 && f.width(s.substring(0, n)) <= w1; n = s.indexOf(' ', n + 1)) cut = n; return new String[] {s.substring(0, cut), s.substring(cut + 1)};
	}
	/** Dibuja el título y devuelve si ocupó dos. */
	private boolean title(GuiGraphicsExtractor g, Component c, int x, int y, int w1, int ink, boolean center) {
		String[] l = lines(this.font, c.getString(), w1); g.text(this.font, this.clip(Component.literal(l[0]), w1), x, y + (center && l.length == 1 ? 5 : 0), ink);
		if (l.length > 1) g.text(this.font, this.clip(Component.literal(l[1]), w1), x, y + 10, ink); return l.length > 1;
	}
	private static void lock(GuiGraphicsExtractor g, int x, int y) { g.fill(x - 1, y - 1, x + 8, y + 10, INK); g.fill(x + 1, y + 1, x + 2, y + 4, GOLD); g.fill(x + 5, y + 1, x + 6, y + 4, GOLD); g.fill(x + 2, y, x + 5, y + 1, GOLD); g.fill(x, y + 4, x + 7, y + 9, GOLD); g.fill(x + 3, y + 5, x + 4, y + 8, INK); }
	private void button(GuiGraphicsExtractor g, int x, int y, int w, int h, Component c, int mx, int my) { boolean hot = in(mx, my, x, y, w, h); g.fill(x, y, x + w, y + h, hot ? 0xFFFFDC8A : GOLD); g.text(this.font, c.getVisualOrderText(), x + (w - this.font.width(c)) / 2, y + (h - 8) / 2, INK, false); }

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
		double mx = e.x(), my = e.y(); Progress p = this.progress(); int tx = this.px + 5; for (int i = 0; i < 2; i++) { int w = this.font.width(Component.translatable(i == 0 ? "potz.quest.tab" : "potz.guide.tab")) + 12; if (in(mx, my, tx, this.py + 3, w, 15)) { guide = i == 1; this.click(); return true; } tx += w + 3; }
		if (guide) { if (this.pages.click(mx, my, this.px, this.listTop(), this.left, this.listHeight())) this.click(); return true; }
		if (my < this.py + 18 && my > this.py && Quests.ALL.values().stream().anyMatch(q -> Quests.ready(p, q))) { int all = this.px + this.pw - 7 - this.font.width(Component.translatable("potz.quest.total", p.claimed().size(), Quests.ALL.size())), w = this.font.width(Component.translatable("potz.quest.claimall")) + 10; if (in(mx, my, all - w - 8, this.py + 2, w, 14)) { this.send("*"); return true; } }
		if (in(mx, my, this.px + 4, this.listTop(), this.left - 6, this.listHeight())) { chapter = Mth.clamp((int) ((my - this.listTop() + side) / RH), 0, CHAPTERS - 1); this.scroll = 0; picked = null; this.click(); return true; }
		int lx = this.px + this.left; if (in(mx, my, lx, this.listTop(), this.mid - 6, this.listHeight())) { List<Quest> l = this.sorted(p); int i = (int) ((my - this.listTop() + this.scroll) / 24); if (i < l.size()) { picked = l.get(i).id(); this.click(); return true; } }
		int dx = lx + this.mid + 5, dw = this.px + this.pw - lx - this.mid - 14; if (picked != null && in(mx, my, dx, this.listTop() + this.listHeight() - 18, dw, 14) && Quests.ready(p, Quests.ALL.get(picked))) { this.send(picked); return true; }
		if (picked != null && this.pinnable(p, Quests.ALL.get(picked)) && in(mx, my, dx + dw - 44, this.listTop() + this.listHeight() - 18, 44, 14)) { ClientPlayNetworking.send(new Quests.Pin(picked)); this.click(); return true; }
		return super.mouseClicked(e, twice);
	}
	private boolean pinnable(Progress p, Quest q) { return !p.claimed().contains(q.id()) && Quests.unlocked(p, q) && !Quests.ready(p, q); }
	private void send(String id) { ClientPlayNetworking.send(new Quests.Claim(id)); this.click(); }
	private void click() { this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1)); }
	@Override public boolean mouseScrolled(double x, double y, double dx, double dy) { if (guide) { this.pages.wheel(x < this.px + this.left, dy); return true; } if (x < this.px + this.left) side = Mth.clamp(side - dy * RH * 2, 0, this.sideMax()); else if (x >= this.px + this.left + this.mid) this.read -= dy * 10; else this.scroll -= dy * 24; return true; }
	@Override public boolean isPauseScreen() { return false; }
}
