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
	private static final int[] CHAPTER = {0xFFB6FF4A, 0xFFFF3060, 0xFFE8C060, 0xFFA8ECFF, 0xFF90E030, 0xFF7FE0FF, 0xFFA24DFF, 0xFFFF7A18, 0xFF45F0E0, 0xFFFF60D0};
	private static int chapter = -1;
	private static String picked;
	private double scroll;
	private int px, py, pw, ph, left, mid;

	public QuestScreen() { super(Component.translatable("potz.quest.title")); }

	@Override
	protected void init() {
		this.pw = Math.min(this.width - 12, 440); this.ph = Math.min(this.height - 12, 250); this.px = (this.width - this.pw) / 2; this.py = (this.height - this.ph) / 2; this.left = this.pw < 380 ? 26 : 118; this.mid = (this.pw - this.left) * 48 / 100;
		if (chapter < 0) { Progress p = this.progress(); chapter = 0; for (int i = 0; i < 9; i++) if (p.claimed().contains("boss_" + com.potz.Spec.BOSSES.get(i))) chapter = i + 1; }
	}

	private Progress progress() { return this.minecraft.player == null ? Progress.EMPTY : Quests.of(this.minecraft.player); }
	private static List<Quest> of(int c) { return Quests.ALL.values().stream().filter(q -> q.chapter() == c).toList(); }
	/** Primero lo reclamable, luego lo activo, después lo bloqueado y al final lo completado. */
	private List<Quest> sorted(Progress p) { List<Quest> l = new ArrayList<>(of(chapter)); l.sort(java.util.Comparator.comparingInt(q -> Quests.ready(p, q) ? 0 : p.claimed().contains(q.id()) ? 3 : Quests.unlocked(p, q) ? 1 : 2)); return l; }
	private static ItemStack icon(net.minecraft.resources.Identifier id) { return new ItemStack(BuiltInRegistries.ITEM.getValue(id)); }
	private static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && my >= y && mx < x + w && my < y + h; }
	private int listTop() { return this.py + 24; }
	private int listHeight() { return this.ph - 30; }

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		super.extractRenderState(g, mx, my, a);
		Progress p = this.progress(); int accent = CHAPTER[chapter];
		g.fill(this.px - 2, this.py - 2, this.px + this.pw + 2, this.py + this.ph + 2, LINE); g.fill(this.px, this.py, this.px + this.pw, this.py + this.ph, INK); g.fill(this.px, this.py, this.px + this.pw, this.py + 18, PANEL); g.fill(this.px, this.py + 18, this.px + this.pw, this.py + 19, accent);
		g.text(this.font, this.title, this.px + 7, this.py + 5, GOLD); Component total = Component.translatable("potz.quest.total", p.claimed().size(), Quests.ALL.size()); int all = this.px + this.pw - 7 - this.font.width(total); g.text(this.font, total, all, this.py + 5, DIM);
		if (Quests.ALL.values().stream().anyMatch(q -> Quests.ready(p, q))) { Component c = Component.translatable("potz.quest.claimall"); int w = this.font.width(c) + 10; this.button(g, all - w - 8, this.py + 2, w, 14, c, mx, my); }
		// capítulos
		int rh = Math.min(22, this.listHeight() / 10);
		for (int i = 0; i < 10; i++) {
			int x = this.px + 4, y = this.listTop() + i * rh, w = this.left - 6; List<Quest> qs = of(i); long done = qs.stream().filter(q -> p.claimed().contains(q.id())).count(); boolean ready = qs.stream().anyMatch(q -> Quests.ready(p, q));
			g.fill(x, y, x + w, y + rh - 1, i == chapter ? PICK : in(mx, my, x, y, w, rh - 1) ? HOVER : ROW); g.fill(x, y, x + 2, y + rh - 1, CHAPTER[i]); g.item(icon(com.potz.Potz.id("sigil_" + com.potz.Spec.BOSSES.get(i))), x + 3, y + (rh - 17) / 2);
			if (this.left > 60) { g.text(this.font, this.clip(Component.translatable("dungeon.potz." + i), w - 24), x + 21, y + rh / 2 - 8, i == chapter ? TEXT : 0xFFC9BFDC); g.fill(x + 21, y + rh / 2 + 4, x + w - 4, y + rh / 2 + 6, INK); g.fill(x + 21, y + rh / 2 + 4, x + 21 + (int) ((w - 25) * done / qs.size()), y + rh / 2 + 6, CHAPTER[i]); }
			if (ready) g.fill(x + w - 5, y + 2, x + w - 2, y + 5, GOLD);
		}
		// lista
		List<Quest> list = this.sorted(p); int lx = this.px + this.left, lw = this.mid, lt = this.listTop(), lh = this.listHeight(); int max = Math.max(0, list.size() * 24 - lh); this.scroll = Mth.clamp(this.scroll, 0, max);
		if (picked == null || list.stream().noneMatch(q -> q.id().equals(picked))) picked = list.getFirst().id();
		g.enableScissor(lx, lt, lx + lw, lt + lh);
		for (int i = 0; i < list.size(); i++) {
			Quest q = list.get(i); int y = lt + i * 24 - (int) this.scroll; if (y < lt - 24 || y > lt + lh) continue; boolean claimed = p.claimed().contains(q.id()), open = Quests.unlocked(p, q), ready = Quests.ready(p, q);
			g.fill(lx, y, lx + lw - 6, y + 23, q.id().equals(picked) ? PICK : in(mx, my, lx, y, lw - 6, 23) && in(mx, my, lx, lt, lw, lh) ? HOVER : ROW); if (ready) g.outline(lx, y, lw - 6, 23, GOLD);
			g.item(icon(q.icon()), lx + 3, y + 3); if (!open && !claimed) g.fill(lx + 3, y + 3, lx + 19, y + 19, 0xA0120E1A);
			g.text(this.font, this.clip(Component.translatable("quest.potz." + q.id()), lw - 34), lx + 23, y + 3, claimed ? DIM : ready ? GOLD : open ? TEXT : DIM);
			g.text(this.font, this.status(p, q), lx + 23, y + 13, claimed || ready ? OK : DIM);
		}
		g.disableScissor(); if (max > 0) { int bar = Math.max(12, lh * lh / (list.size() * 24)), by = lt + (int) ((lh - bar) * this.scroll / max); g.fill(lx + lw - 4, lt, lx + lw - 2, lt + lh, PANEL); g.fill(lx + lw - 4, by, lx + lw - 2, by + bar, accent); }
		// detalle
		Quest q = Quests.ALL.get(picked); int dx = lx + lw + 2, dw = this.px + this.pw - dx - 6, y = lt; g.fill(dx - 2, lt, dx + dw + 2, lt + lh, PANEL); dx += 3; dw -= 6;
		for (var line : this.font.split(Component.translatable("quest.potz." + q.id()), dw)) { g.text(this.font, line, dx, y + 5, accent); y += 10; } y += 8;
		for (var line : this.font.split(Component.translatable("quest.potz." + q.id() + ".desc"), dw)) { if (y > lt + lh - 74) break; g.text(this.font, line, dx, y, TEXT); y += 10; } y += 4;
		if (!Quests.unlocked(p, q)) for (String r : q.requires()) if (!p.claimed().contains(r) && y < lt + lh - 66) for (var line : this.font.split(Component.translatable("potz.quest.requires", Component.translatable("quest.potz." + r)), dw)) { g.text(this.font, line, dx, y, 0xFFFF8080); y += 10; }
		int by = lt + lh - 18, ry = by - 40; g.fill(dx, ry - 3, dx + dw, ry - 2, LINE); g.text(this.font, Component.translatable("potz.quest.rewards"), dx, ry + 1, GOLD); Component xp = Component.translatable("potz.quest.xp", q.xp()); if (this.font.width(xp) + this.font.width(Component.translatable("potz.quest.rewards")) + 8 < dw) g.text(this.font, xp, dx + dw - this.font.width(xp), ry + 1, OK);
		for (int i = 0; i < q.rewards().size(); i++) { ItemStack s = icon(q.rewards().get(i).item()); s.setCount(q.rewards().get(i).count()); int ix = dx + i * 24; g.fill(ix, ry + 13, ix + 20, ry + 33, INK); g.item(s, ix + 2, ry + 15); g.itemDecorations(this.font, s, ix + 2, ry + 15); if (in(mx, my, ix, ry + 13, 20, 20)) g.setTooltipForNextFrame(this.font, s, mx, my); }
		if (Quests.ready(p, q)) this.button(g, dx, by, dw, 14, Component.translatable("potz.quest.claim"), mx, my);
		else { g.fill(dx, by, dx + dw, by + 14, INK); float f = p.claimed().contains(q.id()) ? 1 : q.type().equals("boss_time") ? 0 : Mth.clamp((float) p.get(Quests.key(q)) / q.count(), 0, 1); g.fill(dx + 1, by + 1, dx + 1 + (int) ((dw - 2) * f), by + 13, 0xFF3F6B48); g.centeredText(this.font, this.status(p, q), dx + dw / 2, by + 3, TEXT); }
	}

	private Component status(Progress p, Quest q) {
		if (p.claimed().contains(q.id())) return Component.translatable("potz.quest.claimed"); int n = p.get(Quests.key(q)); if (!Quests.unlocked(p, q)) return Component.translatable("potz.quest.locked");
		return Component.literal(q.type().equals("boss_time") ? (n == 0 ? "—" : n + " s") + " / " + q.count() + " s" : Math.min(n, q.count()) + " / " + q.count());
	}
	private net.minecraft.util.FormattedCharSequence clip(Component c, int w) { return this.font.width(c) <= w ? c.getVisualOrderText() : Component.literal(this.font.plainSubstrByWidth(c.getString(), w - this.font.width("…")) + "…").getVisualOrderText(); }
	private void button(GuiGraphicsExtractor g, int x, int y, int w, int h, Component c, int mx, int my) { boolean hot = in(mx, my, x, y, w, h); g.fill(x, y, x + w, y + h, hot ? 0xFFFFDC8A : GOLD); g.text(this.font, c.getVisualOrderText(), x + (w - this.font.width(c)) / 2, y + (h - 8) / 2, INK, false); }

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
		double mx = e.x(), my = e.y(); Progress p = this.progress(); int rh = Math.min(22, this.listHeight() / 10);
		if (my < this.py + 18 && my > this.py && Quests.ALL.values().stream().anyMatch(q -> Quests.ready(p, q))) { int all = this.px + this.pw - 7 - this.font.width(Component.translatable("potz.quest.total", p.claimed().size(), Quests.ALL.size())), w = this.font.width(Component.translatable("potz.quest.claimall")) + 10; if (in(mx, my, all - w - 8, this.py + 2, w, 14)) { this.send("*"); return true; } }
		for (int i = 0; i < 10; i++) if (in(mx, my, this.px + 4, this.listTop() + i * rh, this.left - 6, rh - 1)) { chapter = i; this.scroll = 0; picked = null; this.click(); return true; }
		int lx = this.px + this.left; if (in(mx, my, lx, this.listTop(), this.mid - 6, this.listHeight())) { List<Quest> l = this.sorted(p); int i = (int) ((my - this.listTop() + this.scroll) / 24); if (i < l.size()) { picked = l.get(i).id(); this.click(); return true; } }
		int dx = lx + this.mid + 5, dw = this.px + this.pw - lx - this.mid - 14; if (picked != null && in(mx, my, dx, this.listTop() + this.listHeight() - 18, dw, 14) && Quests.ready(p, Quests.ALL.get(picked))) { this.send(picked); return true; }
		return super.mouseClicked(e, twice);
	}
	private void send(String id) { ClientPlayNetworking.send(new Quests.Claim(id)); this.click(); }
	private void click() { this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1)); }
	@Override public boolean mouseScrolled(double x, double y, double dx, double dy) { this.scroll -= dy * 24; return true; }
	@Override public boolean isPauseScreen() { return false; }
}
