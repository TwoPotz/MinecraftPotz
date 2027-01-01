package com.potz.client;

import static com.potz.client.Rescue.a;
import static com.potz.client.Rescue.text;

import com.potz.client.Hud.Piece;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/** Colocar la interfaz: la pieza elegida se ve con una muestra y se arrastra a su sitio; de las demás se ve el hueco que ocupan. */
public final class HudScreen extends Screen {
	private static final int GOLD = 0xFFD070, PALE = 0xF4EAD2, BLUE = 0x70D0FF, GREY = 0x8A8496;
	private Piece sel = Piece.BOSS, over; private boolean held; private float grabX, grabY; private Runnable hit;
	public HudScreen() { super(Component.translatable("potz.hud.title")); }
	@Override protected void extractMenuBackground(GuiGraphicsExtractor g) { }

	@Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float part) {
		int w = this.width, h = this.height, cols = Math.max(4, w / 20), top = Math.min(h - 76, h * 2 / 3); g.fill(0, 0, w, h, 0x90060510); this.hit = null; for (int i = 1; i < cols; i++) g.fill(w * i / cols, 0, w * i / cols + 1, h, i * 2 == cols ? 0x40FFFFFF : 0x0CFFFFFF); for (int y = 20; y < h; y += 20) g.fill(0, y, w, y + 1, 0x0CFFFFFF);
		if (this.held) this.sel.move(g, mx - this.grabX, my - this.grabY);
		// en los huecos que se pisan manda la elegida y, si no, la más pequeña
		this.over = null; if (this.inside(g, this.sel, mx, my)) this.over = this.sel; else for (Piece p : Piece.values()) if (this.inside(g, p, mx, my) && (this.over == null || p.w * p.h * p.size < this.over.w * this.over.h * this.over.size)) this.over = p; if (my >= top && my < top + 48 && Math.abs(mx - w / 2) < 140) this.over = null;
		for (Piece p : Piece.values()) if (p != this.sel) this.frame(g, p); this.frame(g, this.sel);
		int cx = w / 2; g.fill(cx - 140, top, cx + 140, top + 48, 0xE8120C18); g.outline(cx - 140, top, 280, 48, a(.6, GOLD)); text(g, this.font, this.sel.label() + " · " + Math.round(this.sel.size * 100) + "%", cx, top + 10, 1, a(1, GOLD), 220); text(g, this.font, I18n.get("potz.hud.how"), cx, top + 21, .8f, a(1, PALE), 220);
		this.button(g, "<", cx - 136, top + 4, 18, mx, my, () -> this.turn(-1)); this.button(g, ">", cx + 118, top + 4, 18, mx, my, () -> this.turn(1)); int y = top + 29;
		this.button(g, I18n.get(this.sel.on ? "potz.hud.hide" : "potz.hud.show"), cx - 136, y, 62, mx, my, () -> this.sel.on = !this.sel.on); this.button(g, "-", cx - 70, y, 20, mx, my, () -> this.size(-1)); this.button(g, "+", cx - 46, y, 20, mx, my, () -> this.size(1)); this.button(g, I18n.get("potz.hud.reset"), cx - 22, y, 86, mx, my, () -> { for (Piece p : Piece.values()) p.reset(); }); this.button(g, I18n.get("potz.hud.done"), cx + 68, y, 68, mx, my, this::onClose);
	}
	private void frame(GuiGraphicsExtractor g, Piece p) {
		float[] q = p.spot(g); int x = Math.round(q[0] - p.w * p.size / 2) - 2, y = Math.round(q[1]) - 2, w = Math.round(p.w * p.size) + 4, h = Math.round(p.h * p.size) + 4; boolean lit = p == this.sel; int rgb = !p.on ? GREY : lit ? GOLD : BLUE;
		g.fill(x, y, x + w, y + h, lit ? 0xD0140E1C : a(p == this.over ? .3 : .12, rgb)); if (lit && p.on) p.at(g, () -> Hud.sample(g, p)); else text(g, this.font, p.on ? p.label() : p.label() + " (" + I18n.get("potz.hud.off") + ")", x + w / 2f, y + h / 2f, 1, a(lit || p == this.over ? 1 : .7, rgb), w - 6); g.outline(x, y, w, h, a(lit || p == this.over ? 1 : .5, rgb));
	}
	private boolean inside(GuiGraphicsExtractor g, Piece p, int mx, int my) { float[] q = p.spot(g); return Math.abs(mx - q[0]) <= p.w * p.size / 2 + 2 && my >= q[1] - 2 && my <= q[1] + p.h * p.size + 2; }
	private void button(GuiGraphicsExtractor g, String s, int x, int y, int w, int mx, int my, Runnable r) { boolean on = mx >= x && mx < x + w && my >= y && my < y + 15; if (on) this.hit = r; g.fill(x, y, x + w, y + 15, a(on ? .6 : .25, GOLD)); g.outline(x, y, w, 15, a(on ? 1 : .6, GOLD)); text(g, this.font, s, x + w / 2f, y + 7.5f, 1, a(1, on ? 0xFFFFFF : PALE), w - 4); }
	private void click() { this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1)); }
	private void turn(int d) { this.sel = Piece.values()[Math.floorMod(this.sel.ordinal() + d, Piece.values().length)]; }
	private void size(int d) { this.sel.size = Mth.clamp(Math.round(this.sel.size * 10 + d) / 10f, .5f, 2); }

	@Override public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
		if (this.hit != null) { this.click(); this.hit.run(); return true; } if (this.over == null) return true; if (this.over != this.sel) this.click(); this.sel = this.over; this.held = true; this.grabX = (float) e.x() - this.sel.lastX; this.grabY = (float) e.y() - this.sel.lastY; return true;
	}
	@Override public boolean mouseReleased(MouseButtonEvent e) { this.held = false; return true; }
	@Override public boolean mouseScrolled(double x, double y, double dx, double dy) { this.size((int) Math.signum(dy)); return true; }
	@Override public boolean keyPressed(KeyEvent e) { if (e.isEscape() || PotzClient.hub.matches(e)) { this.onClose(); return true; } this.sel.dx += e.isRight() ? 1 : e.isLeft() ? -1 : 0; this.sel.dy += e.isDown() ? 1 : e.isUp() ? -1 : 0; return true; }
	@Override public void removed() { Hud.save(); super.removed(); }
	@Override public boolean isPauseScreen() { return false; }
}
