package com.potz.client;

import static com.potz.client.Rescue.a;
import static com.potz.client.Rescue.band;
import static com.potz.client.Rescue.bar;
import static com.potz.client.Rescue.mix;
import static com.potz.client.Rescue.text;

import com.potz.Content;
import com.potz.Hub;
import com.potz.Potz;
import com.potz.Ruins;
import com.potz.Systems;
import com.potz.Trinkets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Base de las pantallas del mod: un lienzo propio bajo un cielo que se mueve, con pinceles de luz, botones y chispas. */
abstract class Veil extends Screen {
	static final int PALE = 0xF4EAD2, DIM = 0xA79F90, GOLD = 0xFFD070, OK = 0x8CF0A0, BAD = 0xFF8878, NIGHT = 0x07060E;
	static final Identifier GLOW = tex("glow"), FLARE = tex("flare"), NEBULA = tex("nebula"), STARS = tex("stars"), SEAL = tex("seal"), MARK = tex("mark"), FAR = tex("far"), NEAR = tex("near");
	static final class Mote { float x, y, vx, vy, age, life, size; int rgb; }

	float open; float turn, k = 1, clock;
	/** Hacia dónde mira el cielo y de qué color es. */
	float lookX, lookY, pan; float skyX, skyY, cam; int tint = 0xB89CFF, tone = 0xB89CFF;
	private long last;
	int w, h, mx, my;
	/** Lo que hay bajo el ratón este fotograma: qué hacer al pulsar y con qué nombre suena al entrar. */
	Runnable hit; String over = "", was = "";
	final List<Mote> motes = new ArrayList<>();
	final Random rnd = new Random();

	Veil(Component title) { super(title); }
	/** El cielo empieza ya colocado, sin recorrido. */
	void settle() { this.skyX = this.lookX; this.skyY = this.lookY; this.cam = this.pan; this.tint = this.tone; }
	/** Contenido, en coordenadas del lienzo; {@code rx, ry} es el ratón sin escalar, para los textos de los objetos. */
	abstract void paint(GuiGraphicsExtractor g, float dt, int rx, int ry);
	/** Lo que va encima de las chispas y no se mueve al cambiar de página. */
	void rim(GuiGraphicsExtractor g) { }

	static Identifier tex(String n) { return Potz.id("textures/lodge/" + n + ".png"); }
	/** Sin huecos que rellenar, el texto va tal cual: un «15 %» suelto hacía decir «Format error» al juego. */
	static String tr(String key, Object... a) { return a.length == 0 ? net.minecraft.locale.Language.getInstance().getOrDefault(key).replace("%%", "%") : I18n.get(key, a); }
	void sound(SoundEvent s, float vol, float pitch) { this.minecraft_().getSoundManager().play(SimpleSoundInstance.forUI(s, pitch, vol)); }
	net.minecraft.client.Minecraft minecraft_() { return net.minecraft.client.Minecraft.getInstance(); }

	void burst(float x, float y, int rgb, int n) { for (int i = 0; i < n; i++) { double a = this.rnd.nextDouble() * Math.PI * 2, s = 15 + 95 * Math.pow(this.rnd.nextDouble(), 1.5); this.mote(x, y, (float) (Math.cos(a) * s), (float) (Math.sin(a) * s), .5f + this.rnd.nextFloat() * .9f, 4 + this.rnd.nextFloat() * 7, this.rnd.nextInt(3) == 0 ? 0xFFFFFF : rgb); } this.mote(x, y, 0, 0, .55f, 150, rgb); }
	void mote(float x, float y, float vx, float vy, float life, float size, int rgb) { Mote m = new Mote(); m.x = x; m.y = y; m.vx = vx; m.vy = vy; m.life = life; m.size = size; m.rgb = rgb; this.motes.add(m); }


	// ---------------------------------------------------------------- pinceles
	/** Brillo aditivo centrado, con giro y tamaño libres. */
	static void shine(GuiGraphicsExtractor g, Identifier t, float x, float y, float size, float rot, int rgb, double power) {
		float p = (float) Mth.clamp(power, 0, 1); if (p < .01f) return; if (t == SEAL && size < 56) t = MARK; g.pose().pushMatrix(); g.pose().translate(x, y); if (rot != 0) g.pose().rotate(rot); g.pose().scale(size / 64, size / 64); g.blit(RenderPipelines.GUI_NAUSEA_OVERLAY, t, -32, -32, 0, 0, 64, 64, 64, 64, 0xFF000000 | mix(0, rgb, p)); g.pose().popMatrix();
	}
	/** Textura que se repite por toda la pantalla y se desplaza. */
	void tile(GuiGraphicsExtractor g, Identifier t, float u, float v, int size, int rgb, double power) { g.blit(RenderPipelines.GUI_NAUSEA_OVERLAY, t, 0, 0, u, v, this.w + 1, this.h + 1, size, size, 0xFF000000 | mix(0, rgb, (float) Mth.clamp(power, 0, 1))); }
	static void ray(GuiGraphicsExtractor g, float x0, float y0, float x1, float y1, float wide, int argb) { float d = (float) Math.hypot(x1 - x0, y1 - y0); if (d < .5f) return; g.pose().pushMatrix(); g.pose().translate(x0, y0); g.pose().rotate((float) Math.atan2(y1 - y0, x1 - x0)); g.pose().scale(d / 100, wide / 4); g.fill(0, -2, 100, 2, argb); g.pose().popMatrix(); }
	/** Mayúsculas espaciadas, como talladas en piedra. */
	void caps(GuiGraphicsExtractor g, String s, float x, float y, float size, int argb, int max) {
		if ((argb >>> 24) < 8) return; s = s.toUpperCase(Locale.ROOT); int n = s.codePointCount(0, s.length()), full = this.font.width(s) + n - 1; size = Math.min(size, max / (float) Math.max(1, full)); g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().scale(size, size); int at = -full / 2;
		for (int i = 0; i < s.length(); ) { int c = s.codePointAt(i); String q = Character.toString(c); g.text(this.font, q, at, -4, argb); at += this.font.width(q) + 1; i += Character.charCount(c); } g.pose().popMatrix();
	}
	int wrap(GuiGraphicsExtractor g, String s, int x, int y, int wide, int argb, int most) { int i = 0; for (var l : this.font.split(Component.literal(s), wide)) { if (i++ >= most) break; g.text(this.font, l, x - this.font.width(l) / 2, y, argb); y += 10; } return y; }
	/** Filete con rombos en el centro y las puntas. */
	static void rule(GuiGraphicsExtractor g, int x, int y, int half, int rgb, double alpha) { band(g, x, y, half, 1, alpha, rgb); gem(g, x, y + .5f, 3, a(alpha, rgb)); gem(g, x - half * .55f, y + .5f, 1.6f, a(alpha * .8, rgb)); gem(g, x + half * .55f, y + .5f, 1.6f, a(alpha * .8, rgb)); }
	static void gem(GuiGraphicsExtractor g, float x, float y, float r, int argb) { g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().rotate((float) Math.PI / 4); g.pose().scale(r / 4, r / 4); g.fill(-4, -4, 4, 4, argb); g.pose().popMatrix(); }
	static void item(GuiGraphicsExtractor g, ItemStack s, float x, float y, float size) { g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().scale(size / 16, size / 16); g.item(s, -8, -8); g.pose().popMatrix(); }
	static void frame(GuiGraphicsExtractor g, int x, int y, int wide, int high, int rgb, double alpha) { g.outline(x, y, wide, high, a(alpha * .55, rgb)); g.outline(x + 2, y + 2, wide - 4, high - 4, a(alpha * .18, rgb)); for (int i = 0; i < 4; i++) gem(g, x + (i % 2) * wide + (i % 2 == 0 ? .5f : -.5f), y + i / 2 * high + (i < 2 ? .5f : -.5f), 2.6f, a(alpha, rgb)); }
	boolean in(int x, int y, int wide, int high) { return this.mx >= x && this.my >= y && this.mx < x + wide && this.my < y + high; }
	void spot(String id, Runnable r) { this.over = id; this.hit = r; }
	float pulse(double speed) { return .5f + .5f * (float) Math.sin(this.clock * speed); }
	boolean button(GuiGraphicsExtractor g, String id, String s, int x, int y, int wide, int rgb, boolean hot, Runnable r) {
		boolean on = this.in(x, y, wide, 15); if (on) this.spot(id, r); if (hot) shine(g, GLOW, x + wide / 2f, y + 7, wide * 1.3f, 0, rgb, .25 + .25 * this.pulse(4)); g.fill(x, y, x + wide, y + 15, hot ? a(on ? 1 : .88, rgb) : a(on ? .5 : .22, rgb)); g.outline(x, y, wide, 15, a(on ? 1 : .6, hot ? 0xFFFFFF : rgb));
		float q = Math.min(1, (wide - 6) / (float) this.font.width(s)); g.pose().pushMatrix(); g.pose().translate(x + wide / 2f, y + 7.5f); g.pose().scale(q, q); g.text(this.font, s, -this.font.width(s) / 2, -4, hot ? 0xFF1A1208 : a(1, on ? 0xFFFFFF : PALE), !hot); g.pose().popMatrix(); return on;
	}

	/** Figura de cualquier criatura, mascota o vecino del campamento. */
	private net.minecraft.world.entity.LivingEntity figure; private String figureId = "";
	net.minecraft.world.entity.LivingEntity figure(String id) {
		if (!id.equals(this.figureId)) { this.figureId = id; this.figure = null; var t = id.startsWith("town_") ? com.potz.Townsfolk.TYPES.get(id.substring(5)) : id.startsWith("pet_") ? com.potz.Pets.TYPES.get(id.substring(4)) : Content.MOBS.get(id); if (t != null && t.create(this.minecraft_().level, net.minecraft.world.entity.EntitySpawnReason.LOAD) instanceof com.potz.PotzMob m) { m.setId(-7700000); m.setNoAi(true); m.setSilent(true); this.figure = m; } }
		if (this.figure != null) this.figure.tickCount = 100 + (int) (this.clock * 20); return this.figure;
	}
	/** La dibuja centrada y de modo que quepa en esa caja; gira despacio. */
	void pose(GuiGraphicsExtractor g, String id, float x, float y, float halfW, float halfH) {
		var m = this.figure(id); if (m == null || this.turn < .6f) return; float f = this.k, size = Math.min(halfH * 1.1f / m.getType().getHeight(), halfW * 1.15f / m.getType().getWidth());
		InventoryScreen.extractEntityInInventoryFollowsMouse(g, (int) ((x - halfW) * f), (int) ((y - halfH) * f), (int) ((x + halfW) * f), (int) ((y + halfH * 1.24f) * f), Math.max(4, (int) (size * f)), .03f, (x - 26 + 52 * (float) Math.sin(this.clock * .5f)) * f, (y - 4) * f, m);
	}
	/** Cinco estrellas; {@code n} va en medias. Las encendidas laten apenas. */
	void stars(GuiGraphicsExtractor g, float x, float y, int n, float size, int rgb) { Signs.stars(g, x, y, n, size, rgb, 99, this.clock); }

	// ---------------------------------------------------------------- pantalla
	@Override protected void extractMenuBackground(GuiGraphicsExtractor g) { }
	@Override public void extractRenderState(GuiGraphicsExtractor g, int rx, int ry, float part) {
		// lienzo propio de al menos 427x240, siempre a escala entera: se ve igual con cualquier tamaño de interfaz
		var win = this.minecraft_().getWindow(); int gs = Math.max(1, (int) win.getGuiScale()), all = Math.max(1, Math.min(this.width * gs / 424, this.height * gs / 238)); this.k = all / (float) gs; this.w = Math.round(this.width / this.k); this.h = Math.round(this.height / this.k); this.mx = (int) (rx / this.k); this.my = (int) (ry / this.k);
		long ms = Util.getMillis(); float dt = this.last == 0 ? 0 : Math.min(.1f, (ms - this.last) / 1000f); this.last = ms; this.clock += dt; this.open = Math.min(1, this.open + dt * 2.2f); this.turn = Math.min(1, this.turn + dt * 2.6f); float ease = 1 - (float) Math.pow(1 - this.turn, 3);
		this.skyX = Mth.lerp(1 - (float) Math.exp(-dt * 4), this.skyX, this.lookX); this.skyY = Mth.lerp(1 - (float) Math.exp(-dt * 4), this.skyY, this.lookY); this.cam = Mth.lerp(1 - (float) Math.exp(-dt * 6), this.cam, this.pan); this.tint = mix(this.tint, this.tone, 1 - (float) Math.exp(-dt * 5));
		this.hit = null; this.over = ""; g.pose().pushMatrix(); g.pose().scale(this.k, this.k); this.sky(g, dt);
		g.pose().pushMatrix(); g.pose().translate(this.lookX * (1 - ease) * 60, this.lookY * (1 - ease) * 40); this.paint(g, dt, rx, ry); g.pose().popMatrix(); this.sparks(g, dt); this.rim(g); if (this.turn < 1) g.fill(0, 0, this.w + 1, this.h + 1, a(.75 * (1 - ease), NIGHT)); if (this.open < 1) g.fill(0, 0, this.w + 1, this.h + 1, a(Math.pow(1 - this.open, 2), 0)); g.pose().popMatrix();
		if (!this.over.equals(this.was)) { if (!this.over.isEmpty()) this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, .35f, 1.2f + (this.over.hashCode() & 7) * .05f); this.was = this.over; }
	}

	/** Noche, nebulosa teñida por la página, estrellas a dos profundidades y ruinas en el horizonte. Mirar hacia una página mueve el cielo entero. */
	void sky(GuiGraphicsExtractor g, float dt) {
		float t = this.clock, sx = this.skyX * 70 + this.cam * 46 * Math.max(0, -this.skyY), sy = this.skyY * 60; int w = this.w + 1, h = this.h + 1; g.fillGradient(0, 0, w, h, a(.95, 0x05050D), a(.86, mix(0x0C0A18, this.tint, .12f)));
		this.tile(g, NEBULA, sx * .5f + t * 1.6f, sy * .5f + t * .5f, 256, this.tint, .34); this.tile(g, NEBULA, 90 + sx * .8f - t * 2.3f, 40 + sy * .8f, 256, mix(this.tint, 0x4060FF, .6f), .2); this.tile(g, STARS, sx * .6f + t * .5f, sy * .6f, 256, 0xC8D0FF, .45 + .1 * this.pulse(.9)); this.tile(g, STARS, 120 + sx * 1.3f + t, 77 + sy * 1.3f, 256, 0xFFF0D8, .75);
		Random r = new Random(11); for (int i = 0; i < 16; i++) { float x = Mth.positiveModulo(r.nextFloat() * 700 - sx * 1.6f, w + 40) - 20, y = Mth.positiveModulo(r.nextFloat() * 400 - sy * 1.6f, h + 40) - 20; shine(g, FLARE, x, y, 12 + r.nextInt(16), 0, mix(0xFFFFFF, this.tint, .4f), Math.pow(.5 + .5 * Math.sin(t * (.6 + r.nextDouble()) + i * 2), 3) * .8); }
		// una fugaz cada pocos segundos
		float s = t % 7 / .9f; if (s < 1) { Random q = new Random((long) (t / 7)); float x = q.nextFloat() * w * .7f + s * 130, y = q.nextFloat() * h * .4f + s * 46, p = (float) Math.sin(s * Math.PI); for (int i = 0; i < 9; i++) shine(g, GLOW, x - i * 7, y - i * 2.5f, 9 - i * .8f, 0, 0xFFFFFF, p * (1 - i / 9.0)); }
		float down = Math.max(0, 1 - Math.abs(Math.min(0, this.skyY)) * 1.4f); this.ridge(g, FAR, h - 110 - sy * .7f + (1 - down) * 110, sx * .5f, mix(0x14121F, this.tint, .22f), 1); shine(g, GLOW, w / 2f - sx, h - 6 - sy + (1 - down) * 110, w * 1.1f, 0, this.tint, .2 * down); this.ridge(g, NEAR, h - 84 - sy + (1 - down) * 130, sx + 130, mix(0x08070D, this.tint, .07f), 1);
		g.fillGradient(0, 0, w, 40, a(.55, 0), 0); g.fillGradient(0, h - 46, w, h, 0, a(.75, 0));
		if (this.motes.size() < 46 && this.rnd.nextFloat() < dt * 9) this.mote(this.rnd.nextFloat() * w, h + 4, this.rnd.nextFloat() * 8 - 4, -8 - this.rnd.nextFloat() * 16, 6 + this.rnd.nextFloat() * 6, 2.5f + this.rnd.nextFloat() * 3.5f, mix(GOLD, this.tint, this.rnd.nextFloat()));
	}
	void ridge(GuiGraphicsExtractor g, Identifier t, float y, float u, int rgb, double alpha) { if (y > this.h) return; g.pose().pushMatrix(); g.pose().translate(0, y); g.blit(RenderPipelines.GUI_TEXTURED, t, 0, 0, u, 0, this.w + 1, 128, 512, 128, a(alpha, rgb)); g.pose().popMatrix(); }
	void sparks(GuiGraphicsExtractor g, float dt) { this.motes.removeIf(m -> (m.age += dt) >= m.life); float drag = (float) Math.exp(-dt * (1.6f)); for (Mote m : this.motes) { m.x += m.vx * dt; m.y += m.vy * dt; if (m.life < 2) { m.vx *= drag; m.vy *= drag; } float q = m.age / m.life; shine(g, GLOW, m.x + (m.life > 2 ? (float) Math.sin(m.age * 1.3f + m.size * 9) * 5 : 0), m.y, m.size * (m.life < 2 ? 1.3f - q * .6f : 1), 0, m.rgb, Math.min(1, Math.min(q * 12, (1 - q) * 2.2))); } }
	void title(GuiGraphicsExtractor g, String s, String under) { shine(g, GLOW, this.w / 2f, 14, 190, 0, this.tint, .22); this.caps(g, s, this.w / 2f, 13, 2, a(1, PALE), this.w - 160); rule(g, this.w / 2, 25, 110, this.tint, .9); if (under != null) text(g, this.font, under, this.w / 2f, 34, 1, a(1, DIM), this.w - 40); }
	/** Párrafos en una caja: si no caben enteros, encogen todos por igual. Devuelve cuánto ocupan. */
	int say(GuiGraphicsExtractor g, List<Component> list, int x, int y, int wide, int room, int rgb) {
		float fit = 1; int need = 0; for (int pass = 0; pass < 4; pass++) { need = -4; for (Component c : list) need += this.font.split(c, (int) (wide / fit)).size() * 10 + 4; if (need * fit <= room) break; fit *= Math.max(.8f, Math.min(.97f, (float) Math.sqrt(room / (need * fit)))); }
		g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().scale(fit, fit); int ly = 0; for (Component c : list) { for (var l : this.font.split(c, (int) (wide / fit))) { g.text(this.font, l, 0, ly, a(1, rgb)); ly += 10; } ly += 4; } g.pose().popMatrix(); return Math.round(need * fit);
	}
	/** "Dónde: …", con la etiqueta en dorado. */
	static Component point(String label, Component body) { return Component.empty().append(Component.translatable(label).withStyle(z -> z.withColor(GOLD))).append(" ").append(body); }
	void box(GuiGraphicsExtractor g, int x, int y, int wide, int high, int rgb, double power) { g.fillGradient(x, y, x + wide, y + high, a(.86, mix(NIGHT, rgb, (float) power)), a(.9, NIGHT)); frame(g, x, y, wide, high, rgb, .9); }
	/** Casilla con un objeto; devuelve si el ratón está encima. */
	boolean cell(GuiGraphicsExtractor g, String id, ItemStack s, int x, int y, int size, int rgb, boolean lit, Runnable r) { boolean on = this.in(x, y, size, size); if (on && r != null) this.spot(id, r); if (lit) shine(g, GLOW, x + size / 2f, y + size / 2f, size * 2.2f, 0, rgb, .6); g.fill(x, y, x + size, y + size, a(on ? .55 : .6, on ? rgb : NIGHT)); g.outline(x, y, size, size, a(lit || on ? 1 : .35, lit ? GOLD : rgb)); int p = (size - 16) / 2; g.item(s, x + p, y + p); g.itemDecorations(this.font, s, x + p, y + p); return on; }

	void press(SoundEvent s) { this.sound(s, .5f, 1); }
	@Override public boolean mouseClicked(MouseButtonEvent e, boolean twice) { if (this.hit != null && e.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) { this.hit.run(); return true; } return super.mouseClicked(e, twice); }
	@Override public boolean isPauseScreen() { return false; }
}
