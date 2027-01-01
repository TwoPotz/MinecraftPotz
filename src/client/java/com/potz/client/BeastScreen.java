package com.potz.client;

import static com.potz.client.Rescue.a;
import static com.potz.client.Rescue.mix;
import static com.potz.client.Rescue.text;

import com.potz.Content;
import com.potz.Contracts;
import com.potz.Herald;
import com.potz.Origin;
import com.potz.Potz;
import com.potz.Quests;
import com.potz.Ruins;
import com.potz.Spec;
import com.potz.Systems;
import com.potz.Trophy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/** Bestiario: todas las criaturas y jefes con su figura, dónde encontrarlos, su punto débil y lo que sueltan. Una marca dice cuáles ya venciste (visto verde) y cuáles solo has visto (ojo azul). */
public final class BeastScreen extends Veil {
	private static final List<List<Spec>> TABS = tabs(); private static final int[] TINT = {0xFF9070, 0xC890FF, 0xF0D890};
	private static final Map<String, List<ItemStack>> DROPS = new HashMap<>();
	private static int tab, scroll; private static final String[] PICK = {"", "", ""};
	public BeastScreen() { super(Component.translatable("potz.beast.title")); this.lookX = -.6f; this.lookY = .3f; this.tone = TINT[tab]; this.settle(); }

	private static List<List<Spec>> tabs() {
		List<Spec> mobs = new ArrayList<>(), lords = new ArrayList<>(), myths = new ArrayList<>(); for (Spec s : Spec.ALL.values()) { if (!Content.MOBS.containsKey(s.id())) continue; if (!s.boss()) mobs.add(s); else if (s.index() != Origin.INDEX && Ruins.byBoss(s.id()).myth()) myths.add(s); else lords.add(s); }
		mobs.sort(Comparator.comparingInt(Spec::tier)); Comparator<Spec> hard = Comparator.comparingInt(s -> Herald.stars(s, 0) * 100 + s.rank()); lords.sort(hard.thenComparingInt(s -> s.index() == Origin.INDEX ? 999 : s.index())); myths.sort(hard); return List.of(mobs, lords, myths);
	}
	private int kills(Spec s) { return Quests.count(this.minecraft_().player, "kill:" + s.id()); }
	private boolean known(Spec s) { return this.minecraft_().player != null && (this.kills(s) > 0 || s.boss() && Quests.count(this.minecraft_().player, "spoils:" + s.id()) > 0); }
	private static final Identifier DONE = tex("done"), SEEN = tex("seen"); private static final int GREEN = 0x7CF08C, BLUE = 0x7CC8FF;
	/** 2 vencido, 1 visto, 0 sin encontrar. */
	private int state(Spec s) { return this.known(s) ? 2 : this.minecraft_().player != null && Quests.count(this.minecraft_().player, "seen:" + s.id()) > 0 ? 1 : 0; }
	private static void badge(GuiGraphicsExtractor g, int state, float x, float y, float size) { if (state > 0) Signs.star(g, state == 2 ? DONE : SEEN, x, y, size, 64, 0xFFFFFFFF); }
	private static ItemStack icon(Spec s) { return s.boss() ? Herald.emblem(s.id()) : new ItemStack(Content.item(s.id() + "_spawn_egg")); }
	/** Lo que suelta, leído de la misma tabla de botín que usa el juego; los jefes añaden lo que reparten en mano. */
	private static List<ItemStack> drops(Spec s) {
		return DROPS.computeIfAbsent(s.id(), id -> { Set<String> l = new LinkedHashSet<>(); try (var in = Content.class.getResourceAsStream("/data/potz/loot_table/entities/" + id + ".json")) { if (in != null) { var m = Pattern.compile("\"name\": *\"([a-z0-9_:]+)\"").matcher(new String(in.readAllBytes(), StandardCharsets.UTF_8)); while (m.find()) l.add(m.group(1)); } } catch (Exception e) { Potz.LOG.warn("bestiario: {}", id, e); }
			List<ItemStack> out = new ArrayList<>(); if (s.boss()) { out.add(new ItemStack(Content.item("relic_" + id))); out.add(Trophy.of(id)); Systems.PETS.forEach((pet, boss) -> { if (boss.equals(id)) out.add(new ItemStack(Content.item("whistle_" + pet))); }); out.add(new ItemStack(Content.item("hunter_mark"))); } for (String n : l) { ItemStack x = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(n))); if (!x.isEmpty()) out.add(x); } return out; });
	}
	private List<Spec> list() { return TABS.get(tab); }
	private Spec picked() { for (Spec s : this.list()) if (s.id().equals(PICK[tab])) return s; for (Spec s : this.list()) if (this.known(s)) return s; return this.list().getFirst(); }

	@Override void paint(GuiGraphicsExtractor g, float dt, int rx, int ry) {
		if (this.minecraft_().player == null) return; int all = 0, got = 0, met = 0; for (List<Spec> l : TABS) for (Spec s : l) { all++; int k = this.state(s); if (k == 2) got++; else if (k == 1) met++; } this.tone = TINT[tab]; int rgb = this.tone; this.title(g, tr("potz.beast.title"), tr("potz.beast.count", got, all, met)); float tw = this.font.width(tr("potz.beast.count", got, all, met)) / 2f; badge(g, 2, this.w / 2f - tw - 8, 33.5f, 10); badge(g, 1, this.w / 2f + tw + 8, 33.5f, 10);
		for (int i = 0; i < 3; i++) { int q = i; this.button(g, "tab" + i, tr("potz.beast.tab." + i), 8 + i * 50, 44, 47, TINT[i], i == tab, () -> { tab = q; scroll = 0; }); }
		// la cuadrícula
		List<Spec> l = this.list(); Spec pick = this.picked(); int cols = 7, cell = 21, top = 64, rows = (this.h - 24 - top) / cell, most = Math.max(0, (l.size() + cols - 1) / cols - rows); scroll = Mth.clamp(scroll, 0, most);
		for (int i = 0; i < l.size(); i++) { int row = i / cols - scroll; if (row < 0 || row >= rows) continue; Spec s = l.get(i); int x = 8 + i % cols * cell, y = top + row * cell; int state = this.state(s); this.cell(g, "b" + s.id(), icon(s), x, y, 20, rgb, s == pick, () -> PICK[tab] = s.id()); if (state < 2) g.fill(x + 1, y + 1, x + 19, y + 19, a(state == 1 ? .3 : .6, NIGHT)); else g.outline(x, y, 20, 20, a(s == pick ? 1 : .8, s == pick ? GOLD : GREEN)); badge(g, state, x + 15, y + 15, 10); }
		if (most > 0) { int sh = rows * cell, sb = Math.max(12, sh * rows / (rows + most)), sy = top + (sh - sb) * scroll / most; g.fill(156, top, 158, top + sh, a(.5, NIGHT)); g.fill(156, sy, 158, sy + sb, a(1, rgb)); }
		this.page(g, pick, 166, 44, this.w - 174, this.h - 44 - 20, rgb, rx, ry);
	}

	private void page(GuiGraphicsExtractor g, Spec s, int x, int y, int wide, int high, int rgb, int rx, int ry) {
		int state = this.state(s); int stars = Herald.stars(s, 0), word = Herald.word(stars), fw = Math.min(96, wide * 2 / 5), fx = x + fw / 2 + 6, drop = 32, fh = high - drop - 58; var me = this.minecraft_().player; this.box(g, x, y, wide, high, rgb, .13);
		this.caps(g, tr("entity.potz." + s.id()), x + wide / 2f, y + 12, 1.3f, a(1, 0xFFFFFF), wide - 16); String w = tr("potz.sign.level." + word); int ww = this.font.width(w); this.stars(g, x + wide / 2f - ww / 2f - 3, y + 25, stars, 10, a(1, Signs.HEAT[word])); g.text(this.font, w, x + wide / 2 - ww / 2 + 29, y + 21, a(1, Signs.HEAT[word]));
		float fy = y + 36 + fh / 2f; shine(g, GLOW, fx, fy, fw * 1.9f, 0, rgb, .4); shine(g, SEAL, fx, fy, fw - 6, this.clock * .1f, rgb, .55); this.pose(g, s.id(), fx, fy, fw / 2f, fh / 2f);
		String mark = tr("potz.beast.state." + state); float mw = Math.min(fw - 14, this.font.width(mark)), my = y + high - drop - 11; text(g, this.font, mark, fx + (state > 0 ? 6 : 0), my, 1, a(1, state == 2 ? GREEN : state == 1 ? BLUE : DIM), fw - 14); badge(g, state, fx - mw / 2 - 2, my - .5f, 11);
		List<Component> say = new ArrayList<>(); Ruins.Site at = s.boss() ? Ruins.byBoss(s.id()) : null;
		if (at != null) say.add(point("potz.lodge.where", at.index() == Origin.INDEX ? Component.translatable("potz.beast.origin") : Component.empty().append(Component.translatable("dungeon.potz." + at.index())).append(" (").append(Component.translatable("potz.dim." + at.dim())).append(")")));
		else { String where = Contracts.where(s.id()); if (!where.isEmpty()) say.add(point("potz.lodge.where", Component.translatable("potz.where." + where).append(". ").append(Component.translatable("potz.when." + Contracts.when(s.id()))))); var in = Ruins.ALL.stream().filter(r -> r.mobs().contains(s.id())).limit(3).toList(); if (!in.isEmpty()) { var c = Component.empty(); for (int i = 0; i < in.size(); i++) c.append(i == 0 ? "" : ", ").append(Component.translatable("dungeon.potz." + in.get(i).index())); say.add(point("potz.beast.ruins", c)); } }
		{
			if (s.boss()) { int best = Quests.count(me, "time:" + s.id()); if (state == 2) say.add(point("potz.beast.won", Component.translatable("potz.beast.ranks", this.kills(s), Quests.count(me, "heroic:" + s.id()), Quests.count(me, "mythic:" + s.id())))); if (best > 0) say.add(point("potz.beast.best", Component.literal(best + " s"))); say.add(point("potz.beast.tip", Component.translatable("boss.potz." + s.id() + ".tip"))); }
			else { say.add(point("potz.beast.power", Component.translatable("potz.beast.stats", (int) s.hp(), java.math.BigDecimal.valueOf(s.dmg()).stripTrailingZeros().toPlainString()))); say.add(point("potz.beast.tip", Component.translatable("beast.potz." + s.id()))); if (state == 2) say.add(point("potz.beast.won", Component.literal(String.valueOf(this.kills(s))))); }
		}
		int tx = x + fw + 14; this.say(g, say, tx, y + 38, x + wide - 8 - tx, high - drop - 44, PALE); int dy = y + high - drop + 4; Rescue.band(g, x + wide / 2, dy - 4, wide / 2 - 6, 1, .6, rgb); g.text(this.font, tr("potz.beast.drops"), x + 9, dy + 6, a(1, GOLD)); int ix = x + 15 + this.font.width(tr("potz.beast.drops"));
		for (ItemStack d : drops(s)) { if (ix + 20 > x + wide - 6) break; if (this.cell(g, "", d, ix, dy, 20, rgb, false, null)) g.setTooltipForNextFrame(this.font, d, rx, ry); ix += 22; }
	}

	@Override void rim(GuiGraphicsExtractor g) { text(g, this.font, tr("potz.beast.keys"), this.w / 2f, this.h - 8, 1, a(.75, DIM), this.w - 130); this.button(g, "back", "< " + tr("potz.ui.back"), 6, 6, 56, this.tint, false, this::onClose); }
	/** Vuelve al Refugio, de donde se abrió. */
	@Override public void onClose() { this.minecraft_().gui.setScreen(null); net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new com.potz.Hub.Act(com.potz.Hub.OPEN, 0, 0)); }
	@Override public boolean mouseScrolled(double x, double y, double dx, double dy) { scroll -= (int) Math.signum(dy); return true; }
	@Override public boolean keyPressed(KeyEvent e) {
		var o = this.minecraft_().options; if (PotzClient.hub.matches(e) || o.keyInventory.matches(e)) { this.minecraft_().gui.setScreen(null); return true; } if (e.isEscape()) { this.onClose(); return true; }
		int d = o.keyRight.matches(e) || e.isRight() ? 1 : o.keyLeft.matches(e) || e.isLeft() ? -1 : o.keyDown.matches(e) || e.isDown() ? 7 : o.keyUp.matches(e) || e.isUp() ? -7 : 0; if (d != 0) { List<Spec> l = this.list(); int i = Mth.clamp(l.indexOf(this.picked()) + d, 0, l.size() - 1); PICK[tab] = l.get(i).id(); int rows = (this.h - 88) / 21; if (i / 7 < scroll) scroll = i / 7; if (i / 7 >= scroll + rows) scroll = i / 7 - rows + 1; this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, .3f, 1.3f); } return true;
	}
}
