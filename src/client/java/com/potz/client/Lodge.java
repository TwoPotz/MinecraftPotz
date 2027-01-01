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

/** El Refugio (tecla K): una cruz de caminos bajo el cielo. Arriba los talentos en constelaciones, a la derecha el equipo, abajo el camino y a la izquierda los encargos. */
public final class Lodge extends Screen {
	private static final int PALE = 0xF4EAD2, DIM = 0xA79F90, GOLD = 0xFFD070, OK = 0x8CF0A0, BAD = 0xFF8878, NIGHT = 0x07060E;
	private static final int[] TINT = {0xB89CFF, 0x9C8CFF, 0x58D8E8, 0xA070F0, 0xFFB050}, BRANCH = {0xFF6A48, 0x6AA8FF, 0x6CF0A0};
	/** Hacia dónde queda cada página. */
	private static final int[][] WAY = {{0, 0}, {0, -1}, {1, 0}, {0, 1}, {-1, 0}};
	private static final String[] KEY = {"", "talents", "gear", "path", "jobs"};
	private static final Identifier GLOW = tex("glow"), FLARE = tex("flare"), NEBULA = tex("nebula"), STARS = tex("stars"), SEAL = tex("seal"), MARK = tex("mark"), FAR = tex("far"), NEAR = tex("near");
	/** Seis estrellas por constelación y los trazos que completan su figura: espada, espiral y escudo. */
	private static final float[][][] STAR = {{{-1, .8f}, {-.62f, .48f}, {-.2f, .16f}, {.2f, -.16f}, {.6f, -.48f}, {1, -.8f}}, {{-.95f, .1f}, {-.55f, -.75f}, {.15f, -.95f}, {.78f, -.3f}, {.4f, .6f}, {-.12f, 0}}, {{0, 1}, {-.72f, .35f}, {-.8f, -.6f}, {0, -.95f}, {.8f, -.6f}, {.72f, .35f}}};
	private static final float[][][] LINE = {{{-.66f, -.12f, -.58f, 1.08f}, {-.6f, .24f, .84f, -.91f}, {-.56f, .69f, .88f, -.46f}, {.84f, -.91f, 1, -.8f}, {.88f, -.46f, 1, -.8f}}, {{-.95f, .1f, -.62f, .62f}, {-.62f, .62f, -.1f, .85f}, {-.1f, .85f, .4f, .6f}, {-.12f, 0, -.3f, -.28f}, {-.12f, 0, .14f, -.2f}}, {{.72f, .35f, 0, 1}, {0, -.95f, 0, 1}, {-.8f, -.6f, 0, -.3f}, {.8f, -.6f, 0, -.3f}}};
	private static final class Mote { float x, y, vx, vy, age, life, size; int rgb; }

	private Hub.View v;
	private int page, branch, tick, sure;
	private float cam, skyX, skyY, open, turn, k = 1, clock;
	private float[] heat = new float[5];
	private long last;
	private int w, h, tint = TINT[0], mx, my;
	/** Lo que hay bajo el ratón este fotograma: qué hacer al pulsar y con qué nombre suena al entrar. */
	private Runnable hit; private String over = "", was = "";
	private final List<Mote> motes = new ArrayList<>();
	private final Random rnd = new Random();

	Lodge(Hub.View v) { super(Component.translatable("potz.ui.hub")); this.v = v; this.page = v.page(); this.skyX = WAY[this.page][0]; this.skyY = WAY[this.page][1]; for (int b = 1; b < BRANCH.length; b++) if (v.spent(b) > v.spent(this.branch)) this.branch = b; this.cam = this.branch; this.pickJob(); }

	static void register() {
		ClientPlayNetworking.registerGlobalReceiver(Hub.View.TYPE, (o, c) -> {
			var mc = c.client(); if (mc.gui.screen() instanceof Lodge l) { l.update(o); return; } if (o.page() < 0) return;
			Lodge l = new Lodge(o); mc.gui.setScreen(l); l.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, .6f, .9f); l.sound(SoundEvents.BOOK_PAGE_TURN, .8f, .8f);
		});
	}
	private static Identifier tex(String n) { return Potz.id("textures/lodge/" + n + ".png"); }
	private static String tr(String key, Object... a) { return I18n.get(key, a); }
	private void send(int what, int a, int b) { ClientPlayNetworking.send(new Hub.Act(what, a, b)); }
	private void sound(SoundEvent s, float vol, float pitch) { this.minecraft_().getSoundManager().play(SimpleSoundInstance.forUI(s, pitch, vol)); }
	private net.minecraft.client.Minecraft minecraft_() { return net.minecraft.client.Minecraft.getInstance(); }

	/** Llega el estado nuevo: lo que haya cambiado se celebra. */
	private void update(Hub.View n) {
		Hub.View o = this.v; this.v = n; if (n.page() > 0) this.go(n.page());
		for (int b = 0; b < STAR.length; b++) for (int i = 0; i < 6; i++) if (n.level(b, i) > o.level(b, i)) { float[] p = this.star(b, i); this.burst(p[0], p[1], BRANCH[b], n.level(b, i) == 5 ? 70 : 38); this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, .9f, .8f + n.level(b, i) * .12f); this.sound(SoundEvents.BEACON_POWER_SELECT, .5f, 1.5f); }
		for (int i = 0; i < 3; i++) if (n.jobs().get(i).paid() && !o.jobs().get(i).paid()) this.burst(this.jobsLeft() + 220, this.h - 48, GOLD, 60);
		for (int i = 0; i < 6; i++) if (!n.worn().get(i).isEmpty() && !ItemStack.matches(n.worn().get(i), o.worn().get(i))) { int[] p = this.slot(i); this.burst(p[0] + 12, p[1] + 12, TINT[Hub.GEAR], 26); }
	}
	private void go(int p) { if (p == this.page) return; this.page = p; this.turn = 0; this.pickJob(); this.sure = 0; this.was = this.over = ""; this.sound(p == 0 ? SoundEvents.BOOK_PAGE_TURN : SoundEvents.AMETHYST_BLOCK_RESONATE, .6f, p == 0 ? .9f : 1.1f); }
	private void burst(float x, float y, int rgb, int n) { for (int i = 0; i < n; i++) { double a = this.rnd.nextDouble() * Math.PI * 2, s = 15 + 95 * Math.pow(this.rnd.nextDouble(), 1.5); this.mote(x, y, (float) (Math.cos(a) * s), (float) (Math.sin(a) * s), .5f + this.rnd.nextFloat() * .9f, 4 + this.rnd.nextFloat() * 7, this.rnd.nextInt(3) == 0 ? 0xFFFFFF : rgb); } this.mote(x, y, 0, 0, .55f, 150, rgb); }
	private void mote(float x, float y, float vx, float vy, float life, float size, int rgb) { Mote m = new Mote(); m.x = x; m.y = y; m.vx = vx; m.vy = vy; m.life = life; m.size = size; m.rgb = rgb; this.motes.add(m); }

	@Override public void tick() {
		if (this.minecraft_().player == null || !this.minecraft_().player.isAlive() || com.potz.Revive.down(this.minecraft_().player)) { this.onClose(); return; }
		if (++this.tick % 40 == 0) this.send(Hub.REFRESH, 0, 0); if (this.sure > 0) this.sure--;
	}

	// ---------------------------------------------------------------- pinceles
	/** Brillo aditivo centrado, con giro y tamaño libres. */
	private static void shine(GuiGraphicsExtractor g, Identifier t, float x, float y, float size, float rot, int rgb, double power) {
		float p = (float) Mth.clamp(power, 0, 1); if (p < .01f) return; if (t == SEAL && size < 56) t = MARK; g.pose().pushMatrix(); g.pose().translate(x, y); if (rot != 0) g.pose().rotate(rot); g.pose().scale(size / 64, size / 64); g.blit(RenderPipelines.GUI_NAUSEA_OVERLAY, t, -32, -32, 0, 0, 64, 64, 64, 64, 0xFF000000 | mix(0, rgb, p)); g.pose().popMatrix();
	}
	/** Textura que se repite por toda la pantalla y se desplaza. */
	private void tile(GuiGraphicsExtractor g, Identifier t, float u, float v, int size, int rgb, double power) { g.blit(RenderPipelines.GUI_NAUSEA_OVERLAY, t, 0, 0, u, v, this.w + 1, this.h + 1, size, size, 0xFF000000 | mix(0, rgb, (float) Mth.clamp(power, 0, 1))); }
	private static void ray(GuiGraphicsExtractor g, float x0, float y0, float x1, float y1, float wide, int argb) { float d = (float) Math.hypot(x1 - x0, y1 - y0); if (d < .5f) return; g.pose().pushMatrix(); g.pose().translate(x0, y0); g.pose().rotate((float) Math.atan2(y1 - y0, x1 - x0)); g.pose().scale(d / 100, wide / 4); g.fill(0, -2, 100, 2, argb); g.pose().popMatrix(); }
	/** Mayúsculas espaciadas, como talladas en piedra. */
	private void caps(GuiGraphicsExtractor g, String s, float x, float y, float size, int argb, int max) {
		if ((argb >>> 24) < 8) return; s = s.toUpperCase(Locale.ROOT); int n = s.codePointCount(0, s.length()), full = this.font.width(s) + n - 1; size = Math.min(size, max / (float) Math.max(1, full)); g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().scale(size, size); int at = -full / 2;
		for (int i = 0; i < s.length(); ) { int c = s.codePointAt(i); String q = Character.toString(c); g.text(this.font, q, at, -4, argb); at += this.font.width(q) + 1; i += Character.charCount(c); } g.pose().popMatrix();
	}
	private int wrap(GuiGraphicsExtractor g, String s, int x, int y, int wide, int argb, int most) { int i = 0; for (var l : this.font.split(Component.literal(s), wide)) { if (i++ >= most) break; g.text(this.font, l, x - this.font.width(l) / 2, y, argb); y += 10; } return y; }
	/** Filete con rombos en el centro y las puntas. */
	private static void rule(GuiGraphicsExtractor g, int x, int y, int half, int rgb, double alpha) { band(g, x, y, half, 1, alpha, rgb); gem(g, x, y + .5f, 3, a(alpha, rgb)); gem(g, x - half * .55f, y + .5f, 1.6f, a(alpha * .8, rgb)); gem(g, x + half * .55f, y + .5f, 1.6f, a(alpha * .8, rgb)); }
	private static void gem(GuiGraphicsExtractor g, float x, float y, float r, int argb) { g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().rotate((float) Math.PI / 4); g.pose().scale(r / 4, r / 4); g.fill(-4, -4, 4, 4, argb); g.pose().popMatrix(); }
	private static void item(GuiGraphicsExtractor g, ItemStack s, float x, float y, float size) { g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().scale(size / 16, size / 16); g.item(s, -8, -8); g.pose().popMatrix(); }
	private static void frame(GuiGraphicsExtractor g, int x, int y, int wide, int high, int rgb, double alpha) { g.outline(x, y, wide, high, a(alpha * .55, rgb)); g.outline(x + 2, y + 2, wide - 4, high - 4, a(alpha * .18, rgb)); for (int i = 0; i < 4; i++) gem(g, x + (i % 2) * wide + (i % 2 == 0 ? .5f : -.5f), y + i / 2 * high + (i < 2 ? .5f : -.5f), 2.6f, a(alpha, rgb)); }
	private boolean in(int x, int y, int wide, int high) { return this.mx >= x && this.my >= y && this.mx < x + wide && this.my < y + high; }
	private void spot(String id, Runnable r) { this.over = id; this.hit = r; }
	private float pulse(double speed) { return .5f + .5f * (float) Math.sin(this.clock * speed); }
	private boolean button(GuiGraphicsExtractor g, String id, String s, int x, int y, int wide, int rgb, boolean hot, Runnable r) {
		boolean on = this.in(x, y, wide, 15); if (on) this.spot(id, r); if (hot) shine(g, GLOW, x + wide / 2f, y + 7, wide * 1.3f, 0, rgb, .25 + .25 * this.pulse(4)); g.fill(x, y, x + wide, y + 15, hot ? a(on ? 1 : .88, rgb) : a(on ? .5 : .22, rgb)); g.outline(x, y, wide, 15, a(on ? 1 : .6, hot ? 0xFFFFFF : rgb));
		float q = Math.min(1, (wide - 6) / (float) this.font.width(s)); g.pose().pushMatrix(); g.pose().translate(x + wide / 2f, y + 7.5f); g.pose().scale(q, q); g.text(this.font, s, -this.font.width(s) / 2, -4, hot ? 0xFF1A1208 : a(1, on ? 0xFFFFFF : PALE), !hot); g.pose().popMatrix(); return on;
	}

	// ---------------------------------------------------------------- pantalla
	@Override protected void extractMenuBackground(GuiGraphicsExtractor g) { }
	@Override public void extractRenderState(GuiGraphicsExtractor g, int rx, int ry, float part) {
		// lienzo propio de al menos 427x240, siempre a escala entera: se ve igual con cualquier tamaño de interfaz
		var win = this.minecraft_().getWindow(); int gs = Math.max(1, (int) win.getGuiScale()), all = Math.max(1, Math.min(this.width * gs / 424, this.height * gs / 238)); this.k = all / (float) gs; this.w = Math.round(this.width / this.k); this.h = Math.round(this.height / this.k); this.mx = (int) (rx / this.k); this.my = (int) (ry / this.k);
		long ms = Util.getMillis(); float dt = this.last == 0 ? 0 : Math.min(.1f, (ms - this.last) / 1000f); this.last = ms; this.clock += dt; this.open = Math.min(1, this.open + dt * 2.2f); this.turn = Math.min(1, this.turn + dt * 2.6f); float ease = 1 - (float) Math.pow(1 - this.turn, 3);
		this.skyX = Mth.lerp(1 - (float) Math.exp(-dt * 4), this.skyX, WAY[this.page][0]); this.skyY = Mth.lerp(1 - (float) Math.exp(-dt * 4), this.skyY, WAY[this.page][1]); this.cam = Mth.lerp(1 - (float) Math.exp(-dt * 6), this.cam, this.branch); this.tint = mix(this.tint, this.page == Hub.TALENTS ? BRANCH[this.branch] : TINT[this.page], 1 - (float) Math.exp(-dt * 5));
		this.hit = null; this.over = ""; g.pose().pushMatrix(); g.pose().scale(this.k, this.k); this.sky(g, dt);
		g.pose().pushMatrix(); g.pose().translate(WAY[this.page][0] * (1 - ease) * 60, WAY[this.page][1] * (1 - ease) * 40);
		switch (this.page) { case Hub.TALENTS -> this.talents(g); case Hub.GEAR -> this.gear(g, rx, ry); case Hub.PATH -> this.path(g); case Hub.CONTRACTS -> this.jobs(g); default -> this.home(g, dt); }
		g.pose().popMatrix(); this.sparks(g, dt); this.hints(g); if (this.turn < 1) g.fill(0, 0, this.w + 1, this.h + 1, a(.75 * (1 - ease), NIGHT)); if (this.open < 1) g.fill(0, 0, this.w + 1, this.h + 1, a(Math.pow(1 - this.open, 2), 0)); g.pose().popMatrix();
		if (!this.over.equals(this.was)) { if (!this.over.isEmpty()) this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, .35f, 1.2f + (this.over.hashCode() & 7) * .05f); this.was = this.over; }
	}

	/** Noche, nebulosa teñida por la página, estrellas a dos profundidades y ruinas en el horizonte. Mirar hacia una página mueve el cielo entero. */
	private void sky(GuiGraphicsExtractor g, float dt) {
		float t = this.clock, sx = this.skyX * 70 + this.cam * 46 * Math.max(0, -this.skyY), sy = this.skyY * 60; int w = this.w + 1, h = this.h + 1; g.fillGradient(0, 0, w, h, a(.95, 0x05050D), a(.86, mix(0x0C0A18, this.tint, .12f)));
		this.tile(g, NEBULA, sx * .5f + t * 1.6f, sy * .5f + t * .5f, 256, this.tint, .34); this.tile(g, NEBULA, 90 + sx * .8f - t * 2.3f, 40 + sy * .8f, 256, mix(this.tint, 0x4060FF, .6f), .2); this.tile(g, STARS, sx * .6f + t * .5f, sy * .6f, 256, 0xC8D0FF, .45 + .1 * this.pulse(.9)); this.tile(g, STARS, 120 + sx * 1.3f + t, 77 + sy * 1.3f, 256, 0xFFF0D8, .75);
		Random r = new Random(11); for (int i = 0; i < 16; i++) { float x = Mth.positiveModulo(r.nextFloat() * 700 - sx * 1.6f, w + 40) - 20, y = Mth.positiveModulo(r.nextFloat() * 400 - sy * 1.6f, h + 40) - 20; shine(g, FLARE, x, y, 12 + r.nextInt(16), 0, mix(0xFFFFFF, this.tint, .4f), Math.pow(.5 + .5 * Math.sin(t * (.6 + r.nextDouble()) + i * 2), 3) * .8); }
		// una fugaz cada pocos segundos
		float s = t % 7 / .9f; if (s < 1) { Random q = new Random((long) (t / 7)); float x = q.nextFloat() * w * .7f + s * 130, y = q.nextFloat() * h * .4f + s * 46, p = (float) Math.sin(s * Math.PI); for (int i = 0; i < 9; i++) shine(g, GLOW, x - i * 7, y - i * 2.5f, 9 - i * .8f, 0, 0xFFFFFF, p * (1 - i / 9.0)); }
		float down = Math.max(0, 1 - Math.abs(Math.min(0, this.skyY)) * 1.4f); this.ridge(g, FAR, h - 110 - sy * .7f + (1 - down) * 110, sx * .5f, mix(0x14121F, this.tint, .22f), 1); shine(g, GLOW, w / 2f - sx, h - 6 - sy + (1 - down) * 110, w * 1.1f, 0, this.tint, .2 * down); this.ridge(g, NEAR, h - 84 - sy + (1 - down) * 130, sx + 130, mix(0x08070D, this.tint, .07f), 1);
		g.fillGradient(0, 0, w, 40, a(.55, 0), 0); g.fillGradient(0, h - 46, w, h, 0, a(.75, 0));
		if (this.motes.size() < 46 && this.rnd.nextFloat() < dt * 9) this.mote(this.rnd.nextFloat() * w, h + 4, this.rnd.nextFloat() * 8 - 4, -8 - this.rnd.nextFloat() * 16, 6 + this.rnd.nextFloat() * 6, 2.5f + this.rnd.nextFloat() * 3.5f, mix(GOLD, this.tint, this.rnd.nextFloat()));
	}
	private void ridge(GuiGraphicsExtractor g, Identifier t, float y, float u, int rgb, double alpha) { if (y > this.h) return; g.pose().pushMatrix(); g.pose().translate(0, y); g.blit(RenderPipelines.GUI_TEXTURED, t, 0, 0, u, 0, this.w + 1, 128, 512, 128, a(alpha, rgb)); g.pose().popMatrix(); }
	private void sparks(GuiGraphicsExtractor g, float dt) { this.motes.removeIf(m -> (m.age += dt) >= m.life); float drag = (float) Math.exp(-dt * (1.6f)); for (Mote m : this.motes) { m.x += m.vx * dt; m.y += m.vy * dt; if (m.life < 2) { m.vx *= drag; m.vy *= drag; } float q = m.age / m.life; shine(g, GLOW, m.x + (m.life > 2 ? (float) Math.sin(m.age * 1.3f + m.size * 9) * 5 : 0), m.y, m.size * (m.life < 2 ? 1.3f - q * .6f : 1), 0, m.rgb, Math.min(1, Math.min(q * 12, (1 - q) * 2.2))); } }
	private void hints(GuiGraphicsExtractor g) {
		String s = this.tip != null ? this.tip : this.page == 0 ? tr("potz.lodge.keys.home") : this.page == Hub.TALENTS ? tr("potz.lodge.keys.talents") : this.page == Hub.CONTRACTS ? tr("potz.lodge.keys.jobs") : tr("potz.lodge.keys.back"); text(g, this.font, s, this.w / 2f, this.h - 8, 1, a(this.tip != null ? 1 : .75, this.tip != null ? GOLD : DIM), this.w - 130); this.tip = null; int half = 56;
		if (this.page == 0) { this.button(g, "quests", tr("potz.quest.tab"), 6, this.h - 19, half, 0xC8A0FF, false, () -> this.book(false, -1, null)); this.button(g, "guide", tr("potz.guide.tab"), this.w - 6 - half, this.h - 19, half, 0xC8A0FF, false, () -> this.book(true, -1, null)); }
		else this.button(g, "back", "< " + tr("potz.ui.back"), 6, 6, half, this.tint, false, () -> this.go(0));
	}
	private void book(boolean guide, int chapter, String page) { if (page != null) Guide.show(page); QuestScreen.guide = guide; this.minecraft_().gui.setScreen(chapter < 0 ? new QuestScreen() : QuestScreen.at(chapter)); }
	private void title(GuiGraphicsExtractor g, String s, String under) { shine(g, GLOW, this.w / 2f, 14, 190, 0, this.tint, .22); this.caps(g, s, this.w / 2f, 13, 2, a(1, PALE), this.w - 160); rule(g, this.w / 2, 25, 110, this.tint, .9); if (under != null) text(g, this.font, under, this.w / 2f, 34, 1, a(1, DIM), this.w - 40); }

	// ---------------------------------------------------------------- la cruz
	private void home(GuiGraphicsExtractor g, float dt) {
		int cx = this.w / 2, cy = this.h / 2 - 18, side = Math.min(160, this.w / 2 - 76), up = 74 + Math.min(20, (this.h - 238) / 4); var v = this.v; int ready = (int) v.jobs().stream().filter(Hub.Job::ready).count(), done = (int) v.jobs().stream().filter(Hub.Job::paid).count(), worn = (int) v.worn().stream().filter(s -> !s.isEmpty()).count();
		String[] sub = {"", v.free() > 0 ? tr("potz.lodge.free", v.free()) : tr("potz.lodge.nofree"), tr("potz.lodge.worn", worn), tr("potz.lodge.won", v.won(), 50), ready > 0 ? tr("potz.lodge.ready", ready) : done == 3 ? tr("potz.lodge.alldone") : tr("potz.lodge.left", 3 - done)}; boolean[] news = {false, v.free() > 0, false, false, ready > 0};
		ItemStack[] icon = {ItemStack.EMPTY, new ItemStack(Items.ENCHANTED_BOOK), v.worn().stream().filter(s -> !s.isEmpty()).findFirst().orElse(new ItemStack(Content.item("ring_slayer"))), new ItemStack(Content.item("dungeon_compass")), new ItemStack(Items.WRITABLE_BOOK)}; int on = 0;
		for (int i = 1; i < 5; i++) { int x = cx + WAY[i][0] * side, y = cy + WAY[i][1] * up; if (this.in(x - 66, y - 30, 132, 60)) { on = i; int q = i; this.spot("way" + i, () -> this.go(q)); } }
		for (int i = 1; i < 5; i++) this.heat[i] = Mth.lerp(1 - (float) Math.exp(-dt * 10), this.heat[i], on == i ? 1 : 0);
		shine(g, GLOW, cx, cy, 190, 0, this.tint, .28 + .08 * this.pulse(1.4)); shine(g, SEAL, cx, cy, 84, this.clock * .09f, mix(PALE, this.tint, .35f), .62); shine(g, SEAL, cx, cy, 56, -this.clock * .16f, GOLD, .5); shine(g, FLARE, cx, cy, 92 + 10 * this.pulse(1.4), 0, this.tint, .55); item(g, new ItemStack(Content.item("hunter_mark")), cx, cy, 24);
		for (int i = 1; i < 5; i++) {
			float q = this.heat[i], dx = WAY[i][0], dy = WAY[i][1], x = cx + dx * side, y = cy + dy * up; int rgb = TINT[i]; float s0 = 45, s1 = dx != 0 ? side - 64 : up - 30; if (s1 > s0) ray(g, cx + dx * s0, cy + dy * s0, cx + dx * s1, cy + dy * s1, 1, a(.35 + .65 * q, mix(PALE, rgb, .6f)));
			if (q > .02f) for (int j = 0; j < 5; j++) { float p = (j / 5f + this.clock * .7f) % 1; shine(g, GLOW, cx + dx * (40 + p * (Math.max(s1, s0) - 40)), cy + dy * (34 + p * (Math.max(s1, 46) - 34)), 9, 0, rgb, q * Math.sin(p * Math.PI)); }
			shine(g, GLOW, x, y - 9, 84 + 30 * q, 0, rgb, .25 + .4 * q + (news[i] ? .2 * this.pulse(4) : 0)); if (q > .02f || news[i]) shine(g, FLARE, x, y - 11, 60 + 26 * q, this.clock * .3f, rgb, Math.max(q * .8, news[i] ? .25 + .25 * this.pulse(4) : 0)); item(g, icon[i], x, y - 11, 24 + 6 * q);
			this.caps(g, tr("potz.lodge." + KEY[i]), x, y + 12, 1 + .12f * q, a(1, mix(PALE, 0xFFFFFF, q)), 130); text(g, this.font, sub[i], x, y + 24, 1, a(1, news[i] ? mix(GOLD, 0xFFFFFF, this.pulse(4) * .5f) : DIM), 134);
		}
		int y = this.h - 27; band(g, cx, y - 6, 190, 13, .55, NIGHT); text(g, this.font, on == 0 ? tr("potz.lodge.pick") : tr("potz.lodge." + KEY[on] + ".what"), cx, y, 1, a(1, on == 0 ? DIM : PALE), this.w - 20);
	}

	// ---------------------------------------------------------------- talentos
	private float sway() { return this.w * .86f; }
	private int mid() { return (36 + this.h - 72) / 2; }
	private float[] star(int b, int i) { return this.point(b, STAR[b][i][0], STAR[b][i][1]); }
	private float[] point(int b, float x, float y) { float q = Math.min(1.7f, this.h / 240f); return new float[] {this.w / 2f + (b - this.cam) * this.sway() + x * 150 * Math.min(q, this.w / 427f), this.mid() - 6 + y * 42 * q}; }
	private void talents(GuiGraphicsExtractor g) {
		var v = this.v; int pick = -1;
		for (int b = 0; b < STAR.length; b++) {
			if (Math.abs(b - this.cam) > 1.2f) continue; int rgb = BRANCH[b], used = v.spent(b); float near = Math.max(.18f, 1 - Math.abs(b - this.cam)); float[] c = this.point(b, 0, 0); shine(g, GLOW, c[0], c[1], 330, 0, rgb, .17 * near);
			for (float[] l : LINE[b]) { float[] p = this.point(b, l[0], l[1]), q = this.point(b, l[2], l[3]); ray(g, p[0], p[1], q[0], q[1], 1, a(.34 * near, rgb)); }
			for (int i = 0; i < 5; i++) { float[] p = this.star(b, i), q = this.star(b, i + 1); boolean lit = v.level(b, i + 1) > 0, way = used >= Hub.gate(i + 1); if (lit) ray(g, p[0], p[1], q[0], q[1], 4, a(.25 * near, rgb)); ray(g, p[0], p[1], q[0], q[1], lit ? 1.6f : 1, a((lit ? .95 : way ? .55 : .25) * near, lit ? mix(rgb, 0xFFFFFF, .4f) : rgb)); if (lit) { float t = (this.clock * .45f + i * .2f) % 1; shine(g, GLOW, Mth.lerp(t, p[0], q[0]), Mth.lerp(t, p[1], q[1]), 10, 0, 0xFFFFFF, near * Math.sin(t * Math.PI)); } }
			Systems.Branch br = Systems.TALENTS.get(b);
			for (int i = 0; i < 6; i++) {
				float[] p = this.star(b, i); int lv = v.level(b, i); boolean way = used >= Hub.gate(i), can = way && lv < 5 && v.free() > 0, on = b == this.branch && Math.abs(b - this.cam) < .2f && Math.hypot(this.mx - p[0], (this.my - p[1]) * .8) < 21; if (on) pick = i; float big = on ? 1.35f : 1;
				if (lv > 0) { shine(g, GLOW, p[0], p[1], (26 + lv * 5) * big, 0, rgb, .8 * near); shine(g, FLARE, p[0], p[1], (34 + lv * 9) * big, this.clock * .12f + i, mix(rgb, 0xFFFFFF, .35f), near * (.75 + .25 * Math.sin(this.clock * 2 + i))); shine(g, GLOW, p[0], p[1], 9 * big, 0, 0xFFFFFF, near); }
				else if (way) shine(g, FLARE, p[0], p[1], 30 * big, 0, 0xFFFFFF, near * .7); else gem(g, p[0], p[1], 3 * big, a(.7 * near, 0x6C6880));
				if (can) shine(g, SEAL, p[0], p[1], 26 + 5 * this.pulse(3), this.clock * .5f, GOLD, near * (.5 + .4 * this.pulse(3))); else if (on) shine(g, SEAL, p[0], p[1], 30, this.clock * .5f, rgb, .7);
				if (near > .5f) { double f = (near - .5) * 2; text(g, this.font, tr("talent.potz." + br.id() + "." + br.nodes().get(i).id()), p[0], p[1] + 15, 1, a(f, on ? 0xFFFFFF : lv > 0 ? PALE : way ? 0xD8D0C0 : 0x848098), 74); for (int j = 0; j < 5; j++) gem(g, p[0] - 12 + j * 6, p[1] + 23, 2, a(f, j < lv ? rgb : 0x625C7C)); }
			}
		}
		Systems.Branch br = Systems.TALENTS.get(this.branch); int rgb = BRANCH[this.branch], cx = this.w / 2, used = v.spent(this.branch); this.title(g, tr("talent.potz." + br.id()), tr("potz.lodge." + br.id() + ".what"));
		String free = v.free() > 0 ? tr("potz.lodge.free", v.free()) : tr("potz.lodge.nofree"); int fw = this.font.width(free) + 16; shine(g, GLOW, this.w - 6 - fw / 2f, 13, fw * 1.2f, 0, GOLD, v.free() > 0 ? .2 + .2 * this.pulse(3) : 0); gem(g, this.w - fw - 1, 13, 3, a(1, v.free() > 0 ? GOLD : DIM)); g.text(this.font, free, this.w - fw + 7, 9, a(1, v.free() > 0 ? GOLD : DIM));
		for (int s = -1; s <= 1; s += 2) { int to = this.branch + s; if (to < 0 || to >= STAR.length) continue; String n = tr("talent.potz." + Systems.TALENTS.get(to).id()); int bw = this.font.width(n) + 22, x = s < 0 ? 6 : this.w - 6 - bw; this.button(g, "turn" + s, s < 0 ? "< " + n : n + " >", x, this.h - 21, bw, BRANCH[to], false, () -> this.look(to)); }
		// detalle de la estrella señalada; sin señalar ninguna, la próxima que conviene
		int i = pick; if (i < 0) for (int j = 5; j >= 0; j--) if (used >= Hub.gate(j) && v.level(this.branch, j) < 5) { i = j; break; } if (i < 0) i = 5; int lv = v.level(this.branch, i), y = this.h - 70; Systems.Node n = br.nodes().get(i); int miss = Hub.gate(i) - used;
		band(g, cx, y, 200, 48, .72, NIGHT); band(g, cx, y, 200, 1, .9, rgb); band(g, cx, y + 47, 200, 1, .5, rgb); this.caps(g, tr("talent.potz." + br.id() + "." + n.id()) + " · " + tr("potz.lodge.level", lv, 5), cx, y + 10, 1, a(1, mix(rgb, 0xFFFFFF, .55f)), 300);
		String now = Systems.line(n.stat(), n.per() * lv).getString(), next = Systems.line(n.stat(), n.per() * (lv + 1)).getString(); text(g, this.font, lv == 0 ? tr("potz.lodge.gives", next) : lv >= 5 ? tr("potz.lodge.now", now) : tr("potz.lodge.nownext", now, next), cx, y + 23, 1, a(1, PALE), 330);
		boolean can = lv < 5 && miss <= 0 && v.free() > 0; String say = lv >= 5 ? tr("potz.ui.max") : miss > 0 ? tr("potz.lodge.locked", miss, tr("talent.potz." + br.id())) : v.free() <= 0 ? tr("potz.ui.talents.nopoints") : pick >= 0 ? tr("potz.lodge.learn") : tr("potz.lodge.point"); text(g, this.font, say, cx, y + 37, 1, a(1, lv >= 5 ? GOLD : can ? mix(OK, 0xFFFFFF, this.pulse(4) * .5f) : BAD), 330);
		if (pick >= 0) { int q = pick; this.spot("star" + pick, () -> this.send(Hub.LEARN, this.branch, q)); }
		int all = 0; for (int l : v.levels()) all += l; if (all > 0) { String r = this.sure > 0 ? tr("potz.lodge.sure") : tr("potz.lodge.forget"); int rw = Math.min(118, this.font.width(r) + 10); if (this.button(g, "forget", r, this.w - 6 - rw, 24, rw, this.sure > 0 ? BAD : 0x8C86A0, this.sure > 0, () -> { if (this.sure > 0) { this.sure = 0; this.send(Hub.FORGET, 0, 0); } else this.sure = 80; })) this.note(tr("potz.ui.talents.reset.cost") + " · " + tr("potz.ui.shop.have", v.marks())); }
	}
	private void look(int b) { if (b < 0 || b >= STAR.length || b == this.branch) return; this.branch = b; this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, .5f, 1 + b * .15f); }
	private void note(String s) { this.tip = s; }
	private String tip;

	// ---------------------------------------------------------------- equipo
	private int[] slot(int i) { int cx = this.w / 2, y = this.h / 2 - 62 + i % 3 * 46; return new int[] {i < 3 ? cx - 90 : cx + 66, y}; }
	private void gear(GuiGraphicsExtractor g, int rx, int ry) {
		var v = this.v; var me = this.minecraft_().player; int cx = this.w / 2, cy = this.h / 2, rgb = TINT[Hub.GEAR]; this.title(g, tr("potz.lodge.gear"), tr("potz.lodge.gear.how")); String say = null; ItemStack show = null; String want = null;
		shine(g, GLOW, cx, cy + 10, 200, 0, rgb, .3); shine(g, SEAL, cx, cy + 6, 128, this.clock * .08f, rgb, .5); shine(g, GLOW, cx, cy + 66, 110, 0, 0xFFFFFF, .25);
		// la bolsa: solo joyas
		int bx = 8, by = 48, n = 0, cols = 4; this.caps(g, tr("potz.lodge.bag"), bx + 42, by, 1, a(1, mix(rgb, 0xFFFFFF, .5f)), 84); band(g, bx + 42, by + 8, 44, 1, .8, rgb);
		for (int s = 0; s < me.getInventory().getContainerSize(); s++) { ItemStack x = me.getInventory().getItem(s); if (!(x.getItem() instanceof Trinkets.Jewel j)) continue; int px = bx + n % cols * 21, py = by + 14 + n / cols * 21; n++; if (py > this.h - 44) continue; boolean on = this.in(px, py, 20, 20); g.fill(px, py, px + 20, py + 20, a(on ? .5 : .55, on ? rgb : NIGHT)); g.outline(px, py, 20, 20, a(on ? 1 : .35, rgb)); g.item(x, px + 2, py + 2); if (on) { int q = s; show = x; want = j.data.slot(); say = tr("potz.lodge.wear"); this.spot("bag" + s, () -> this.send(Hub.WEAR, q, 0)); } }
		if (n == 0) this.wrap(g, tr("potz.lodge.nobag"), bx + 42, by + 18, 84, a(1, DIM), 9);
		for (int i = 0; i < 6; i++) {
			int[] p = this.slot(i); ItemStack x = v.worn().get(i); boolean on = this.in(p[0], p[1], 24, 24), fits = Trinkets.SLOTS.get(i).equals(want); if (!x.isEmpty()) shine(g, GLOW, p[0] + 12, p[1] + 12, 56, 0, rgb, .5); if (fits) shine(g, GLOW, p[0] + 12, p[1] + 12, 70, 0, GOLD, .5 + .5 * this.pulse(6));
			g.fill(p[0], p[1], p[0] + 24, p[1] + 24, a(.7, NIGHT)); frame(g, p[0], p[1], 24, 24, fits ? GOLD : rgb, on || fits ? 1 : x.isEmpty() ? .5 : .9); if (!x.isEmpty()) { item(g, x, p[0] + 12, p[1] + 12, 16); } else shine(g, FLARE, p[0] + 12, p[1] + 12, 16, 0, DIM, .35);
			text(g, this.font, tr("potz.slot." + Trinkets.SLOTS.get(i)), p[0] + 12, p[1] + 31, 1, a(1, x.isEmpty() ? DIM : PALE), 60); if (on && !x.isEmpty()) { int q = i; show = x; say = tr("potz.ui.takeoff"); this.spot("slot" + i, () -> this.send(Hub.TAKE, q, 0)); } else if (on) say = tr("potz.lodge.empty");
		}
		// bonificaciones
		int sx = this.w - 8 - 92, sy = 48; this.caps(g, tr("potz.lodge.stats"), sx + 46, sy, 1, a(1, mix(rgb, 0xFFFFFF, .5f)), 92); band(g, sx + 46, sy + 8, 48, 1, .8, rgb); sy += 14; if (v.stats().isEmpty()) this.wrap(g, tr("potz.ui.stats.none"), sx + 46, sy + 4, 90, a(1, DIM), 6);
		// los nombres largos bajan de línea; solo si no cabe todo se encoge la letra
		List<List<net.minecraft.util.FormattedCharSequence>> rows = new ArrayList<>(); int need = 0; for (var e : v.stats().entrySet()) { var l = this.font.split(Systems.line(e.getKey(), e.getValue()), 98); rows.add(l); need += l.size() * 9 + 2; }
		float fit = Math.min(1, (this.h - 34 - sy) / (float) Math.max(1, need)); g.pose().pushMatrix(); g.pose().translate(sx - 4, sy); g.pose().scale(fit, fit); int ly = 0; for (var l : rows) { gem(g, -4, ly + 4, 1.8f, a(1, rgb)); for (int q = 0; q < l.size(); q++) g.text(this.font, l.get(q), q == 0 ? 0 : 6, ly + q * 9, a(1, PALE)); ly += l.size() * 9 + 2; } g.pose().popMatrix();
		if (this.turn > .6f) { float f = this.k; InventoryScreen.extractEntityInInventoryFollowsMouse(g, (int) ((cx - 46) * f), (int) ((cy - 66) * f), (int) ((cx + 46) * f), (int) ((cy + 74) * f), (int) (58 * f), .0625f, rx, ry, me); }
		text(g, this.font, say == null ? tr("potz.lodge.gear.hint") : say, cx, this.h - 24, 1, a(1, say == null ? DIM : GOLD), 210); if (show != null) g.setTooltipForNextFrame(this.font, show, rx, ry);
	}

	// ---------------------------------------------------------------- tarjetas
	private int card(int i) { int gap = Math.min(16, (this.w - 3 * 124) / 4); return this.w / 2 + (i - 1) * (124 + gap) - 62; }
	/** Estela con icono y título; devuelve dónde empieza el hueco del texto. */
	private int plate(GuiGraphicsExtractor g, int i, int y, int high, int rgb, ItemStack icon, double glow) {
		int x = this.card(i); boolean on = this.in(x, y, 124, high); shine(g, GLOW, x + 62, y + high / 2f, 230, 0, rgb, glow + (on ? .12 : 0)); g.fillGradient(x, y, x + 124, y + high, a(.82, mix(NIGHT, rgb, .16f)), a(.88, NIGHT)); frame(g, x, y, 124, high, rgb, on ? 1 : .75);
		shine(g, SEAL, x + 62, y + 25, 46, this.clock * .2f + i, rgb, .5); shine(g, GLOW, x + 62, y + 25, 60, 0, rgb, .5); item(g, icon, x + 62, y + 25, 24); return y + 50;
	}
	/** Encargo abierto en el diario y figura de su presa. */
	private int job; private net.minecraft.world.entity.LivingEntity prey; private String preyId = "";
	private void pickJob() { this.job = 0; for (int i = 2; i >= 0; i--) if (!this.v.jobs().get(i).paid()) this.job = i; for (int i = 2; i >= 0; i--) if (this.v.jobs().get(i).ready()) this.job = i; }
	private int jobsLeft() { return this.w / 2 - Math.min(230, this.w / 2 - 8); }
	private net.minecraft.world.entity.LivingEntity prey(String id) {
		if (!id.equals(this.preyId)) { this.preyId = id; this.prey = null; if (Content.MOBS.containsKey(id) && Content.MOBS.get(id).create(this.minecraft_().level, net.minecraft.world.entity.EntitySpawnReason.LOAD) instanceof com.potz.PotzMob m) { m.setId(-7700000); m.setNoAi(true); m.setSilent(true); this.prey = m; } }
		if (this.prey != null) this.prey.tickCount = 100 + (int) (this.clock * 20); return this.prey;
	}
	/** Diario: los tres encargos a la izquierda y, del elegido, qué hacer, dónde, qué cuenta y qué paga. */
	private void jobs(GuiGraphicsExtractor g) {
		var v = this.v; int min = Math.max(1, Math.round(v.dawn() / 1200f)), done = 0, x = this.jobsLeft(), y = 44, lw = 142, full = this.w - 2 * x, high = Math.min(170, this.h - 44 - 36), rh = (high - 8) / 3; this.title(g, tr("potz.ui.contracts"), tr("potz.lodge.dawn", min));
		for (int i = 0; i < 3; i++) {
			Hub.Job j = v.jobs().get(i); int ry = y + i * (rh + 4), q = i, rgb = j.paid() ? 0x8C86A0 : j.ready() ? GOLD : TINT[Hub.CONTRACTS]; boolean on = i == this.job, hot = this.in(x, ry, lw, rh); if (j.paid()) done++; if (hot) this.spot("job" + i, () -> this.job = q);
			if (on || j.ready()) shine(g, GLOW, x + lw / 2f, ry + rh / 2f, 190, 0, rgb, (on ? .18 : 0) + (j.ready() ? .15 * this.pulse(4) : 0)); g.fillGradient(x, ry, x + lw, ry + rh, a(.86, mix(NIGHT, rgb, on ? .3f : hot ? .2f : .1f)), a(.86, NIGHT)); if (on) { frame(g, x, ry, lw, rh, rgb, 1); gem(g, x + lw + 5, ry + rh / 2f, 3, a(1, rgb)); } else g.outline(x, ry, lw, rh, a(hot ? .8 : .35, rgb));
			shine(g, GLOW, x + 16, ry + rh / 2f - 3, 34, 0, rgb, .5); item(g, j.icon(), x + 16, ry + rh / 2f - 3, 18); int ty = ry + 5; var l = this.font.split(Component.translatable("potz.lodge.job." + j.kind()).append(j.mob().isEmpty() ? Component.empty() : Component.literal(": ").append(Component.translatable("entity.potz." + j.mob()))), lw - 38); for (int k = 0; k < Math.min(2, l.size()); k++) g.text(this.font, l.get(k), x + 32, ty + k * 10 + (l.size() == 1 ? 4 : 0), a(1, j.paid() ? DIM : on ? 0xFFFFFF : PALE));
			bar(g, x + 32, ry + rh - 18, lw - 40, 3, j.have() / (float) j.need(), rgb, Util.getMillis()); String st = j.paid() ? tr("potz.ui.contracts.paid") : j.ready() ? tr("potz.lodge.claim") : j.have() + " / " + j.need(); float s = Math.min(1, (lw - 40) / (float) this.font.width(st)); g.pose().pushMatrix(); g.pose().translate(x + 32, ry + rh - 11); g.pose().scale(s, s); g.text(this.font, st, 0, 0, a(1, j.paid() ? OK : j.ready() ? GOLD : DIM)); g.pose().popMatrix();
		}
		Hub.Job j = v.jobs().get(this.job); int px = x + lw + 10, pw = full - lw - 10, rgb = j.paid() ? 0x8C86A0 : j.ready() ? GOLD : TINT[Hub.CONTRACTS]; g.fillGradient(px, y, px + pw, y + high, a(.86, mix(NIGHT, rgb, .14f)), a(.9, NIGHT)); frame(g, px, y, pw, high, rgb, .9);
		// la figura, o el icono en grande
		int fw = j.mob().isEmpty() ? 52 : 78, fx = px + pw - fw / 2 - 5, fy = y + (j.mob().isEmpty() ? 46 : 50); shine(g, GLOW, fx, fy, fw * 1.9f, 0, rgb, .4); shine(g, SEAL, fx, fy, fw - 4, this.clock * .15f, rgb, .55); var m = j.mob().isEmpty() ? null : this.prey(j.mob());
		if (m == null) item(g, j.icon(), fx, fy, 26); else if (this.turn > .6f) { float f = this.k, size = Math.min(66 * m.getScale() / m.getBbHeight(), 48 * m.getScale() / m.getBbWidth()); InventoryScreen.extractEntityInInventoryFollowsMouse(g, (int) ((fx - 38) * f), (int) ((fy - 40) * f), (int) ((fx + 38) * f), (int) ((fy + 42) * f), Math.max(4, (int) (size * f)), .03f, (fx - 26 + 52 * (float) Math.sin(this.clock * .5f)) * f, (fy - 4) * f, m); }
		int tw = pw - fw - 20, tx = px + 9; String base = "potz.job." + j.kind(); List<Component> say = new ArrayList<>(); say.add(this.point("potz.lodge.what", j.mob().isEmpty() ? Component.translatable(base + ".do", j.need()) : Component.translatable(base + ".do", j.need(), Component.translatable("entity.potz." + j.mob()))));
		say.add(j.mob().isEmpty() ? this.point("potz.lodge.howto", Component.translatable(base + ".how")) : this.point("potz.lodge.where", Component.translatable("potz.where." + j.where()).append(". ").append(Component.translatable("potz.when." + j.when())))); say.add(this.point("potz.lodge.note", Component.translatable(base + ".tip")));
		int room = high - 62, need = 0; for (Component c : say) need += this.font.split(c, tw).size() * 9 + 5; float fit = Math.min(1, room / (float) need); if (fit < 1) { need = 0; for (Component c : say) need += this.font.split(c, (int) (tw / fit)).size() * 9 + 5; fit = Math.min(fit, room / (float) need * 1.02f); }
		g.pose().pushMatrix(); g.pose().translate(tx, y + 8); g.pose().scale(fit, fit); int ly = 0; for (Component c : say) { for (var l : this.font.split(c, (int) (tw / fit))) { g.text(this.font, l, 0, ly, a(1, PALE)); ly += 9; } ly += 5; } g.pose().popMatrix();
		// paga exacta
		int by = y + high - 46; band(g, px + pw / 2, by - 5, pw / 2 - 6, 1, .6, rgb); String pay = tr("potz.lodge.pays"); g.text(this.font, pay, tx, by + 5, a(1, GOLD)); int ix = tx + this.font.width(pay) + 6; for (ItemStack s : new ItemStack[] {new ItemStack(Content.item("hunter_mark"), j.marks()), j.raw()}) { boolean on = this.in(ix, by, 18, 18); g.fill(ix, by, ix + 18, by + 18, a(on ? .6 : .6, on ? rgb : 0)); g.outline(ix, by, 18, 18, a(.5, rgb)); g.item(s, ix + 1, by + 1); g.itemDecorations(this.font, s, ix + 1, by + 1); if (on) g.setTooltipForNextFrame(this.font, s, Math.round(this.mx * this.k), Math.round(this.my * this.k)); ix += 22; } g.text(this.font, tr("potz.quest.xp", j.xp()), ix + 2, by + 5, a(1, OK));
		int cy = y + high - 21, half = (pw - 24) / 2, q = this.job; if (j.ready()) this.button(g, "claim" + q, tr("potz.lodge.claim"), px + 9, cy, half, GOLD, true, () -> this.send(Hub.CLAIM, q, 0)); else text(g, this.font, j.paid() ? tr("potz.ui.contracts.paid") : tr("potz.lodge.going", j.have(), j.need()), px + 9 + half / 2f, cy + 7, 1, a(1, j.paid() ? OK : PALE), half);
		this.button(g, "learn" + q, tr("potz.lodge.guide"), px + 15 + half, cy, half, rgb, false, () -> this.book(true, -1, switch (j.kind()) { case "boss" -> "bosses"; case "spawner" -> "ruins"; case "forge" -> "forge"; case "tower" -> "tower"; default -> "hordes"; }));
		int ny = this.h - 24; String s = tr("potz.ui.contracts.bonus"); text(g, this.font, s, this.w / 2f + 14, ny, 1, a(1, done == 3 ? OK : PALE), this.w - 60); float l = this.w / 2f + 14 - Math.min(this.w - 60, this.font.width(s)) / 2f; for (int i = 0; i < 3; i++) gem(g, l - 28 + i * 9, ny, 3, a(1, i < done ? GOLD : 0x625C7C));
	}
	/** "Dónde: …", con la etiqueta en dorado. */
	private Component point(String label, Component body) { return Component.empty().append(Component.translatable(label).withStyle(z -> z.withColor(GOLD))).append(" ").append(body); }
	private void path(GuiGraphicsExtractor g) {
		var v = this.v; this.title(g, tr("potz.lodge.path"), tr("potz.lodge.won", v.won(), 50)); bar(g, this.w / 2 - 100, 41, 200, 4, v.won() / 50f, TINT[Hub.PATH], Util.getMillis()); int top = 54, high = Math.min(156, this.h - 54 - 30); Ruins.Site s = v.next() < 0 ? null : Ruins.get(v.next());
		String[] head = {s == null ? tr("potz.ui.scribe.end") : tr("dungeon.potz." + s.index()), tr("potz.ui.tower"), tr("potz.ui.forge")}, sub = {s == null ? "" : tr("entity.potz." + s.boss()), tr("potz.ui.tower.best", v.tower()), tr("potz.ui.shop.have", v.marks())}, body = {s == null ? tr("potz.ui.scribe.end.hint") : tr("boss.potz." + s.boss() + ".tip"), tr("potz.lodge.tower"), tr("potz.lodge.forge")}, go = {tr("potz.lodge.see"), tr("potz.lodge.how"), tr("potz.lodge.how")};
		ItemStack[] icon = {new ItemStack(s == null ? Content.item("origin_key") : Content.item("sigil_" + s.boss())), new ItemStack(Content.item("tower_key")), new ItemStack(Content.item("ruin_forge"))}; int[] rgb = {s == null ? GOLD : mix(s.color() & 0xFFFFFF, 0xFFFFFF, .25f), 0xA070F0, 0xFF9040};
		for (int i = 0; i < 3; i++) { int x = this.card(i), y = this.plate(g, i, top, high, rgb[i], icon[i], i == 0 ? .2 + .1 * this.pulse(2) : .1), q = i; if (i == 0) { band(g, x + 62, top - 6, 60, 12, .95, NIGHT); text(g, this.font, tr("potz.lodge.next"), x + 62, top, 1, a(1, GOLD), 110); } y = this.wrap(g, head[i], x + 62, y - 2, 112, a(1, mix(rgb[i], 0xFFFFFF, .6f)), 2); y = this.wrap(g, sub[i], x + 62, y, 112, a(1, GOLD), 2); this.wrap(g, body[i], x + 62, y + 3, 114, a(1, 0xCFC6B4), Math.max(1, (top + high - 24 - y - 3) / 10));
			this.button(g, "card" + i, go[i], x + 12, top + high - 20, 100, rgb[i], false, () -> { if (q == 0) this.book(false, s == null ? 0 : s.index(), null); else this.book(true, -1, q == 1 ? "tower" : "forge"); }); }
	}

	// ---------------------------------------------------------------- entrada
	@Override public boolean mouseClicked(MouseButtonEvent e, boolean twice) { if (this.hit == null || this.turn < .3f) return true; Runnable r = this.hit; if (!this.over.startsWith("way")) this.sound(SoundEvents.UI_BUTTON_CLICK.value(), .3f, 1.3f); r.run(); return true; }
	@Override public boolean mouseScrolled(double x, double y, double dx, double dy) { if (this.page == Hub.TALENTS) this.look(this.branch - (int) Math.signum(dy)); return true; }
	@Override public boolean keyPressed(KeyEvent e) {
		var o = this.minecraft_().options; int key = e.key(); if (PotzClient.hub.matches(e) || o.keyInventory.matches(e)) { this.onClose(); return true; } if (e.isEscape()) { if (this.page == 0) this.onClose(); else this.go(0); return true; }
		int dx = o.keyRight.matches(e) || e.isRight() ? 1 : o.keyLeft.matches(e) || e.isLeft() ? -1 : 0, dy = o.keyDown.matches(e) || e.isDown() ? 1 : o.keyUp.matches(e) || e.isUp() ? -1 : 0;
		if (this.page == 0) { for (int i = 1; i < 5; i++) if ((dx != 0 || dy != 0) && WAY[i][0] == dx && WAY[i][1] == dy) { this.go(i); return true; } } else if (this.page == Hub.TALENTS && dx != 0) { this.look(this.branch + dx); return true; } else if (this.page == Hub.CONTRACTS && dy != 0) { this.job = Mth.clamp(this.job + dy, 0, 2); this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, .35f, 1.2f); return true; } else if (WAY[this.page][0] * dx < 0 || WAY[this.page][1] * dy < 0) { this.go(0); return true; } return true;
	}
	@Override public boolean isPauseScreen() { return false; }
}
