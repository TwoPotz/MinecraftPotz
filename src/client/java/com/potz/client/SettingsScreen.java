package com.potz.client;

import static com.potz.client.Rescue.a;
import static com.potz.client.Rescue.mix;
import static com.potz.client.Rescue.text;

import com.potz.Config;
import com.potz.Config.Knob;
import com.potz.Tune;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/** config/potz.json dentro del juego. Los valores del servidor llegan de él y se le mandan al soltar; los de cada pantalla se guardan aquí. */
public final class SettingsScreen extends Veil {
	private static final int[] TINT = {0xFF8A4C, 0xFF5A6A, 0x6CC8FF, 0xB89CFF}; private static final int ROW = 22;
	private static int page;
	private final Map<String, Double> now = new LinkedHashMap<>(), sent = new LinkedHashMap<>(); private boolean edit; private Knob held, over; private int barX, barW, pick, wait;
	public SettingsScreen(Tune.View v) { super(Component.translatable("potz.tune.title")); this.take(v); this.tone = TINT[page]; this.settle(); }

	static void register() {
		ClientPlayNetworking.registerGlobalReceiver(Tune.View.TYPE, (o, c) -> { if (c.client().gui.screen() instanceof SettingsScreen s) s.take(o); else if (o.open()) c.client().gui.setScreen(new SettingsScreen(o)); });
	}
	/** Lo que se esté moviendo ahora mismo no se pisa. */
	private void take(Tune.View v) {
		this.edit = v.edit(); this.sent.clear(); this.sent.putAll(v.values()); v.values().forEach((id, x) -> { if (this.wait == 0 && (this.held == null || !this.held.id().equals(id))) this.now.put(id, x); });
		for (Knob k : Config.KNOBS) if (k.mine()) this.now.put(k.id(), Config.get().read(k.id()));
	}
	private boolean may(Knob k) { return this.edit || k.mine(); }
	private double value(Knob k) { return this.now.getOrDefault(k.id(), Config.get().read(k.id())); }
	private void put(Knob k, double v) {
		if (!this.may(k)) return; v = Mth.clamp(Math.round(v / k.step()) * k.step(), k.min(), k.max()); if (Math.abs(v - this.value(k)) < 1e-6) return; this.now.put(k.id(), v); this.sound(SoundEvents.NOTE_BLOCK_HAT.value(), .25f, 1 + .8f * (float) ((v - k.min()) / (k.max() - k.min())));
		if (k.mine()) { double x = v; Config.edit(c -> c.write(k.id(), x)); } else this.wait = 8;
	}
	/** Solo viaja lo que ha cambiado, y solo cuando se suelta o pasa un momento. */
	private void flush() {
		this.wait = 0; Map<String, Double> m = new LinkedHashMap<>(); for (Knob k : Config.KNOBS) if (!k.mine() && this.edit && this.sent.containsKey(k.id()) && Math.abs(this.value(k) - this.sent.get(k.id())) > 1e-6) m.put(k.id(), this.value(k));
		if (m.isEmpty()) return; this.sent.putAll(m); if (ClientPlayNetworking.canSend(Tune.Set.TYPE)) ClientPlayNetworking.send(new Tune.Set(m));
	}
	@Override public void tick() { if (this.minecraft_().player == null) { this.onClose(); return; } if (this.wait > 0 && this.held == null && --this.wait == 0) this.flush(); }
	private static List<Knob> knobs() { return Config.KNOBS.stream().filter(k -> k.page() == page).toList(); }
	private static double good(Knob k) { return new Config().read(k.id()); }
	private String show(Knob k, double v) { return k.kind() == 'b' ? tr(v >= .5 ? "potz.tune.on" : "potz.tune.off") : k.id().equals("attackers") && v < .5 ? tr("potz.tune.auto") : k.kind() == '%' ? Math.round(v * 100) + " %" : k.id().equals("revive_seconds") ? Math.round(v) + " s" : String.valueOf(Math.round(v)); }
	/** Qué punto de partida coincide con lo que hay, o -1. */
	private int preset() { for (int i = 0; i < 3; i++) { boolean all = true; for (var e : Config.preset(i).entrySet()) all &= Math.abs(this.now.getOrDefault(e.getKey(), e.getValue()) - e.getValue()) < 1e-6; if (all) return i; } return -1; }

	@Override void paint(GuiGraphicsExtractor g, float dt, int rx, int ry) {
		this.tone = TINT[page]; int rgb = this.tint, wide = Math.min(380, this.w - 24), x = (this.w - wide) / 2; this.title(g, tr("potz.tune.title"), this.edit ? tr("potz.tune.sub") : tr("potz.tune.locked")); this.over = null;
		int tab = (wide - 12) / 4; for (int i = 0; i < 4; i++) { int q = i; this.button(g, "tab" + i, tr("potz.tune.page." + i), x + i * (tab + 4), 42, tab, TINT[i], i == page, () -> this.turn(q)); }
		List<Knob> l = knobs(); int y = 61, step = Math.min(ROW + 8, (this.h - 64 - y) / 5); this.box(g, x, y, wide, step * l.size() + 4, rgb, .1); y += 3;
		for (int i = 0; i < l.size(); i++, y += step) this.row(g, l.get(i), i, x + 8, y, wide - 16, step - 1, rgb);
		// qué hace el elegido, a tamaño normal y en un sitio fijo
		Knob k = this.held != null ? this.held : l.get(Mth.clamp(this.pick, 0, l.size() - 1)); int sy = y + 4; for (var c : this.font.split(Component.translatable("potz.tune." + k.id() + ".d"), wide - 12)) { g.text(this.font, c, this.w / 2 - this.font.width(c) / 2, sy, a(1, mix(PALE, rgb, .2f))); sy += 10; }
		int by = this.h - 36, bw = Math.min(84, (wide - 100) / 3), on = this.preset(); text(g, this.font, tr("potz.tune.preset"), x + 46, by + 7.5f, 1, a(1, DIM), 90); for (int i = 0; i < 3; i++) { int q = i; if (this.edit) this.button(g, "set" + i, tr("potz.tune.preset." + i), x + 98 + i * (bw + 4), by, bw, GOLD, on == i, () -> { Config.preset(q).forEach(this.now::put); this.flush(); this.burst(this.mx, this.my, GOLD, 30); }); }
	}
	private void turn(int p) { this.flush(); page = Math.floorMod(p, 4); this.pick = 0; }
	private void row(GuiGraphicsExtractor g, Knob k, int i, int x, int y, int wide, int high, int rgb) {
		boolean may = this.may(k), on = this.held == k || this.held == null && this.in(x - 4, y, wide + 8, high); if (on) { this.over = k; this.pick = i; } boolean lit = on || this.pick == i; double v = this.value(k); int ctl = Math.min(150, wide * 2 / 5), cx = x + wide - ctl, cy = y + high / 2 - 7, say = wide - ctl - 12;
		if (lit) g.fillGradient(x - 4, y, x + wide + 4, y + high, a(.3, mix(NIGHT, rgb, .5f)), a(.12, rgb)); if (i > 0) Rescue.band(g, x + wide / 2, y - 1, wide / 2, 1, .35, rgb);
		String name = tr("potz.tune." + k.id()), mine = k.mine() ? " (" + tr("potz.tune.mine") + ")" : ""; float q = Math.min(1, say / (float) this.font.width(name + mine)); g.pose().pushMatrix(); g.pose().translate(x, y + high / 2f - 4); g.pose().scale(q, q); g.text(this.font, name, 0, 0, a(1, may ? lit ? 0xFFFFFF : PALE : DIM)); if (k.mine()) g.text(this.font, mine, this.font.width(name), 0, a(1, rgb)); g.pose().popMatrix();
		if (k.kind() == 'b') { boolean yes = v >= .5; int w = 54, bx = cx + ctl - w; if (!may) { text(g, this.font, this.show(k, v), bx + w / 2f, cy + 7.5f, 1, a(1, DIM), w); return; } this.button(g, k.id(), this.show(k, v), bx, cy, w, yes ? OK : BAD, yes, () -> { this.put(k, yes ? 0 : 1); this.flush(); }); return; }
		// la barra, con una marca en lo recomendado
		int val = 50, bx = cx, bw = ctl - val - 6, my = cy + 7; double t = (v - k.min()) / (k.max() - k.min()), d = (good(k) - k.min()) / (k.max() - k.min()); int kx = bx + (int) Math.round(bw * t); if (this.held == k || on && this.held == null) { this.barX = bx; this.barW = bw; }
		g.fill(bx, my - 2, bx + bw, my + 2, a(.8, NIGHT)); g.outline(bx - 1, my - 3, bw + 2, 6, a(may ? .5 : .25, rgb)); if (kx > bx) g.fillGradient(bx, my - 2, kx, my + 2, a(may ? 1 : .4, mix(rgb, 0xFFFFFF, .25f)), a(may ? .9 : .35, rgb)); int dx = bx + (int) Math.round(bw * d); g.fill(dx, my - 5, dx + 1, my + 5, a(.9, GOLD));
		if (may && lit) shine(g, GLOW, kx, my, 26, 0, rgb, .7); gem(g, kx, my, may ? lit ? 5 : 4 : 3, a(1, may ? lit ? 0xFFFFFF : PALE : DIM)); text(g, this.font, this.show(k, v), cx + ctl - val / 2f, my + .5f, 1, a(1, !may ? DIM : Math.abs(v - good(k)) < 1e-6 ? GOLD : 0xFFFFFF), val);
		if (on && may && this.held == null && this.in(bx - 4, y, bw + 8, high)) this.spot(k.id(), () -> { });
	}
	@Override void rim(GuiGraphicsExtractor g) { text(g, this.font, tr("potz.tune.keys"), this.w / 2f, this.h - 9, 1, a(.8, DIM), this.w - 20); this.button(g, "back", "< " + tr("potz.ui.back"), 6, 6, 56, this.tint, false, this::onClose); }

	private void drag(double x) { if (this.held != null && this.barW > 0) this.put(this.held, this.held.min() + (this.held.max() - this.held.min()) * Mth.clamp((x / this.k - this.barX - 2) / (this.barW - 4), 0, 1)); }
	@Override public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
		if (e.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT) { if (this.over != null) { this.put(this.over, good(this.over)); this.flush(); } return true; }
		if (this.over != null && this.over.kind() != 'b' && this.may(this.over) && e.x() / this.k >= this.barX - 5 && e.x() / this.k <= this.barX + this.barW + 5) { this.held = this.over; this.drag(e.x()); return true; }
		if (this.hit != null) this.sound(SoundEvents.UI_BUTTON_CLICK.value(), .3f, 1.3f); return super.mouseClicked(e, twice);
	}
	@Override public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) { this.drag(e.x()); return true; }
	@Override public boolean mouseReleased(MouseButtonEvent e) { if (this.held != null) { this.held = null; this.flush(); } return true; }
	@Override public boolean mouseScrolled(double x, double y, double dx, double dy) { if (this.over != null && this.held == null) this.put(this.over, this.value(this.over) + Math.signum(dy) * this.over.step()); return true; }
	@Override public boolean keyPressed(KeyEvent e) {
		var o = this.minecraft_().options; if (e.isEscape()) { this.onClose(); return true; } if (PotzClient.hub.matches(e) || o.keyInventory.matches(e)) { this.flush(); this.minecraft_().gui.setScreen(null); return true; }
		List<Knob> l = knobs(); int d = e.isDown() ? 1 : e.isUp() ? -1 : 0, s = e.isRight() ? 1 : e.isLeft() ? -1 : 0; if (d != 0) this.pick = Mth.clamp(this.pick + d, 0, l.size() - 1); if (s != 0 && this.pick >= 0 && this.pick < l.size()) { Knob k = l.get(this.pick); this.put(k, this.value(k) + s * k.step()); }
		if (e.key() == com.mojang.blaze3d.platform.InputConstants.KEY_TAB) this.turn(page + 1); return true;
	}
	@Override public void removed() { this.flush(); super.removed(); }
	/** Vuelve al Refugio. */
	@Override public void onClose() { this.minecraft_().gui.setScreen(null); if (this.minecraft_().player != null && ClientPlayNetworking.canSend(com.potz.Hub.Act.TYPE)) ClientPlayNetworking.send(new com.potz.Hub.Act(com.potz.Hub.OPEN, 0, 0)); }
	@Override public boolean isPauseScreen() { return false; }
}
