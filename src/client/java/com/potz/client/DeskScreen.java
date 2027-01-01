package com.potz.client;

import static com.potz.client.Rescue.a;
import static com.potz.client.Rescue.band;
import static com.potz.client.Rescue.mix;
import static com.potz.client.Rescue.text;

import com.potz.Content;
import com.potz.Desk;
import com.potz.Gear;
import com.potz.Herald;
import com.potz.Pets;
import com.potz.Systems;
import com.potz.Trinkets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** Forja, altar, tiendas, cronista, Torre y mascotas. Solo dibuja lo que manda {@link Desk} y avisa de lo que se pulsa. */
public final class DeskScreen extends Veil {
	private Desk.View v; private String sel = ""; private int tick, scroll; private boolean told; private int aim; private String foot;
	private DeskScreen(Desk.View v) { super(v.title()); this.v = v; this.tone = mix(v.rgb() & 0xFFFFFF, 0xFFFFFF, .15f); this.lookX = v.kind() == Desk.SHOP ? .5f : v.kind() == Desk.ALTAR ? 1.5f : 0; this.lookY = 1; this.settle(); this.pick(); }
	static void register() {
		ClientPlayNetworking.registerGlobalReceiver(Desk.View.TYPE, (o, c) -> {
			var mc = c.client(); DeskScreen now = mc.gui.screen() instanceof DeskScreen d ? d : null; if (o.kind() == Desk.CLOSED) { if (now != null) { now.told = true; now.onClose(); } return; } if (!o.fresh()) { if (now != null) now.update(o); return; }
			if (now != null) now.told = true; DeskScreen d = new DeskScreen(o); mc.gui.setScreen(d); d.sound(o.kind() == Desk.FORGE ? SoundEvents.SMITHING_TABLE_USE : o.kind() == Desk.ALTAR ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BOOK_PAGE_TURN, .5f, .8f);
		});
	}
	private void send(String key) { ClientPlayNetworking.send(new Desk.Press(key)); }
	private Desk.Entry at(String key) { for (Desk.Entry e : this.v.list()) if (e.key().equals(key)) return e; return null; }
	/** Siempre hay algo elegido: en la forja, lo que se lleva en la mano. */
	private void pick() {
		if (this.at(this.sel) != null) return; this.sel = this.v.list().isEmpty() ? "" : this.v.list().getFirst().key(); var me = this.minecraft_().player; if (this.v.kind() == Desk.FORGE && me != null && this.at("i" + me.getInventory().getSelectedSlot()) != null) this.sel = "i" + me.getInventory().getSelectedSlot();
	}
	private void update(Desk.View n) {
		Desk.Entry was = this.at(this.sel); Desk.View o = this.v; this.v = n; Desk.Entry now = this.at(this.sel); this.pick(); if (was == null || now == null) return;
		if (n.kind() == Desk.FORGE && Gear.level(now.icon()) > Gear.level(was.icon())) { this.burst(this.forgeX(), 104, 0xFF9040, Gear.level(now.icon()) == Gear.MAX ? 130 : 70); this.sound(SoundEvents.ANVIL_USE, .35f, 1.2f); }
		if (n.kind() == Desk.SHOP && n.marks() < o.marks()) { this.burst(this.w - 79, 78, GOLD, 40); this.sound(SoundEvents.EXPERIENCE_ORB_PICKUP, .5f, 1.3f); }
	}
	@Override public void tick() { var me = this.minecraft_().player; if (me == null || !me.isAlive() || com.potz.Revive.down(me)) { this.onClose(); return; } if (++this.tick % 30 == 0) this.send(""); }
	@Override public void removed() { if (!this.told) { this.told = true; if (this.minecraft_().getConnection() != null) this.send("x"); } super.removed(); }

	@Override void paint(GuiGraphicsExtractor g, float dt, int rx, int ry) {
		this.title(g, this.v.title().getString(), this.v.note().getString().isEmpty() ? null : this.v.note().getString());
		switch (this.v.kind()) { case Desk.FORGE -> this.forge(g, rx, ry); case Desk.ALTAR -> this.altar(g); case Desk.SHOP -> this.shop(g, rx, ry); case Desk.PET -> this.pet(g, rx, ry); default -> this.cards(g); }
	}
	@Override void rim(GuiGraphicsExtractor g) { text(g, this.font, this.foot != null ? this.foot : tr(this.v.kind() == Desk.ALTAR ? "potz.desk.keys.altar" : "potz.desk.keys"), this.w / 2f, this.h - 8, 1, this.foot != null ? a(1, GOLD) : a(.75, DIM), this.w - 130); this.foot = null; this.button(g, "close", "< " + tr("potz.desk.close"), 6, 6, 56, this.tint, false, this::onClose); }
	private void tip(GuiGraphicsExtractor g, ItemStack s, int rx, int ry) { g.setTooltipForNextFrame(this.font, s, rx, ry); }

	// ---------------------------------------------------------------- forja
	private int forgeX() { return (98 + this.w - 164) / 2; }
	private static int have(net.minecraft.world.entity.player.Player p, Item i) { int n = 0; var v = p.getInventory(); for (int k = 0; k < v.getContainerSize(); k++) if (v.getItem(k).is(i)) n += v.getItem(k).getCount(); return n; }
	private void forge(GuiGraphicsExtractor g, int rx, int ry) {
		int rgb = 0xFF9040, top = 44, rows = (this.h - 30 - top - 12) / 21, cx = this.forgeX(); var me = this.minecraft_().player; List<Desk.Entry> l = this.v.list(); this.caps(g, tr("potz.forge.yours"), 50, top, 1, a(1, mix(rgb, 0xFFFFFF, .5f)), 84); band(g, 50, top + 8, 44, 1, .8, rgb);
		if (l.isEmpty()) { this.wrap(g, tr("potz.forge.none"), 50, top + 18, 84, a(1, DIM), 12); return; } this.scroll = Mth.clamp(this.scroll, 0, Math.max(0, (l.size() + 3) / 4 - rows));
		for (int i = 0; i < l.size(); i++) { int y = top + 14 + (i / 4 - this.scroll) * 21; if (i / 4 < this.scroll || i / 4 >= this.scroll + rows) continue; Desk.Entry e = l.get(i); int x = 8 + i % 4 * 21, lv = Gear.level(e.icon()); if (this.cell(g, "g" + e.key(), e.icon(), x, y, 20, rgb, e.key().equals(this.sel), () -> this.sel = e.key())) this.tip(g, e.icon(), rx, ry); if (lv > 0) { g.pose().pushMatrix(); g.pose().translate(x + 1.5f, y + 1.5f); g.pose().scale(.6f, .6f); g.text(this.font, "+" + lv, 0, 0, a(1, lv == Gear.MAX ? GOLD : 0xFFFFFF)); g.pose().popMatrix(); } }
		if ((l.size() + 3) / 4 > rows) text(g, this.font, tr("potz.desk.wheel"), 50, this.h - 22, .8f, a(1, DIM), 84);
		Desk.Entry e = this.at(this.sel); if (e == null) return; ItemStack s = e.icon(); int lv = Gear.level(s); boolean max = lv >= Gear.MAX;
		shine(g, GLOW, cx, 104, 190, 0, rgb, .4 + .1 * this.pulse(2)); shine(g, SEAL, cx, 104, 116, this.clock * .1f, rgb, .6); if (lv > 0) shine(g, FLARE, cx, 104, 60 + lv * 9, this.clock * .2f, max ? GOLD : 0xFF7030, .12 + .05 * lv); item(g, s, cx, 104 + (float) Math.sin(this.clock * 1.6) * 2, 56); if (this.in(cx - 30, 74, 60, 60)) this.tip(g, s, rx, ry);
		int y = this.wrap(g, s.getHoverName().getString(), cx, 56, 150, a(1, PALE), 1); for (int i = 0; i < Gear.MAX; i++) gem(g, cx - 54 + i * 12, 168, i < lv ? 3.4f : 2.6f, i < lv ? a(1, max ? GOLD : mix(0xFF7030, 0xFFE080, i / 10f)) : i == lv ? a(.35 + .5 * this.pulse(4), GOLD) : 0xFF4A4458); this.caps(g, max ? tr("potz.ui.max") : tr("potz.forge.level", lv, Gear.MAX), cx, 180, 1, a(1, max ? GOLD : PALE), 150);
		// qué cambia y qué cuesta
		int px = this.w - 156, pw = 148, py = 44, high = this.h - 44 - 28; this.box(g, px, py, pw, high, rgb, .14); int q = py + 8; g.text(this.font, tr(max ? "potz.forge.now" : "potz.forge.gain"), px + 8, q, a(1, GOLD)); q += 12;
		for (String[] r : gains(s, lv, max)) { List<net.minecraft.util.FormattedCharSequence> name = this.font.split(Component.literal(r[0]), pw - 16); for (var n : name) { g.text(this.font, n, px + 8, q, a(1, PALE)); q += 9; } g.text(this.font, r[1], px + 14, q, a(1, DIM)); if (!max) { int w = this.font.width(r[1]); g.text(this.font, "->", px + 18 + w, q, a(1, GOLD)); g.text(this.font, r[2], px + 32 + w, q, a(1, OK)); } q += 12; }
		if (max) return; Gear.Cost c = Gear.cost(s); boolean free = me.isCreative(), ok = free || me.experienceLevel >= c.levels(); int cy = py + high - 30 - c.items().size() * 18; g.text(this.font, tr("potz.forge.cost"), px + 8, cy - 4, a(1, GOLD)); cy += 8;
		for (var m : c.items().entrySet()) { int n = have(me, m.getKey()); boolean y1 = free || n >= m.getValue(); ok &= y1; ItemStack k = new ItemStack(m.getKey()); g.item(k, px + 8, cy); String num = n + "/" + m.getValue(); int nw = this.font.width(num); float fit = Math.min(1, (pw - 40 - nw) / (float) this.font.width(k.getHoverName())); g.pose().pushMatrix(); g.pose().translate(px + 27, cy + 4 + (1 - fit) * 4); g.pose().scale(fit, fit); g.text(this.font, k.getHoverName(), 0, 0, a(1, PALE)); g.pose().popMatrix(); g.text(this.font, num, px + pw - 8 - nw, cy + 4, a(1, y1 ? OK : BAD)); if (this.in(px + 6, cy, pw - 12, 17)) this.tip(g, k, rx, ry); cy += 18; }
		boolean xp = free || me.experienceLevel >= c.levels(); g.text(this.font, tr("potz.ui.forge.levels", c.levels()), px + 8, cy + 3, a(1, xp ? OK : BAD));
		if (ok) this.button(g, "up", tr("potz.forge.up", lv + 1), cx - 62, this.h - 46, 124, GOLD, true, () -> this.send(e.key())); else text(g, this.font, tr("potz.forge.lack"), cx, this.h - 39, 1, a(1, BAD), 150); text(g, this.font, tr("potz.ui.forge.safe"), cx, this.h - 23, 1, a(.9, DIM), 160);
	}
	private static String num(double v) { return java.math.BigDecimal.valueOf(v).setScale(2, java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString(); }
	private static double sum(ItemStack s, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a) { double n = 0; for (var e : s.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers()) if (e.attribute().is(a)) n += e.modifier().amount(); return n; }
	/** Cifras de ahora y del nivel siguiente, con las mismas cuentas que aplica el servidor. */
	private static List<String[]> gains(ItemStack s, int lv, boolean max) {
		List<String[]> out = new ArrayList<>(); ItemStack n = s.copy(); int to = max ? lv : lv + 1; Gear.set(n, to);
		switch (Gear.kind(s)) {
			case WEAPON -> { out.add(new String[] {tr("potz.forge.damage"), num(1 + sum(s, Attributes.ATTACK_DAMAGE)), num(1 + sum(n, Attributes.ATTACK_DAMAGE))}); }
			case ARMOR -> { for (var a : List.of(Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS, Attributes.MAX_HEALTH)) if (sum(n, a) != 0) out.add(new String[] {tr(a.value().getDescriptionId()), num(sum(s, a)), num(sum(n, a))}); }
			case RANGED -> out.add(new String[] {tr("potz.forge.shot"), "+" + 6 * lv + "%", "+" + 6 * to + "%"});
			default -> {
				if (s.getItem() instanceof Trinkets.Jewel j) j.data.stats().entrySet().stream().sorted(java.util.Map.Entry.comparingByKey()).forEach(e -> { String was = Systems.line(e.getKey(), e.getValue() * (1 + .12 * lv)).getString(), now = Systems.line(e.getKey(), e.getValue() * (1 + .12 * to)).getString(); int c = was.indexOf(' '); out.add(new String[] {was.substring(c + 1), was.substring(0, c), now.substring(0, now.indexOf(' '))}); });
				else if (s.getItem() instanceof Pets.Whistle) { out.add(new String[] {tr("potz.forge.petlife"), "+" + 18 * lv + "%", "+" + 18 * to + "%"}); out.add(new String[] {tr("potz.forge.pethit"), "+" + 14 * lv + "%", "+" + 14 * to + "%"}); }
				else if (s.getItem() instanceof Pets.Tack) out.add(new String[] {tr("potz.forge.tack"), "+" + 12 * lv + "%", "+" + 12 * to + "%"});
			}
		} return out;
	}

	// ---------------------------------------------------------------- altar
	private void altar(GuiGraphicsExtractor g) {
		int rgb = this.tone, x = 8, y = 44, high = this.h - 44 - 24, lw = Math.min(170, this.w * 34 / 100); String id = this.v.figure(); this.box(g, x, y, lw, high, rgb, .12); int cx = x + lw / 2, fh = high - 74; shine(g, GLOW, cx, y + 8 + fh / 2f, 200, 0, rgb, .4); shine(g, SEAL, cx, y + 8 + fh / 2f, fh * 1.05f, this.clock * .08f, rgb, .5); this.pose(g, id, cx, y + 6 + fh / 2f, lw / 2f - 8, fh / 2f);
		List<Component> say = new ArrayList<>(); String e = "boss.potz." + id; say.add(Component.translatableWithFallback(e + ".epithet", "").withStyle(net.minecraft.ChatFormatting.ITALIC)); say.add(point("potz.beast.tip", Component.translatable(e + ".tip"))); this.say(g, say, x + 9, y + high - 62, lw - 18, 56, PALE);
		int rx = x + lw + 10, rw = this.w - 8 - rx, rh = (high - 12) / 3; this.aim = 0; for (int i = 0; i < this.v.list().size(); i++) if (this.v.list().get(i).on() && this.in(rx, y + i * (rh + 6), rw, rh)) this.aim = i; // Intro entra en la que se señala o, si no hay ninguna, en Normal
		for (int i = 0; i < this.v.list().size(); i++) { Desk.Entry r = this.v.list().get(i); int ry = y + i * (rh + 6), hot = Signs.HEAT[Herald.word(r.stars())]; boolean on = r.on() && this.in(rx, ry, rw, rh); if (on) { this.spot("rank" + i, () -> this.send(r.key())); shine(g, GLOW, rx + rw / 2f, ry + rh / 2f, rw, 0, hot, .3); } this.box(g, rx, ry, rw, rh, r.on() ? hot : 0x605A70, on ? .34 : .16);
			item(g, r.icon(), rx + 20, ry + rh / 2f, 24); int tx = rx + 38, tw = rw - 46; this.caps(g, r.name().getString(), tx + 40, ry + 11, 1.3f, a(1, r.on() ? 0xFFFFFF : DIM), 80); this.stars(g, rx + rw - 36, ry + 10, r.stars(), 10, a(r.on() ? 1 : .5, hot)); List<Component> say2 = new ArrayList<>(r.lines()); if (!r.on()) say2.add(r.act().copy().withStyle(z -> z.withColor(BAD))); this.say(g, say2, tx, ry + 20, tw, rh - 23, r.on() ? PALE : DIM); if (on) this.foot = r.act().getString(); if (r.on()) this.button(g, "go" + i, tr("potz.desk.enter") + (i == this.aim ? " [Enter]" : " [" + (i + 1) + "]"), rx + rw - 146, ry + 3, 78, hot, i == this.aim, () -> this.send(r.key())); }
	}

	// ---------------------------------------------------------------- tienda
	private void shop(GuiGraphicsExtractor g, int rx, int ry) {
		int rgb = this.tone, px = this.w - 150, pw = 142, y = 44, high = this.h - 44 - 24; ItemStack mark = new ItemStack(Content.item("hunter_mark")); String have = String.valueOf(this.v.marks()); int mw = this.font.width(have); item(g, mark, this.w - 18, 14, 16); g.text(this.font, have, this.w - 30 - mw, 10, a(1, GOLD)); if (this.in(this.w - 34 - mw, 4, mw + 28, 20)) this.tip(g, mark, rx, ry);
		shine(g, GLOW, 46, this.h * .6f, 150, 0, rgb, .35); this.pose(g, this.v.figure(), 46, 128, 40, 70); int gx = 92, cw = 34, ch = 42, cols = Math.max(3, (px - 8 - gx) / cw), rows = Math.max(1, high / ch); List<Desk.Entry> l = this.v.list(); this.scroll = Mth.clamp(this.scroll, 0, Math.max(0, (l.size() + cols - 1) / cols - rows));
		for (int i = 0; i < l.size(); i++) { int row = i / cols - this.scroll; if (row < 0 || row >= rows) continue; Desk.Entry e = l.get(i); int x = gx + i % cols * cw, q = y + row * ch; boolean lit = e.key().equals(this.sel), on = this.in(x, q, cw - 4, ch - 4); if (on) { this.spot("o" + e.key(), () -> this.sel = e.key()); } if (lit) shine(g, GLOW, x + 15, q + 19, 64, 0, rgb, .5); g.fillGradient(x, q, x + cw - 4, q + ch - 4, a(.86, mix(NIGHT, rgb, lit ? .34f : on ? .24f : .1f)), a(.9, NIGHT)); g.outline(x, q, cw - 4, ch - 4, a(lit || on ? 1 : .35, lit ? GOLD : rgb)); g.item(e.icon(), x + 7, q + 5); g.itemDecorations(this.font, e.icon(), x + 7, q + 5);
			String c = String.valueOf(e.price()); int w = this.font.width(c); item(g, mark, x + 15 + w / 2f, q + 30, 9); g.text(this.font, c, x + 9 - w / 2, q + 26, a(1, e.on() ? GOLD : BAD)); }
		if ((l.size() + cols - 1) / cols > rows) text(g, this.font, tr("potz.desk.wheel"), (gx + px - 8) / 2f, this.h - 20, .8f, a(1, DIM), 120);
		Desk.Entry e = this.at(this.sel); if (e == null) return; this.box(g, px, y, pw, high, rgb, .14); int cx = px + pw / 2; shine(g, GLOW, cx, y + 32, 110, 0, rgb, .5); shine(g, SEAL, cx, y + 32, 58, this.clock * .12f, rgb, .6); item(g, e.icon(), cx, y + 32, 32); if (this.in(cx - 18, y + 14, 36, 36)) this.tip(g, e.icon(), rx, ry);
		int q = this.wrap(g, e.name().getString() + (e.icon().getCount() > 1 ? " ×" + e.icon().getCount() : ""), cx, y + 64, pw - 12, a(1, 0xFFFFFF), 2); this.say(g, e.lines(), px + 9, q + 3, pw - 18, y + high - 34 - q, 0xD8CFBC);
		if (e.on()) this.button(g, "buy", tr("potz.shop.buyfor", e.price()), px + 9, y + high - 22, pw - 18, GOLD, true, () -> this.send(e.key())); else text(g, this.font, tr("potz.shop.lack", e.price() - this.v.marks()), cx, y + high - 14, 1, a(1, BAD), pw - 14);
	}

	// ---------------------------------------------------------------- tarjetas
	private void cards(GuiGraphicsExtractor g) {
		List<Desk.Entry> l = this.v.list(); int n = l.size(); if (n == 0) return; boolean few = n <= 3; int per = few ? n : 4, rows = (n + per - 1) / per, gap = 8, wide = Math.min(few ? 132 : 98, (this.w - 16 - gap * (per - 1)) / per), high = few ? Math.min(164, this.h - 74) : (this.h - 76 - gap * (rows - 1)) / Math.max(2, rows), rgb = this.tone;
		for (int i = 0; i < n; i++) {
			Desk.Entry e = l.get(i); int in = Math.min(per, n - i / per * per), x = this.w / 2 - (in * wide + (in - 1) * gap) / 2 + i % per * (wide + gap), y = 46 + i / per * (high + gap), cx = x + wide / 2; boolean on = this.in(x, y, wide, high); if (on) shine(g, GLOW, cx, y + high / 2f, wide * 1.5f, 0, rgb, .25); this.box(g, x, y, wide, high, rgb, on ? .26 : .14);
			int iy = few ? y + 24 : y + 18; shine(g, SEAL, cx, iy, few ? 56 : 40, this.clock * .1f, rgb, .5); item(g, e.icon(), cx, iy, few ? 26 : 18); int q = this.wrap(g, e.name().getString(), cx, few ? y + 48 : y + 33, wide - 10, a(1, 0xFFFFFF), 2); if (e.stars() > 0) { this.stars(g, cx, q + 5, e.stars(), few ? 11 : 9, a(1, Signs.HEAT[Herald.word(e.stars())])); q += 14; }
			if (!e.lines().isEmpty()) this.say(g, e.lines(), x + 8, q + 2, wide - 16, y + high - 24 - q, 0xD8CFBC); if (e.on()) this.button(g, "card" + e.key(), e.act().getString(), x + 8, y + high - 20, wide - 16, rgb, few, () -> this.send(e.key()));
		}
	}

	// ---------------------------------------------------------------- mascota
	private void pet(GuiGraphicsExtractor g, int rx, int ry) {
		int rgb = this.tone, y = 46, high = this.h - 46 - 26, lw = 130; shine(g, GLOW, 8 + lw / 2f, y + high / 2f, 210, 0, rgb, .4); shine(g, SEAL, 8 + lw / 2f, y + high / 2f, 120, this.clock * .08f, rgb, .5); this.pose(g, this.v.figure(), 8 + lw / 2f, y + high / 2f - 8, lw / 2f, high / 2f - 14); int sx = 8 + lw + 12, sw = 124, bx = sx + sw + 12, n = 0; this.caps(g, tr("potz.pet.worn"), sx + sw / 2f, y, 1, a(1, mix(rgb, 0xFFFFFF, .5f)), sw); this.caps(g, tr("potz.pet.bag"), (bx + this.w - 8) / 2f, y, 1, a(1, mix(rgb, 0xFFFFFF, .5f)), this.w - 8 - bx);
		for (Desk.Entry e : this.v.list()) {
			if (e.key().equals("call")) { this.button(g, "call", e.name().getString(), 8 + lw / 2 - 56, y + high - 14, 112, GOLD, true, () -> this.send("call")); continue; } boolean worn = e.key().startsWith("s"); int i = worn ? e.key().charAt(1) - '0' : n++, x = worn ? sx : bx + i % Math.max(1, (this.w - 8 - bx) / 24) * 24, q = worn ? y + 12 + i * 46 : y + 12 + i / Math.max(1, (this.w - 8 - bx) / 24) * 24;
			if (!worn) { if (this.cell(g, e.key(), e.icon(), x, q, 22, rgb, false, () -> this.send(e.key()))) this.tip(g, e.icon(), rx, ry); continue; }
			this.box(g, x, q, sw, 42, rgb, .12); if (this.cell(g, "", e.icon(), x + 5, q + 5, 20, rgb, false, null) && !e.icon().isEmpty()) this.tip(g, e.icon(), rx, ry); g.text(this.font, e.name(), x + 30, q + 5, a(1, GOLD)); this.say(g, e.lines(), x + 30, q + 15, sw - 36, e.on() ? 11 : 22, e.on() ? PALE : DIM); if (e.on()) this.button(g, "take" + i, e.act().getString(), x + 30, q + 26, sw - 36, rgb, false, () -> this.send(e.key()));
		}
		if (n == 0) this.wrap(g, tr("potz.pet.nobag"), (bx + this.w - 8) / 2, y + 16, this.w - 12 - bx, a(1, DIM), 9); else text(g, this.font, tr("potz.pet.puthow"), (bx + this.w - 8) / 2f, y + high - 6, 1, a(1, DIM), this.w - 12 - bx);
	}

	@Override public boolean mouseScrolled(double x, double y, double dx, double dy) { this.scroll -= (int) Math.signum(dy); return true; }
	@Override public boolean keyPressed(KeyEvent e) { if (e.isEscape() || this.minecraft_().options.keyInventory.matches(e)) { this.onClose(); return true; } int k = e.key(), n = k == com.mojang.blaze3d.platform.InputConstants.KEY_RETURN || k == com.mojang.blaze3d.platform.InputConstants.KEY_NUMPADENTER ? this.aim : k - com.mojang.blaze3d.platform.InputConstants.KEY_1; if (this.v.kind() == Desk.ALTAR && n >= 0 && n < this.v.list().size() && this.v.list().get(n).on()) this.send(this.v.list().get(n).key()); return true; }
}
