package com.potz.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.potz.Bolt;
import com.potz.Potz;
import com.potz.PotzMob;
import com.potz.Powers;
import com.potz.Ruins;
import com.potz.Vfx;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Motor de efectos: mallas con textura y mezcla aditiva, animadas en el cliente a partir de los avisos {@link Vfx}. */
public final class VfxClient {
	private static final int FULL = 0xF000F0, MAX = 420; private static final float PI = Mth.PI, TAU = Mth.TWO_PI;
	private static final Identifier ATLAS = Potz.id("textures/vfx/atlas.png");
	private static final RenderPipeline ADD_PIPE = pipe("vfx_add", BlendFunction.LIGHTNING, RenderPipelines.ENTITY_NO_LIGHTMAP_SNIPPET), MIX_PIPE = pipe("vfx_mix", BlendFunction.TRANSLUCENT, RenderPipelines.ENTITY_SNIPPET);
	private static final boolean OWN = shaders();
	private static final RenderType ADD = OWN ? RenderType.create("potz_vfx_add", RenderSetup.builder(ADD_PIPE).setOitPipelines(RenderPipelines.OIT_EYES).withTexture("Sampler0", ATLAS).createRenderSetup()) : RenderTypes.entityTranslucentEmissive(ATLAS);
	private static final RenderType MIX = OWN ? RenderType.create("potz_vfx_mix", RenderSetup.builder(MIX_PIPE).setOitPipelines(RenderPipelines.OIT_EYES).withTexture("Sampler0", ATLAS).useLightmap().useOverlay().createRenderSetup()) : RenderTypes.entityTranslucentEmissive(ATLAS);
	private static final List<Live> LIVE = new ArrayList<>();
	private static final Map<Bolt, ArrayDeque<Vec3>> TRAILS = new HashMap<>();
	private static final Map<Integer, Live> POSES = new HashMap<>();
	private static final Buf add = new Buf(), mix = new Buf();
	private static int clock; private static float now, partial, goal, amp, ampOld;
	/** Celdas propias de avisos y postura rota. */
	private static final int FILL = 43, STAR = 44; private static final float SHAKE_MAX = 1.35f; private static final int LEAVE = 5, AURAS = 4;
	/** Opacidad global del efecto en curso (salida suave), detalle según distancia y carga, y si solo se dibuja la base opaca. */
	private static float dim = 1, lod = 1; private static boolean inkOnly;
	/** Arco que recorren coronas y paredes: el círculo entero salvo en los avisos en cono. */
	private static float arc0, arc = Mth.TWO_PI;

	private static final class Live { final Vfx f; final int born; final int seed; int end = -1; ItemStackRenderState[] items; Entity on; Live(Vfx f, int born) { this.f = f; this.born = born; this.seed = Mth.floor(f.x() * 31 + f.z() * 17 + f.y() * 7) + born * 13 + f.kind().ordinal(); } }

	private static RenderPipeline pipe(String id, BlendFunction blend, RenderPipeline.Snippet base) {
		var b = RenderPipeline.builder(base, RenderPipelines.EYES_SNIPPET).withLocation(Potz.id("pipeline/" + id)).withCull(false).withColorTargetState(new ColorTargetState(blend)).withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false));
		return RenderPipelines.register((base == RenderPipelines.ENTITY_SNIPPET ? b.withBindGroupLayout(BindGroupLayouts.SAMPLER1) : b).build());
	}
	/**
	 * Con un pack de shaders, Iris alarga cada vértice y solo cambia el programa de los pipelines que conoce: uno propio sin asignar lee los
	 * vértices con otro tamaño y salen triángulos negros por toda la pantalla. Falso si Iris está y no los acepta: entonces se usan los del juego.
	 */
	private static boolean shaders() {
		if (!FabricLoader.getInstance().isModLoaded("iris")) return true;
		try {
			Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi"), prog = Class.forName("net.irisshaders.iris.api.v0.IrisProgram"); Object iris = api.getMethod("getInstance").invoke(null); var assign = api.getMethod("assignPipeline", RenderPipeline.class, prog);
			assign.invoke(iris, ADD_PIPE, prog.getField("EMISSIVE_ENTITIES").get(null)); assign.invoke(iris, MIX_PIPE, prog.getField("ENTITIES_TRANSLUCENT").get(null)); return true;
		} catch (ReflectiveOperationException | LinkageError e) { Potz.LOG.warn("Iris no aceptó los efectos propios; se dibujan con los del juego", e); return false; }
	}

	static void register() {
		ClientPlayNetworking.registerGlobalReceiver(Vfx.TYPE, (f, ctx) -> accept(f));
		ClientTickEvents.END_LEVEL_TICK.register(l -> tick());
		LevelRenderEvents.COLLECT_SUBMITS.register(VfxClient::render);
	}

	/** Efectos vivos; lo usan las pruebas. */
	public static int count() { return LIVE.size(); }
	public static void accept(Vfx f) {
		if (f.kind() == Vfx.Kind.POSE) { POSES.put(f.e(), new Live(f, clock)); return; }
		if (f.kind() == Vfx.Kind.SHAKE) { var p = Minecraft.getInstance().player; if (p != null) { float q = 1 - (float) Math.min(1, p.position().distanceTo(new Vec3(f.x(), f.y(), f.z())) / f.r()), k = f.s() * .55f * q * q; goal = Math.min(SHAKE_MAX, Math.max(goal, k) + .2f * Math.min(goal, k)); } return; }
		if (LIVE.size() >= MAX) { int i = 0; while (i < LIVE.size() && warns(LIVE.get(i).f)) i++; LIVE.remove(i < LIVE.size() ? i : 0); } LIVE.add(new Live(f, clock)); // un aviso nunca se sacrifica por un adorno
	}

	/** Avisos de golpe: se ven hasta el impacto y luego se apagan en unos ticks. */
	private static boolean warns(Vfx f) { return f.kind() == Vfx.Kind.ZONE || f.kind() == Vfx.Kind.LINE && f.v() > 0; }
	private static int leave(Vfx f) { return warns(f) ? LEAVE : f.kind() == Vfx.Kind.CHARGE ? 3 : 0; }

	private static void tick() {
		Minecraft mc = Minecraft.getInstance(); clock++; ampOld = amp; amp += (goal - amp) * .6f; goal = goal < .01f ? 0 : goal * .78f; for (Live e : LIVE) if (e.end < 0 && e.f.e() >= 0 && e.f.kind() != Vfx.Kind.GHOST && gone(mc, e)) e.end = clock; LIVE.removeIf(e -> clock - e.born > e.f.life() + leave(e.f) || e.end >= 0 && clock - e.end >= LEAVE); POSES.values().removeIf(e -> clock - e.born > e.f.life());
		if (mc.level == null) return; for (Entity e : mc.level.entitiesForRendering()) if (e instanceof Bolt b) TRAILS.computeIfAbsent(b, k -> new ArrayDeque<>());
		for (Iterator<Map.Entry<Bolt, ArrayDeque<Vec3>>> i = TRAILS.entrySet().iterator(); i.hasNext(); ) {
			var t = i.next(); Bolt b = t.getKey(); if (b.level() != mc.level) { i.remove(); continue; }
			if (b.isRemoved()) { if (b.tickCount < 98) { int c = b.kind().color; accept(new Vfx(Vfx.Kind.PUFF, b.getX(), b.getY(), b.getZ(), new Vec3(0, 1, 0), 1.1f, 9, c, 0xffffff, 11, -1, Vfx.DOT, new int[0])); } i.remove(); continue; }
			t.getValue().addFirst(b.position()); while (t.getValue().size() > 9) t.getValue().removeLast();
		}
	}
	private static boolean gone(Minecraft mc, Live e) { Entity on = mc.level == null ? null : mc.level.getEntity(e.f.e()); if (on != null) e.on = on; return e.on != null && (e.on.isRemoved() || e.on instanceof LivingEntity v && v.isDeadOrDying()); }

	// ---------------------------------------------------------------- lienzo
	private static final class Buf {
		float[] v = new float[5 * 4096]; int[] c = new int[4096]; int n;
		void put(double x, double y, double z, float u, float w, int argb) { if (dim < 1) argb = (int) ((argb >>> 24) * dim) << 24 | argb & 0xffffff; if (this.n == this.c.length) { this.v = java.util.Arrays.copyOf(this.v, this.v.length * 2); this.c = java.util.Arrays.copyOf(this.c, this.c.length * 2); } int i = this.n * 5; this.v[i] = (float) x; this.v[i + 1] = (float) y; this.v[i + 2] = (float) z; this.v[i + 3] = u; this.v[i + 4] = w; this.c[this.n++] = argb; }
		void flush(PoseStack ps, OrderedSubmitNodeCollector out, RenderType t) {
			if (this.n == 0) return; int n = this.n; float[] v = java.util.Arrays.copyOf(this.v, n * 5); int[] c = java.util.Arrays.copyOf(this.c, n); this.n = 0;
			// el vértice entero de una vez y la normal calculada una sola vez: mismo resultado, la mitad de trabajo por vértice
			out.submitCustomGeometry(ps, t, (pose, b) -> { Vector3f at = new Vector3f(), up = pose.transformNormal(0, 1, 0, new Vector3f()); var m = pose.pose();
				for (int i = 0; i < n; i++) { m.transformPosition(v[i * 5], v[i * 5 + 1], v[i * 5 + 2], at); b.addVertex(at.x, at.y, at.z, c[i], v[i * 5 + 3], v[i * 5 + 4], OverlayTexture.NO_OVERLAY, FULL, up.x, up.y, up.z); } });
		}
	}
	/** Cuánta base opaca lleva debajo lo aditivo: sin ella, a pleno día la luz no se ve. */
	private static float under; private static final float GAIN = .54f; private static Vector3f right = new Vector3f(), up = new Vector3f();

	private static int argb(int rgb, float a) { return (int) (Mth.clamp(a, 0, 1) * 255) << 24 | rgb & 0xffffff; }
	private static int deep(int rgb) { return (rgb >> 16 & 255) * 7 / 10 << 16 | (rgb >> 8 & 255) * 7 / 10 << 8 | (rgb & 255) * 7 / 10; }
	private static int blend(int a, int b, float t) { t = Mth.clamp(t, 0, 1); int r = 0; for (int s = 0; s <= 16; s += 8) r |= (int) Mth.lerp(t, a >> s & 255, b >> s & 255) << s; return r; }
	private static float u(int cell, float u) { return (cell % 8 + .006f + Mth.clamp(u, 0, 1) * .988f) / 8; }
	private static float w(int cell, float v) { return (cell / 8 + .006f + Mth.clamp(v, 0, 1) * .988f) / 6; }
	private static float saw(float x) { x = Math.abs(x % 2); return x > 1 ? 2 - x : x; }
	private static float ss(float a, float b, float x) { float t = Mth.clamp((x - a) / (b - a), 0, 1); return t * t * (3 - 2 * t); }
	private static float out(float t) { t = 1 - Mth.clamp(t, 0, 1); return 1 - t * t * t; }
	private static float back(float t) { t = Mth.clamp(t, 0, 1) - 1; return 1 + 2.7f * t * t * t + 1.7f * t * t; }
	/** Azar fijo de cada chispa: el mismo fotograma siempre sale igual. */
	private static float rnd(int seed, int i) { int h = seed * 374761393 + i * 668265263; h = (h ^ h >>> 13) * 1274126177; return ((h ^ h >>> 16) & 0xffff) / 65536f; }

	private static void vert(double x, double y, double z, int cell, float u, float v, int rgb, float a) { float uu = u(cell, u), vv = w(cell, v); if (inkOnly) { mix.put(x, y, z, uu, vv, argb(rgb, a)); return; } add.put(x, y, z, uu, vv, argb(rgb, a * GAIN)); if (under > 0) mix.put(x, y, z, uu, vv, argb(deep(rgb), a * under)); }
	/** Cartel que mira a la cámara. */
	private static void bill(int cell, double x, double y, double z, float size, float rot, int rgb, float a) { bill(cell, x, y, z, size, size, rot, rgb, a); }
	private static void bill(int cell, double x, double y, double z, float sx, float sy, float rot, int rgb, float a) {
		a *= near(x, y, z, Math.max(sx, sy)); if (a <= .004f || sx <= 0) return; float c = Mth.cos(rot), s = Mth.sin(rot);
		for (int i = 0; i < 4; i++) { float p = i == 0 || i == 3 ? -1 : 1, q = i < 2 ? -1 : 1, m = (p * c - q * s) * sx, n = (p * s + q * c) * sy; vert(x + right.x * m + up.x * n, y + right.y * m + up.y * n, z + right.z * m + up.z * n, cell, (p + 1) / 2, (1 - q) / 2, rgb, a); }
	}
	/** Quien está dentro de una columna de luz la ve tenue. */
	private static float inside(double x, double y, double z, double r, double s) { return y > .5 || y + s < -.5 ? 1 : .1f + .9f * ss((float) r * 1.1f, (float) r * 1.6f + 1.6f, (float) Math.hypot(x, z)); }
	/** Lo que envuelve la cámara se apaga: el jugador nunca se queda a ciegas por su propio destello. */
	private static float near(double x, double y, double z, float size) { return ss(.15f, 1.5f, (float) Math.sqrt(x * x + y * y + z * z) / Math.max(.3f, size)); }
	private static void smoke(double x, double y, double z, float size, float rot, int rgb, float a) {
		a *= near(x, y, z, size); if (a <= .004f) return; float c = Mth.cos(rot) * size, s = Mth.sin(rot) * size;
		for (int i = 0; i < 4; i++) { float p = i == 0 || i == 3 ? -1 : 1, q = i < 2 ? -1 : 1, m = p * c - q * s, n = p * s + q * c; mix.put(x + right.x * m + up.x * n, y + right.y * m + up.y * n, z + right.z * m + up.z * n, u(5, (p + 1) / 2), w(5, (1 - q) / 2), argb(rgb, a)); }
	}
	/** Tono de aviso: el del jefe, pero nunca tan oscuro que no se lea. */
	private static int vivid(int c) { float m = Math.max(1, Math.max(c >> 16 & 255, Math.max(c >> 8 & 255, c & 255))); if (m >= 215) return c; float k = 215 / m; int v = Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); return m < 40 ? 0xb8a0d8 : v; }
	/** Latido suave que solo aparece en el último tramo y acaba encendido justo en el impacto. */
	private static float blink(float left, float p) { return ss(.6f, .78f, p) * (.5f + .5f * Mth.cos(left * TAU / 6)); }
	/** Banda plana de color liso (o de tinta, para el contorno oscuro que se lee sobre suelos claros). */
	private static void band(double x, double y, double z, float r0, float r1, int cell, int rgb, float a, boolean dark) { inkOnly = dark; annulus(x, y, z, EX, EZ, r0, r1, cell, 0, 0, rgb, a); inkOnly = false; }
	/** Tira plana en el suelo, entre dos fracciones del recorrido; {@code v0} y {@code v1} son los bordes de la textura. */
	private static void strip(double x, double y, double z, Vec3 d, Vec3 side, float from, float to, float w0, float w1, int cell, float v0, float v1, int rgb, float a, boolean dark) {
		if (a <= .004f || to <= from) return; inkOnly = dark; int n = Mth.clamp((int) (d.length() * (to - from) / 3), 1, 16);
		for (int i = 0; i < n; i++) for (int k = 0; k < 4; k++) { float t = Mth.lerp((float) (k == 1 || k == 2 ? i + 1 : i) / n, from, to), w = k < 2 ? w0 : w1; vert(x + d.x * t + side.x * w, y + d.y * t, z + d.z * t + side.z * w, cell, .5f, k < 2 ? v0 : v1, rgb, a); }
		inkOnly = false;
	}
	/** Plano definido por dos ejes. */
	private static void plane(int cell, double x, double y, double z, Vec3 e1, Vec3 e2, float size, float rot, int rgb, float a) {
		if (a <= .004f || size <= 0) return; float c = Mth.cos(rot) * size, s = Mth.sin(rot) * size;
		for (int i = 0; i < 4; i++) { float p = i == 0 || i == 3 ? -1 : 1, q = i < 2 ? -1 : 1, m = p * c - q * s, n = p * s + q * c; vert(x + e1.x * m + e2.x * n, y + e1.y * m + e2.y * n, z + e1.z * m + e2.z * n, cell, (p + 1) / 2, (1 - q) / 2, rgb, a); }
	}
	private static final Vec3 EX = new Vec3(1, 0, 0), EY = new Vec3(0, 1, 0), EZ = new Vec3(0, 0, 1);
	private static Vec3[] basis(Vec3 n) { if (Math.abs(n.y) > .98) return new Vec3[] {EX, EZ}; Vec3 a = n.cross(EY).normalize(); return new Vec3[] {a, a.cross(n).normalize()}; }
	/** Corona plana entre dos radios: v recorre el ancho. */
	private static void annulus(double x, double y, double z, Vec3 e1, Vec3 e2, float r0, float r1, int cell, float reps, float rot, int rgb, float a) {
		if (a <= .004f || r1 <= 0) return; r0 = Math.max(0, r0); int n = Mth.clamp((int) (r1 * 9), 28, 72);
		for (int i = 0; i < n; i++) { float a0 = rot + arc0 + arc * i / n, a1 = rot + arc0 + arc * (i + 1) / n, u0 = reps * i / n, u1 = reps * (i + 1) / n; float s0 = saw(u0), s1 = saw(u1);
			float c0 = Mth.cos(a0), z0 = Mth.sin(a0), c1 = Mth.cos(a1), z1 = Mth.sin(a1);
			point(x, y, z, e1, e2, c0 * r0, z0 * r0, cell, s0, 1, rgb, a); point(x, y, z, e1, e2, c0 * r1, z0 * r1, cell, s0, 0, rgb, a); point(x, y, z, e1, e2, c1 * r1, z1 * r1, cell, s1, 0, rgb, a); point(x, y, z, e1, e2, c1 * r0, z1 * r0, cell, s1, 1, rgb, a); }
	}
	private static void spoke(double x, double y, double z, Vec3 e1, Vec3 e2, float ang, float r, int cell, float u, float v, int rgb, float a) { point(x, y, z, e1, e2, Mth.cos(ang) * r, Mth.sin(ang) * r, cell, u, v, rgb, a); }
	private static void point(double x, double y, double z, Vec3 e1, Vec3 e2, double c, double s, int cell, float u, float v, int rgb, float a) { vert(x + e1.x * c + e2.x * s, y + e1.y * c + e2.y * s, z + e1.z * c + e2.z * s, cell, u, v, rgb, a); }
	/** Pared circular (cilindro o cono). */
	private static void tube(double x, double y, double z, float r0, float r1, float h, int cell, float reps, float rot, int rgb, float a) {
		if (a <= .004f || h == 0) return; int n = Mth.clamp((int) (Math.max(r0, r1) * 9), 24, 72);
		for (int i = 0; i < n; i++) { float a0 = rot + arc0 + arc * i / n, a1 = rot + arc0 + arc * (i + 1) / n, s0 = saw(reps * i / n), s1 = saw(reps * (i + 1) / n), c0 = Mth.cos(a0), z0 = Mth.sin(a0), c1 = Mth.cos(a1), z1 = Mth.sin(a1);
			vert(x + c0 * r0, y, z + z0 * r0, cell, s0, 1, rgb, a); vert(x + c1 * r0, y, z + z1 * r0, cell, s1, 1, rgb, a); vert(x + c1 * r1, y + h, z + z1 * r1, cell, s1, 0, rgb, a); vert(x + c0 * r1, y + h, z + z0 * r1, cell, s0, 0, rgb, a); }
	}
	/** Memoria de trabajo de las cintas: se reutiliza en lugar de pedirla en cada una. */
	private static double[] ribbonSide = new double[768]; private static float[] ribbonU = new float[128];
	/** Cinta que mira a la cámara, a lo largo de unos puntos (relativos a la cámara). */
	private static void ribbon(double[] p, int n, float w0, float w1, int cell, float perBlock, float scroll, int c0, int c1, float a0, float a1) {
		if (n < 2) return; if (n > ribbonU.length) { ribbonU = new float[n * 2]; ribbonSide = new double[n * 6]; } double[] sx = ribbonSide; float run = scroll; float[] us = ribbonU;
		for (int i = 0; i < n; i++) {
			int j = Math.max(0, i - 1) * 3, k = Math.min(n - 1, i + 1) * 3; double tx = p[k] - p[j], ty = p[k + 1] - p[j + 1], tz = p[k + 2] - p[j + 2], x = p[i * 3], y = p[i * 3 + 1], z = p[i * 3 + 2], ax = ty * z - tz * y, ay = tz * x - tx * z, az = tx * y - ty * x, q = Math.sqrt(ax * ax + ay * ay + az * az); if (q < 1e-6) q = 1; double m = Mth.lerp((float) i / (n - 1), w0, w1) / q;
			sx[i * 3] = ax * m; sx[i * 3 + 1] = ay * m; sx[i * 3 + 2] = az * m; if (i > 0) { double dx = x - p[i * 3 - 3], dy = y - p[i * 3 - 2], dz = z - p[i * 3 - 1]; run += (float) Math.sqrt(dx * dx + dy * dy + dz * dz) * perBlock; } us[i] = perBlock == 0 ? .5f : run;
		}
		for (int i = 0; i + 1 < n; i++) for (int e = 0; e < 4; e++) { int k = e == 0 || e == 3 ? i : i + 1; float s = e < 2 ? -1 : 1, t = (float) k / (n - 1); vert(p[k * 3] + sx[k * 3] * s, p[k * 3 + 1] + sx[k * 3 + 1] * s, p[k * 3 + 2] + sx[k * 3 + 2] * s, cell, saw(us[k]), (s + 1) / 2, blend(c0, c1, t), Mth.lerp(t, a0, a1)); }
	}
	private static double[] straight(double x, double y, double z, Vec3 d, int n) { double[] p = new double[n * 3]; for (int i = 0; i < n; i++) { double t = (double) i / (n - 1); p[i * 3] = x + d.x * t; p[i * 3 + 1] = y + d.y * t; p[i * 3 + 2] = z + d.z * t; } return p; }
	/** Estela de filo: de la cola (a0) a la punta (a1) sobre el plano e1-e2. */
	private static void sweep(double x, double y, double z, Vec3 e1, Vec3 e2, float r0, float r1, float a0, float a1, int rgb, float a) {
		if (a <= .004f || Math.abs(a1 - a0) < .01f) return; int n = Mth.clamp((int) (Math.abs(a1 - a0) * 9), 6, 48);
		for (int i = 0; i < n; i++) { float t0 = (float) i / n, t1 = (float) (i + 1) / n, b0 = Mth.lerp(t0, a0, a1), b1 = Mth.lerp(t1, a0, a1); float i0 = Mth.lerp(t0, r1 * .92f, r0), i1 = Mth.lerp(t1, r1 * .92f, r0);
			spoke(x, y, z, e1, e2, b0, i0, 3, t0, 1, rgb, a); spoke(x, y, z, e1, e2, b0, r1, 3, t0, 0, rgb, a); spoke(x, y, z, e1, e2, b1, r1, 3, t1, 0, rgb, a); spoke(x, y, z, e1, e2, b1, i1, 3, t1, 1, rgb, a); }
	}
	/** Chispas con gravedad, estiradas en la dirección en que vuelan. */
	private static void sparks(double x, double y, double z, int n, float reach, float lift, float fall, float p, float size, int cell, int a, int b, int seed) {
		n = Math.max(3, (int) (n * lod)); float f = out(p); for (int i = 0; i < n; i++) { float q = rnd(seed, i * 5) * TAU, h = rnd(seed, i * 5 + 1), v = .35f + .65f * rnd(seed, i * 5 + 2), die = .55f + .45f * rnd(seed, i * 5 + 3); if (p > die) continue; float o = Mth.sqrt(1 - (h * 2 - 1) * (h * 2 - 1)) * v * reach, yy = ((h * 2 - 1) * reach + lift * reach) * v;
			double px = x + Mth.cos(q) * o * f, py = y + yy * f - fall * p * p * reach, pz = z + Mth.sin(q) * o * f; float s = size * (1 - p / die) * (.5f + rnd(seed, i * 5 + 4)); int c = blend(b, a, p * 1.6f);
			if (cell == Vfx.DOT) { double g = Math.max(0, p - .09f), k = out((float) g); double[] l = {x + Mth.cos(q) * o * k, y + yy * k - fall * g * g * reach, z + Mth.sin(q) * o * k, px, py, pz}; ribbon(l, 2, 0, s, 4, 0, 0, a, c, 0, 1); bill(Vfx.DOT, px, py, pz, s * 1.3f, 0, c, .9f); }
			else bill(cell, px, py, pz, s * 2, q + p * 5 * (h - .5f) * 4, c, 1 - ss(die * .6f, die, p)); }
	}

	/** Alto a la vista: el modelo de un jefe sobresale de su caja de golpe. */
	private static float tall(PotzMob m) { float h = m.getBbHeight(); return Math.max(h, Math.min(1.95f * m.spec.scale(), 2 * h)); }
	/** Brasas que se despegan del suelo, se mecen y se apagan poco a poco. */
	private static void embers(double x, double y, double z, int n, float reach, float rise, float p, float size, int a, int b, int seed) {
		n = Math.max(2, (int) (Math.min(18, n) * lod)); for (int i = 0; i < n; i++) { float k = Mth.clamp((p - .3f * rnd(seed, i + 300)) / .7f, 0, 1); if (k <= 0 || k >= 1) continue; float g = rnd(seed, i + 320) * TAU, o = reach * Mth.sqrt(rnd(seed, i + 340)) * (.6f + .4f * out(p)), sway = .16f * Mth.sin(k * 7 + i); bill(Vfx.DOT, x + Mth.cos(g) * o + sway, y + rise * out(k) * (.4f + .6f * rnd(seed, i + 360)), z + Mth.sin(g) * o + sway * .7f, size * (1.3f - .7f * k), 0, blend(b, a, k * 1.4f), Mth.sin(PI * Mth.sqrt(k))); }
	}
	/** Franja del suelo que barrerá un rayo o una embestida, con el ancho real. */
	private static void lane(double x, double y, double z, Vec3 d, float r, int c, float t, float p, float left) {
		Vec3 side = new Vec3(-d.z, 0, d.x); if (side.lengthSqr() < 1e-6) return; side = side.normalize(); int hi = blend(c, 0xffffff, .6f); float al = out(t / 4), hit = blink(left, p), w = Mth.clamp(r * .1f, .06f, .14f), edge = (float) (w * 2.5 / Math.max(1, d.length())); under = .8f;
		strip(x, y, z, d, side, 0, 1, -r, r, FILL, .45f, .45f, 0x0a0810, .5f * al, true); strip(x, y + .006, z, d, side, 0, 1, -r, r, FILL, .5f, .5f, c, .4f * al, false); strip(x, y + .01, z, d, side, 0, p, -r, 0, FILL, .1f, .7f, c, (.6f + .35f * hit) * al, false); strip(x, y + .01, z, d, side, 0, p, 0, r, FILL, .7f, .1f, c, (.6f + .35f * hit) * al, false);
		for (int i = -1; i < 2; i += 2) { strip(x, y + .008, z, d, side, 0, 1, i * (r - w * 1.4f), i * (r + w), FILL, 0, 0, 0x0a0810, .6f * al, true); under = 1; strip(x, y + .014, z, d, side, 0, 1, i * (r - w * .7f), i * (r + w * .2f), FILL, 0, 0, blend(c, hi, hit), al, false); }
		under = 0; strip(x, y + .018, z, d, side, Math.max(0, p - edge), p, -r, r, FILL, 0, 0, hi, .7f * al, false);
	}

	// ---------------------------------------------------------------- dibujo
	private static void render(LevelRenderContext ctx) {
		Minecraft mc = Minecraft.getInstance(); if (mc.level == null) return; var cam = ctx.levelState().cameraRenderState; partial = cam.cameraEntityPartialTicks; now = clock + partial; add.n = mix.n = 0;
		cam.orientation.transform(right.set(1, 0, 0)); cam.orientation.transform(up.set(0, 1, 0)); PoseStack ps = ctx.poseStack(); SubmitNodeCollector out = ctx.submitNodeCollector(); Vec3 eye = cam.pos;
		float busy = 1 - .5f * ss(90, 260, LIVE.size());
		for (Live e : LIVE) {
			float t = now - e.born, p = t / e.f.life(); int tail = leave(e.f); if (p < 0 || p >= 1 && tail == 0) continue; dim = e.end < 0 ? 1 : 1 - ss(0, LEAVE, now - e.end); if (p >= 1) { dim *= 1 - ss(0, tail, t - e.f.life()); t = e.f.life(); p = 1; } if (dim <= .01f) continue;
			under = .5f; lod = busy * (1 - .6f * ss(28, 72, (float) eye.distanceTo(new Vec3(e.f.x(), e.f.y(), e.f.z())))); draw(mc, ps, out, e, t, p, eye);
		}
		dim = 1; lod = busy; auras(mc, eye); trails(eye); mix.flush(ps, out.order(1), MIX); add.flush(ps, out.order(2), ADD);
	}

	/** Aura discreta de los jefes: brasas y un cerco del color de su reino, un poco más viva en cada fase. */
	private static void auras(Minecraft mc, Vec3 eye) {
		int left = AURAS; for (Entity e : mc.level.entitiesForRendering()) {
			if (!(e instanceof PotzMob m) || !m.spec.boss() || m.isDeadOrDying() || m.isInvisible() || m.cast() == Powers.BURIED) continue; double far = e.distanceToSqr(eye.x, eye.y, eye.z); if (far > 56 * 56) continue; if (left-- <= 0) return;
			int ph = m.mood() & 3, c = vivid(Ruins.get(m.spec.index()).color()), seed = m.getId() * 31; Vec3 q = m.getPosition(partial); double x = q.x - eye.x, y = q.y - eye.y, z = q.z - eye.z; float w = m.getBbWidth() * .62f + .35f, h = tall(m), age = m.tickCount + partial, al = (1 - ss(40, 56, (float) Math.sqrt(far))) * Math.min(1, age / 30) * (.42f + .2f * ph), beat = .85f + .15f * Mth.sin(age * .09f);
			under = .25f; if (m.onGround()) { plane(0, x, y + .05, z, EX, EZ, w * 1.9f, 0, c, .5f * al * beat); plane(2, x, y + .06, z, EX, EZ, w * 1.25f * (.97f + .03f * Mth.sin(age * .09f)), 0, c, .55f * al); }
			int n = 5 + ph * 4; for (int i = 0; i < n; i++) { float k = (age * (.011f + .006f * rnd(seed, i)) + rnd(seed, i + 40)) % 1, g = rnd(seed, i + 80) * TAU + age * .012f, o = w * (1.05f - .25f * k); bill(i % 4 == 0 ? 1 : Vfx.DOT, x + Mth.cos(g) * o, y + k * h * 1.05, z + Mth.sin(g) * o, (i % 4 == 0 ? .2f : .085f) * (1 + h * .08f), g, i % 3 == 0 ? blend(c, 0xffffff, .5f) : c, 1.5f * al * Mth.sin(k * PI)); }
			for (int i = 0; i < ph; i++) { int s = 14; double[] l = new double[s * 3]; for (int j = 0; j < s; j++) { float v = (float) j / (s - 1), g = v * 2.6f + age * .035f + i * TAU / Math.max(1, ph); l[j * 3] = x + Mth.cos(g) * w * (1.1f - .3f * v); l[j * 3 + 1] = y + .1 + v * h * .75; l[j * 3 + 2] = z + Mth.sin(g) * w * (1.1f - .3f * v); } ribbon(l, s, .11f, .02f, 4, .3f, -age * .02f, c, c, .7f * al, 0); }
		}
	}

	private static void trails(Vec3 eye) {
		under = .35f; for (var t : TRAILS.entrySet()) {
			Bolt b = t.getKey(); if (b.isRemoved() || t.getValue().isEmpty()) continue; int c = b.kind().color, m = t.getValue().size(); Vec3 q = b.getPosition(partial).subtract(eye).add(0, b.getBbHeight() / 2, 0);
			int n = m; double[] line = new double[n * 3]; int k = 0; for (Vec3 v : t.getValue()) { if (k == 0) { line[0] = q.x; line[1] = q.y; line[2] = q.z; } else { line[k * 3] = v.x - eye.x; line[k * 3 + 1] = v.y - eye.y + b.getBbHeight() / 2; line[k * 3 + 2] = v.z - eye.z; } k++; }
			ribbon(line, n, .42f, .04f, 4, .4f, -now * .3f, c, c, .85f, 0); ribbon(line, n, .16f, 0, 4, 0, 0, 0xffffff, c, .9f, 0);
			float beat = 1 + .15f * Mth.sin(now * 1.3f + b.getId()); bill(0, q.x, q.y, q.z, 1.05f * beat, 0, c, .75f); bill(1, q.x, q.y, q.z, .95f * beat, now * .25f + b.getId(), blend(c, 0xffffff, .5f), .9f);
		}
	}

	private static void draw(Minecraft mc, PoseStack ps, SubmitNodeCollector out, Live e, float t, float p, Vec3 eye) {
		Vfx f = e.f; double x = f.x() - eye.x, y = f.y() - eye.y, z = f.z() - eye.z; float r = f.r(), s = f.s(), fade = 1 - ss(.55f, 1, p); int a = f.a(), b = f.b(), seed = e.seed; Vec3 d = f.d();
		if (f.e() >= 0 && f.kind() != Vfx.Kind.LINE && f.kind() != Vfx.Kind.ZONE && f.kind() != Vfx.Kind.GHOST) { Entity on = e.on != null ? e.on : mc.level.getEntity(f.e()); if (on != null) { Vec3 q = on.getPosition(partial); boolean own = f.kind() == Vfx.Kind.SIGIL || f.kind() == Vfx.Kind.CHARGE; Vec3 o = own ? new Vec3(f.x(), f.y(), f.z()).subtract(anchor(e, q)) : Vec3.ZERO; x = q.x + o.x - eye.x; y = q.y + o.y - eye.y; z = q.z + o.z - eye.z; } }
		switch (f.kind()) {
			case RING -> { float w = .16f + s * .11f, g = 1 + p * .04f; annulus(x, y + .04, z, EX, EZ, r * g - w, r * g + w, 4, Math.max(4, Math.round(r * 3)) * 2, now * .02f, a, .9f * (1 - p)); }
			case LINE -> {
				int n = Mth.clamp((int) d.length(), 2, 40); double[] l = straight(x, y, z, d, n);
				if (f.v() == 2) { lane(x, y + .05, z, d, r, vivid(a), t, p, f.life() - t); }
				else if (f.v() == 1) { // trazo entero tenue sobre tinta y, encima, la carga que avanza hasta el final justo al disparar
					int c = vivid(a), hi = blend(c, 0xffffff, .6f); float al = out(t / 4), hit = blink(f.life() - t, p); inkOnly = true; ribbon(l, n, r * .75f, r * .75f, 4, 0, 0, 0x0a0810, 0x0a0810, .5f * al, .5f * al); inkOnly = false; ribbon(l, n, r * .5f, r * .5f, 4, .5f, -now * .08f, c, c, .4f * al, .4f * al);
					if (p > .02f) { double[] g = straight(x, y, z, d.scale(p), n); under = .7f; ribbon(g, n, r * (.5f + .3f * hit), r * (.5f + .3f * hit), 4, .5f, -now * .12f, c, c, .85f * al, .85f * al); under = 0; ribbon(g, n, r * .16f, r * (.2f + .12f * hit), 4, 0, 0, hi, hi, .35f * al, .9f * al); bill(1, x + d.x * p, y + d.y * p, z + d.z * p, .35f + r * 1.1f, now * .12f, hi, .8f * al); }
				}
				else { ribbon(l, n, r * (1 - p * .7f), r * (1 - p * .7f), 4, .5f, -now * .3f, a, a, 1 - p, 1 - p); ribbon(l, n, r * .3f, r * .3f, 4, 0, 0, 0xffffff, 0xffffff, .8f * (1 - p), .8f * (1 - p)); }
			}
			case SIGIL -> {
				Vec3 n = d.normalize(); Vec3[] q = basis(n); float in = back(t / 7), al = Math.min(1, t / 3) * fade, turn = now * .035f, fl = .85f + .15f * Mth.sin(now * .7f); int cell = 16 + f.v(); double h = .06;
				plane(0, x + n.x * h, y + n.y * h, z + n.z * h, q[0], q[1], r * 1.35f * in, 0, a, .22f * al); plane(cell, x + n.x * h, y + n.y * h, z + n.z * h, q[0], q[1], r * in, turn, a, al * fl);
				under = 0; plane(cell, x + n.x * (h + .02), y + n.y * (h + .02), z + n.z * (h + .02), q[0], q[1], r * in, turn, b, .3f * al); double k = .18 + r * .16 * out(t / 12); plane(2, x + n.x * k, y + n.y * k, z + n.z * k, q[0], q[1], r * .82f * in, 0, b, .55f * al); plane(cell, x + n.x * k * 2, y + n.y * k * 2, z + n.z * k * 2, q[0], q[1], r * .5f * in, -turn * 2.2f, b, .7f * al);
				if (Math.abs(n.y) > .9) tube(x, y + h, z, r * .97f * in, r * 1.04f * in, (.35f + r * .22f) * in, 7, Math.round(r * 4) * 2, turn, a, .55f * al);
				for (int i = 0; i < 8 + r * 2; i++) { float u = (t * .035f + rnd(seed, i)) % 1, g = rnd(seed, i + 99) * TAU + turn, o = r * (.35f + .6f * rnd(seed, i + 50)) * in; double hh = u * (.6 + r * .55); bill(Vfx.DOT, x + (q[0].x * Mth.cos(g) + q[1].x * Mth.sin(g)) * o + n.x * hh, y + (q[0].y * Mth.cos(g) + q[1].y * Mth.sin(g)) * o + n.y * hh, z + (q[0].z * Mth.cos(g) + q[1].z * Mth.sin(g)) * o + n.z * hh, .09f * (1 - u), 0, b, al); }
			}
			case ZONE -> { // aviso de golpe: borde fijo (la zona real) y relleno que llega a él en el instante del impacto. v 1: cono; v 2: dona con el centro a salvo
				int c = vivid(a), hi = blend(c, 0xffffff, .6f); float al = out(t / 4), hit = blink(f.life() - t, p), w = Mth.clamp(r * .035f, .08f, .17f), r0 = f.v() == 2 ? s : 0, g = Mth.lerp(p, r0, r); double h = .05; if (f.v() == 1) { arc0 = (float) Math.atan2(d.z, d.x) - s; arc = s * 2; } under = .8f;
				band(x, y + h, z, r0, r, FILL, 0x0a0810, .34f * al, true); band(x, y + h + .004, z, r - w * 2.4f, r + w * 1.4f, FILL, 0x0a0810, .75f * al, true);
				band(x, y + h + .008, z, r0, r, FILL, c, .2f * al, false); if (g > r0 + .05f) { band(x, y + h + .012, z, r0, g, FILL, c, (.5f + .35f * hit) * al, false); band(x, y + h + .016, z, Math.max(r0, g - w * 1.6f), g, FILL, hi, .75f * al, false); }
				under = 1; band(x, y + h + .02, z, r - w, r + w * .5f, FILL, c, al, false); under = 0; band(x, y + h + .024, z, r - w * .4f, r + w * .4f, FILL, hi, (.55f + .45f * hit) * al, false); under = .4f;
				tube(x, y + h, z, r, r, .35f + .55f * p + .25f * hit, 7, Math.round(r * 4) * 2, f.v() == 1 ? 0 : now * .012f, c, (.3f + .25f * p + .2f * hit) * al);
				if (f.v() == 1) { for (int i = 0; i < 2; i++) { float q = arc0 + arc * i; Vec3 k = new Vec3(Mth.cos(q) * r, 0, Mth.sin(q) * r), sd = new Vec3(-Mth.sin(q), 0, Mth.cos(q)); strip(x, y + h + .018, z, k, sd, 0, 1, -w * 1.3f, w * 1.3f, FILL, 0, 0, 0x0a0810, .6f * al, true); under = 1; strip(x, y + h + .02, z, k, sd, 0, 1, -w * .6f, w * .6f, FILL, 0, 0, c, al, false); } arc0 = 0; arc = TAU; }
				if (r0 > .5f) { band(x, y + h + .018, z, r0 - w * 1.4f, r0 + w * 1.4f, FILL, 0x0a0810, .7f * al, true); under = 1; band(x, y + h + .02, z, r0 - w * .7f, r0 + w * .5f, FILL, 0x60ff80, al, false); }
			}
			case SLASH -> {
				float roll = Float.intBitsToFloat(f.data().length > 0 ? f.data()[0] : 0); Vec3 n = d.normalize(), side = basis(n)[0], top = basis(n)[1]; if (Math.abs(n.y) > .98) { side = EX; top = EZ; } Vec3 e2 = side.scale(Mth.cos(roll)).add(top.scale(Mth.sin(roll))), n3 = e2.cross(n); if (n3.y < 0) n3 = n3.scale(-1); x += n3.x * .3; y += n3.y * .3; z += n3.z * .3; n = n.scale(Mth.cos(.36f)).subtract(n3.scale(Mth.sin(.36f)));
				float head = -s / 2 + s * out(p / .45f), tail = -s / 2 + s * ss(.2f, 1, p) * .92f, al = 1 - ss(.55f, 1, p), rr = r * (.92f + .12f * out(p)); under = .6f;
				sweep(x, y, z, n, e2, rr * .28f, rr, tail, head, a, al); under = 0; sweep(x, y, z, n, e2, rr * .55f, rr * .995f, Mth.lerp(.35f, tail, head), head, b, al); sweep(x, y, z, n, e2, rr * .8f, rr * 1.02f, Mth.lerp(.6f, tail, head), head, 0xffffff, al * .9f);
				if (p < .5f) { double cx = x + (n.x * Mth.cos(head) + e2.x * Mth.sin(head)) * rr * .96, cy = y + (n.y * Mth.cos(head) + e2.y * Mth.sin(head)) * rr * .96, cz = z + (n.z * Mth.cos(head) + e2.z * Mth.sin(head)) * rr * .96; bill(1, cx, cy, cz, .4f + r * .16f, now, b, 1 - p * 2); }
				for (int i = 0; i < 7 + r; i++) { float g = -s / 2 + s * rnd(seed, i), born = (g + s / 2) / s * .45f, k = (p - born) * 1.7f; if (k < 0 || k > 1) continue; double o = rr * (.93 + k * .45 * rnd(seed, i + 40)); bill(Vfx.DOT, x + (n.x * Mth.cos(g) + e2.x * Mth.sin(g)) * o, y + (n.y * Mth.cos(g) + e2.y * Mth.sin(g)) * o - k * k * .4, z + (n.z * Mth.cos(g) + e2.z * Mth.sin(g)) * o, .12f * (1 - k), 0, b, 1 - k); }
			}
			case SHOCK -> {
				float q = f.v() == 1 ? p : out(p), rr = r * q, al = f.v() == 1 ? 1 - ss(.85f, 1, p) : 1 - ss(.35f, 1, p), h = s * (f.v() == 1 ? 1 : 1.15f - q * .7f); under = .6f;
				annulus(x, y + .07, z, EX, EZ, rr * (f.v() == 1 ? 1 : .55f) - (f.v() == 1 ? 1.4f : 0), rr, 7, Math.round(r * 2) * 2, seed, a, .7f * al); annulus(x, y + .09, z, EX, EZ, rr - .3f, rr + .2f, 4, Math.round(r * 2) * 2, 0, a, al); tube(x, y + .02, z, rr, rr * 1.03f + .15f, h, 7, Math.round(r * 3) * 2, seed + now * .01f, a, al);
				under = 0; tube(x, y + .02, z, rr * .985f, rr + .1f, h * .55f, 7, Math.round(r * 3) * 2, seed * 2, b, .8f * al);
				if (f.v() == 0 && r > 1.4f) { // destello breve, polvo que se queda atrás y brasas que suben despacio
					plane(0, x, y + .1, z, EX, EZ, r * 1.5f, 0, blend(b, 0xffffff, .5f), .85f * (1 - ss(0, .3f, p))); int n = Mth.clamp((int) ((4 + r * 1.7f) * lod), 3, 16);
					for (int i = 0; i < n; i++) { float g = TAU * (i + rnd(seed, i)) / n, o = r * (.62f + .3f * rnd(seed, i + 30)) * out(p * 1.15f); smoke(x + Mth.cos(g) * o, y + .25 + .7 * p * rnd(seed, i + 60), z + Mth.sin(g) * o, (.3f + r * .09f) * (.6f + .9f * out(p)), g + t * .015f, blend(deep(deep(a)), 0x8a7a68, .6f), .4f * ss(0, .12f, p) * (1 - ss(.3f, 1, p))); }
					under = .4f; embers(x, y + .1, z, (int) (5 + r * 1.6f), r * .85f, .8f + r * .22f, p, .055f + r * .008f, a, b, seed);
				}
			}
			case PILLAR -> {
				float in = out(t / 4), thin = 1 - ss(.45f, 1, p), rr = r * (.25f + .75f * thin) * in, lite = Mth.clamp(r / 1.6f, .3f, 1); fade *= lite * inside(x, y, z, r, s); under = .45f;
				for (int i = 0; i < 3; i++) tube(x, y, z, rr * (1 - i * .22f), rr * (.85f - i * .2f), s * in, 7, 6 + i * 2, now * (.09f + .07f * i) * (i % 2 == 0 ? 1 : -1), i == 2 ? b : a, fade); double[] l = straight(x, y, z, new Vec3(0, s * in, 0), 8);
				ribbon(l, 8, rr * 1.25f, rr * .9f, 4, .2f, -now * .3f, a, a, .8f * fade, 0); under = 0; ribbon(l, 8, rr * .5f, rr * .3f, 4, 0, 0, blend(a, 0xffffff, lite), b, fade, 0); plane(0, x, y + .08, z, EX, EZ, r * 2.6f, 0, a, .8f * fade); bill(1, x, y + .4, z, r * 2.2f * thin, now * .1f, b, fade);
				for (int i = 0; i < 14; i++) { float u = (t * .05f + rnd(seed, i)) % 1, g = rnd(seed, i + 9) * TAU + t * .12f; bill(Vfx.DOT, x + Mth.cos(g) * r * 1.15f, y + u * s * .8f, z + Mth.sin(g) * r * 1.15f, .13f * (1 - u), 0, b, fade); }
			}
			case BEAM -> {
				float k = (1 + .12f * Mth.sin(now * 2.7f)) * (1 - ss(.35f, 1, p)) * Math.min(1, .5f + t / 2); int n = Mth.clamp((int) (d.length() * 1.2), 6, 60); double[] l = straight(x, y, z, d, n); Vec3 u = d.normalize(); Vec3[] q = basis(u); under = .55f;
				ribbon(l, n, r * 2.3f * k, r * 2.3f * k, 4, .16f, -now * .5f, a, a, .55f, .55f); ribbon(l, n, r * k, r * k, 4, .3f, -now * .8f, a, b, 1, 1); under = 0; ribbon(l, n, r * .42f * k, r * .42f * k, 4, 0, 0, 0xffffff, 0xffffff, 1, 1);
				for (int h = 0; h < 2; h++) { int m = Mth.clamp((int) (d.length() * 3), 8, 90); double[] w = new double[m * 3]; for (int i = 0; i < m; i++) { double v = (double) i / (m - 1), g = v * d.length() * 1.1 - now * .7 + h * PI, o = r * 1.5 * (.6 + p); w[i * 3] = x + d.x * v + (q[0].x * Math.cos(g) + q[1].x * Math.sin(g)) * o; w[i * 3 + 1] = y + d.y * v + (q[0].y * Math.cos(g) + q[1].y * Math.sin(g)) * o; w[i * 3 + 2] = z + d.z * v + (q[0].z * Math.cos(g) + q[1].z * Math.sin(g)) * o; } ribbon(w, m, r * .2f, r * .2f, 4, 0, 0, b, b, .8f * (1 - p), .8f * (1 - p)); }
				bill(0, x + d.x, y + d.y, z + d.z, r * 5 * k, 0, a, .9f); bill(1, x + d.x, y + d.y, z + d.z, r * 5.5f * k, now * .4f, b, 1); bill(1, x, y, z, r * 3.4f * k, -now * .3f, b, .9f); plane(2, x + u.x * .3, y + u.y * .3, z + u.z * .3, q[0], q[1], r * (1.5f + 3 * p), 0, b, 1 - p);
				sparks(x + d.x, y + d.y, z + d.z, 10, 1.2f + r * 2, .4f, .8f, p, .08f + r * .06f, Vfx.DOT, a, b, seed);
			}
			case BOLT -> {
				float al = (1 - p) * (((int) t & 1) == 0 ? 1 : .72f); int re = seed + (int) (t / 2) * 31; double len = d.length(); under = .4f; arcs(x, y, z, d, len, re, r, a, al, 1); for (int i = 0; i < 3; i++) { float u = .2f + .6f * rnd(re, i + 7); Vec3 k = d.scale(.28).add((rnd(re, i + 1) - .5) * len * .35, (rnd(re, i + 2) - .5) * len * .35, (rnd(re, i + 3) - .5) * len * .35); arcs(x + d.x * u, y + d.y * u, z + d.z * u, k, k.length(), re + i, r * .5f, a, al * .7f, 0); }
				bill(0, x + d.x, y + d.y, z + d.z, r * 9, 0, a, .8f * al); bill(1, x + d.x, y + d.y, z + d.z, r * 10, now, 0xffffff, al); bill(1, x, y, z, r * 5, now, a, al);
			}
			case PUFF -> { float q = out(p); under = .3f; bill(0, x, y, z, r * (.5f + q * .7f), 0, a, .75f * (1 - p)); if (s > 5) bill(1, x, y, z, r * (.9f + q * .5f), seed, b, 1 - ss(0, .5f, p)); sparks(x, y, z, (int) s, r * 1.25f, .25f, f.v() == Vfx.PETAL ? .3f : .7f, p, .06f + r * .035f, f.v(), a, b, seed); }
			case BLAST -> {
				float q = out(p), hot = 1 - ss(0, .6f, p); under = .5f; int n = Math.max(7, (int) ((12 + r * 3) * lod));
				for (int i = 0; i < n; i++) { float g = rnd(seed, i * 4) * TAU, h = rnd(seed, i * 4 + 1), v = .35f + .65f * rnd(seed, i * 4 + 2), o = r * .72f * v * q; double px = x + Mth.cos(g) * o * Mth.sqrt(1 - h * h * .8f), py = y + h * r * .75f * v * q + p * .6f, pz = z + Mth.sin(g) * o * Mth.sqrt(1 - h * h * .8f); float sz = r * (.28f + .3f * rnd(seed, i * 4 + 3)) * (.5f + q * .7f), rot = g + t * .05f * (h - .5f); smoke(px, py + p * .5, pz, sz * 1.15f, rot, blend(deep(deep(a)), 0x18161c, p * 1.3f), .75f * (1 - ss(.3f, 1, p)) * Math.min(1, t / 3)); bill(6, px, py, pz, sz * (1 - p * .45f), -rot, blend(b, a, p * 2.2f), hot); }
				under = 0; bill(0, x, y + .3, z, r * 2.1f * (.6f + q * .4f), 0, a, hot * .7f); bill(0, x, y + .3, z, r * .8f, 0, 0xffffff, 1 - ss(0, .22f, p)); bill(1, x, y + .3, z, r * 2.6f * (.5f + q), seed, b, 1 - ss(0, .45f, p));
				for (int i = 0; i < 9; i++) { float g = rnd(seed, i + 70) * TAU, h = rnd(seed, i + 80) * 1.2f - .1f; Vec3 k = new Vec3(Math.cos(g), h, Math.sin(g)).normalize().scale(r * (1 + .7 * q)); double[] l = {x, y + .2, z, x + k.x, y + .2 + k.y, z + k.z}; ribbon(l, 2, r * .22f * hot, 0, 4, 0, 0, b, a, .7f * hot, 0); }
				sparks(x, y + .2, z, 16 + (int) (r * 3), r * 1.7f, .5f, 1, p, .07f + r * .03f, Vfx.DOT, a, b, seed + 5);
				under = .4f; Vec3 face = new Vec3(right.x, right.y, right.z), top = new Vec3(up.x, up.y, up.z); float wr = r * (.35f + 1.1f * out(p * 1.2f)); annulus(x, y + .3, z, face, top, wr - r * .16f * hot, wr, FILL, 0, 0, b, .55f * hot * hot * near(x, y, z, wr)); embers(x, y + .1, z, 6 + (int) (r * 2), r * .8f, r * 1.1f, p, .05f + r * .012f, a, b, seed + 9);
			}
			case METEOR -> {
				float q = p * p * .55f + p * .45f; double px = x + d.x * q, py = y + d.y * q, pz = z + d.z * q; Vec3 u = d.normalize(); int n = 14; double[] l = new double[n * 3]; double tail = Math.min(d.length() * q, r * 7); for (int i = 0; i < n; i++) { double k = tail * i / (n - 1); l[i * 3] = px - u.x * k; l[i * 3 + 1] = py - u.y * k; l[i * 3 + 2] = pz - u.z * k; } float in = Math.min(1, t / 4); under = .55f;
				ribbon(l, n, r * 1.5f * in, r * .1f, 4, .12f, now * .25f, a, a, .85f, 0); ribbon(l, n, r * .8f * in, 0, 4, .2f, now * .4f, b, a, 1, 0);
				for (int i = 0; i < 16; i++) { float k = (t * .07f + rnd(seed, i)) % 1; double o = tail * k; float w = r * (.5f - .25f * k); double jx = (rnd(seed, i + 20) - .5) * r * (1 + k), jy = (rnd(seed, i + 40) - .5) * r * (1 + k), jz = (rnd(seed, i + 60) - .5) * r * (1 + k); if (f.v() == 0) smoke(px - u.x * o + jx, py - u.y * o + jy, pz - u.z * o + jz, w * 1.5f, i + t * .05f, 0x241c1c, .5f * (1 - k)); bill(f.v() == 0 || f.v() == 2 ? 6 : Vfx.DOT, px - u.x * o + jx, py - u.y * o + jy, pz - u.z * o + jz, f.v() == 0 || f.v() == 2 ? w : w * .4f, i + t * .1f, blend(b, a, k * 1.5f), 1 - k); }
				bill(0, px, py, pz, r * 2.7f * in, 0, a, .9f); if (f.v() == 2) { for (int i = 0; i < 3; i++) { bill(17, px, py, pz, r * (1.7f + i * .22f) * in, now * (.05f + i * .03f) * (i % 2 == 0 ? 1 : -1), i == 1 ? b : a, .8f); bill(6, px, py, pz, r * (1.15f - i * .1f) * in, now * .08f + i * 2, b, 1); } } else if (f.v() == 0) for (int i = 0; i < 4; i++) bill(6, px, py, pz, r * 1.1f * in, now * .14f * (i % 2 == 0 ? 1 : -1) + i * 1.7f, i < 2 ? a : b, 1);
				under = 0; bill(0, px, py, pz, r * (f.v() == 2 ? 1.25f : .9f) * in, 0, 0xffffff, .95f); bill(1, px, py, pz, r * (f.v() == 1 ? 3.2f : 2.4f) * in, now * .2f, b, .9f);
			}
			case HOLE -> {
				float in = out(t / 9) * (1 - ss(.9f, 1, p)), beat = 1 + .05f * Mth.sin(now * .9f), rr = r * in * beat; Vec3 tilt = new Vec3(.28, 1, .12).normalize(); Vec3[] q = basis(tilt); under = .5f;
				for (int i = 0; i < 3; i++) plane(12, x, y, z, q[0], q[1], rr * (1.15f - i * .24f), -now * (.13f + i * .09f), i == 1 ? b : a, .95f * in); for (int i = 0; i < 26; i++) { float k = 1 - (t * .045f + rnd(seed, i)) % 1, g = rnd(seed, i + 30) * TAU + (1 - k) * 5, h = (rnd(seed, i + 60) - .5f) * 2; double o = rr * 1.5f * k + .2, ox = Math.cos(g) * o, oy = h * rr * k * .8, oz = Math.sin(g) * o, g2 = g - .28, o2 = o * 1.13; double[] l = {x + Math.cos(g2) * o2, y + oy * 1.13, z + Math.sin(g2) * o2, x + ox, y + oy, z + oz}; ribbon(l, 2, 0, .05f + r * .012f, 4, 0, 0, a, b, 0, in * (1 - k * .5f)); }
				bill(0, x, y, z, rr * .95f, 0, a, .8f * in); float c = rr * .3f; for (int i = 0; i < 3; i++) { ink(0, x, y, z, c * 2.1f, 0x05020a, in); ink(Vfx.DOT, x, y, z, c * 2.6f, 0x000000, in); } under = 0; bill(2, x, y, z, c * 1.5f, now * .1f, b, in); bill(2, x, y, z, c * 1.62f, 0, 0xffffff, .6f * in);
				if (p > .86f) bill(1, x, y, z, r * 2.5f * ss(.86f, .95f, p), now, 0xffffff, 1 - ss(.93f, 1, p));
			}
			case TORNADO -> {
				float in = Math.min(1, t / 6) * fade; double px = x + d.x * p, pz = z + d.z * p, py = y + d.y * p; under = .5f; int n = 9;
				for (int i = 0; i < n; i++) { float h = (float) i / n, w = r * (.22f + .78f * h * h + .1f * Mth.sin(now * .3f + i)), sw = Mth.sin(now * .22f + h * 3) * r * .22f * h, cw = Mth.cos(now * .19f + h * 3) * r * .22f * h, w2 = r * (.22f + .78f * (h + 1f / n) * (h + 1f / n) + .1f * Mth.sin(now * .3f + i + 1)); tube(px + sw, py + h * s, pz + cw, w, w2 * 1.05f, s / n * 1.7f, i % 2 == 0 ? 7 : 4, 6, now * (.55f - h * .28f) + i, i % 3 == 1 ? b : a, in * (.8f - h * .35f)); }
				for (int i = 0; i < 24; i++) { float k = (t * .03f + rnd(seed, i)) % 1, g = now * .5f + i * 2.4f, w = r * (.3f + k * k); bill(i % 3 == 0 ? Vfx.PETAL : Vfx.DOT, px + Mth.cos(g) * w, py + k * s, pz + Mth.sin(g) * w, .1f + .06f * r * rnd(seed, i + 5), g, b, in); } plane(12, px, py + .08, pz, EX, EZ, r * 1.1f, -now * .4f, a, .8f * in);
			}
			case SPIKES -> {
				float g = back(t / 4) * (1 - ss(.8f, 1, p)); int n = f.v(); under = 1; for (int i = 0; i < n; i++) { float an = i * 2.39996f + seed, o = r * Mth.sqrt((i + .3f) / n), h = s * (.55f + .45f * rnd(seed, i)) * (1 - .45f * o / Math.max(.01f, r)) * back(Mth.clamp((t - o * .5f) / 4, 0, 1)) * (1 - ss(.8f, 1, p)), w = .16f + h * .17f; double bx = x + Mth.cos(an) * o, bz = z + Mth.sin(an) * o; Vec3 ax = new Vec3(Mth.cos(an) * o / Math.max(.4, r) * .45 + d.x * .5 + (rnd(seed, i + 20) - .5) * .3, 1, Mth.sin(an) * o / Math.max(.4, r) * .45 + d.z * .5 + (rnd(seed, i + 40) - .5) * .3).normalize().scale(h);
					for (int k = 0; k < 4; k++) { float q0 = k * PI / 2 + i, q1 = q0 + PI / 2, sh = k == 0 ? 1 : k == 1 ? .72f : k == 2 ? .5f : .82f; int c = blend(0, blend(a, b, .25f + .3f * rnd(seed, i + 77)), sh), base = blend(0, a, sh * .62f); float[] q = {q0, q1}; for (int e4 = 0; e4 < 4; e4++) { boolean tip = e4 < 2; double vx = tip ? bx + ax.x : bx + Mth.cos(q[e4 - 2 & 1]) * w, vy = tip ? y + ax.y : y - .1, vz = tip ? bz + ax.z : bz + Mth.sin(q[e4 - 2 & 1]) * w; float uu = tip ? .5f : e4 == 2 ? .06f : .94f; mix.put(vx, vy, vz, u(9, uu), w(9, tip ? .02f : .97f), argb(tip ? c : base, .96f)); add.put(vx, vy, vz, u(9, uu), w(9, tip ? .02f : .97f), argb(tip ? b : a, tip ? .3f : .05f)); } } }
				under = .3f; plane(0, x, y + .06, z, EX, EZ, r * 1.7f, 0, a, .8f * g); sparks(x, y + .3, z, n * 2, r * 1.2f + .5f, .9f, 1.1f, Math.min(1, t / 16), .09f, Vfx.SHARD, a, b, seed);
			}
			case CRESCENT -> {
				Vec3 n = d.normalize(), sd = basis(n)[0], tp = basis(n)[1], e2 = sd.scale(Mth.cos(s)).add(tp.scale(Mth.sin(s))), n3 = e2.cross(n); if (n3.y < 0) n3 = n3.scale(-1); x += n3.x * .5; y += n3.y * .5; z += n3.z * .5; n = n.scale(Mth.cos(.5f)).subtract(n3.scale(Mth.sin(.5f))); float al = Math.min(1, t / 2) * (1 - ss(.7f, 1, p)), rr = r * (.6f + .4f * out(p * 2)); for (int i = 3; i >= 0; i--) { float q = Math.max(0, p - i * .045f); double px = x + d.x * q - n.x * rr * .55, py = y + d.y * q - n.y * rr * .55, pz = z + d.z * q - n.z * rr * .55; float k = al * (1 - i * .24f); under = i == 0 ? .7f : 0; moon(px, py, pz, n, e2, rr, i == 0 ? a : blend(a, b, .2f), k * (i == 0 ? 1 : .5f), 1); if (i == 0) { under = 0; moon(px, py, pz, n, e2, rr * .995f, b, k, .5f); moon(px, py, pz, n, e2, rr * 1.005f, 0xffffff, k, .22f); } }
				sparks(x + d.x * p, y + d.y * p, z + d.z * p, 10, r * .9f, .1f, .2f, (t * .12f) % 1, .1f, Vfx.DOT, a, b, seed + (int) (t * .12f));
			}
			case WALL -> {
				Vec3 n = d.normalize(), sd = basis(n)[0]; float al = Math.min(1, t / 3) * (1 - ss(.75f, 1, p)), h = s * back(t / 5) * (1 - .5f * ss(.7f, 1, p)); boolean sea = f.v() == Vfx.FOAM; int m = 14;
				for (int layer = 0; layer < (sea ? 3 : 4); layer++) { double q = Math.max(0, p - layer * (sea ? .035 : .06)); under = sea ? .85f : .5f; for (int i = 0; i < m; i++) for (int e4 = 0; e4 < 4; e4++) { int k = e4 == 0 || e4 == 3 ? i : i + 1; float u = (float) k / m * 2 - 1, bend = (1 - u * u), hh = h * (.45f + .55f * Mth.sqrt(Math.max(0, bend))) * (1 - layer * .16f) * (1 + .1f * Mth.sin(now * .5f + u * 7 + layer * 2)); boolean topv = e4 >= 2; double lean = (topv ? sea ? .75 : .15 : 0) * h * .5 + bend * r * .22; vert(x + d.x * q + sd.x * u * r + n.x * lean, y + d.y * q + (topv ? hh : -.1), z + d.z * q + sd.z * u * r + n.z * lean, f.v(), saw((u + 1) * r * .28f + layer * .37f + (sea ? now * .02f : now * .06f)), topv ? 0 : 1, layer == 0 ? a : layer == 1 ? b : a, al * (layer == 0 ? .95f : .6f)); } }
				for (int i = 0; i < 20; i++) { float k = (t * .06f + rnd(seed, i)) % 1, u = rnd(seed, i + 30) * 2 - 1; double q = Math.max(0, p - k * .12); bill(sea ? Vfx.DOT : 6, x + d.x * q + sd.x * u * r, y + d.y * q + h * (.5 + k * .9), z + d.z * q + sd.z * u * r, (sea ? .12f : .45f) * (1 - k), i + t * .1f, b, al * (1 - k)); }
			}
			case GHOST -> ghost(mc, ps, out, e, t, p, x, y, z);
			case DEBRIS -> {
				if (e.items == null) { e.items = new ItemStackRenderState[f.data().length]; for (int i = 0; i < e.items.length; i++) e.items[i] = item(mc, new ItemStack(Block.stateById(f.data()[i]).getBlock())); } float q = t * .05f;
				for (int i = 0; i < e.items.length; i++) { if (e.items[i].isEmpty()) continue; float g = rnd(seed, i) * TAU, v = r * (2 + 5 * rnd(seed, i + 30)), w = r * (5 + 6 * rnd(seed, i + 60)); double hy = Math.max(-1.2, w * q - 11 * q * q), px = x + Mth.cos(g) * v * Math.min(q, w / 11 + .25), pz = z + Mth.sin(g) * v * Math.min(q, w / 11 + .25); float sc = (.5f + .5f * rnd(seed, i + 90)) * (1 - ss(.75f, 1, p)); if (sc <= .02f) continue; ps.pushPose(); ps.translate(px, y + hy, pz); ps.rotateDegrees(Axis.YP, t * 14 * (rnd(seed, i + 7) - .5f) * 2 + g * 57); ps.rotateDegrees(Axis.XP, t * 17 * rnd(seed, i + 8)); ps.scale(sc, sc, sc); e.items[i].submit(ps, out, light(mc, f.x(), f.y() + 1, f.z()), OverlayTexture.NO_OVERLAY, 0); ps.popPose(); }
				for (int i = 0; i < 14; i++) { float g = rnd(seed, i + 200) * TAU, o = r * 2.2f * out(p * 1.4f) * (.4f + rnd(seed, i + 220)); smoke(x + Mth.cos(g) * o, y + .3 + p * 1.3 * rnd(seed, i + 240), z + Mth.sin(g) * o, .7f + 1.1f * out(p), g + t * .02f, 0x8a7a68, .34f * (1 - ss(.1f, .9f, p))); }
			}
			case AURA -> {
				float in = Math.min(1, t / 5) * fade * inside(x, y, z, r, s); under = .45f; for (int h = 0; h < 3; h++) { int m = 22; double[] l = new double[m * 3]; for (int i = 0; i < m; i++) { float v = (float) i / (m - 1), g = v * 4.2f + now * .28f + h * TAU / 3, o = r * (1.05f - .35f * v); l[i * 3] = x + Mth.cos(g) * o; l[i * 3 + 1] = y + v * s; l[i * 3 + 2] = z + Mth.sin(g) * o; } ribbon(l, m, .16f, .03f, 4, .3f, now * .2f, a, b, in, 0); }
				tube(x, y + .02, z, r, r * .8f, s * .7f, 7, 8, now * .05f, a, .5f * in); plane(2, x, y + .06, z, EX, EZ, r * 1.35f, 0, a, .8f * in); for (int i = 0; i < 9; i++) { float k = (t * .045f + rnd(seed, i)) % 1, g = rnd(seed, i + 9) * TAU; bill(1, x + Mth.cos(g) * r, y + k * s * 1.15, z + Mth.sin(g) * r, .2f * (1 - k), g, b, in * (1 - k)); }
			}
			case CHAIN -> { float q = out(t / 4) * (1 - ss(.7f, 1, p)); Vec3 k = d.scale(q); int n = Mth.clamp((int) k.length() * 2, 2, 60); under = 1; ribbon(straight(x, y, z, k, n), n, r, r, 10, .9f, 0, a, a, 1, 1); under = .2f; ribbon(straight(x, y, z, k, n), n, r * 1.3f, r * 1.3f, 4, .5f, -now * .4f, b, b, .45f, .45f); bill(1, x + k.x, y + k.y, z + k.z, r * 4, now * .3f, b, 1 - p); }
			case DOME -> {
				float in = back(t / 7), al = Math.min(1, t / 4) * fade; under = .35f; int m = 8, n = 28; float rr = r * in; for (int i = 0; i < m; i++) { float q0 = i * PI / 2 / m, q1 = (i + 1) * PI / 2 / m, y0 = Mth.sin(q0) * rr, y1 = Mth.sin(q1) * rr, w0 = Mth.cos(q0) * rr, w1 = Mth.cos(q1) * rr, wave = .35f + .65f * (float) Math.pow(.5f + .5f * Mth.sin(now * .25f - i * .9f), 3); for (int j = 0; j < n; j++) { float g0 = TAU * j / n + now * .01f, g1 = TAU * (j + 1) / n + now * .01f, u0 = saw(j * .25f), u1 = saw((j + 1) * .25f), v0 = saw(i * .25f), v1 = saw((i + 1) * .25f), k = al * wave * (.8f - .5f * i / m); vert(x + Mth.cos(g0) * w0, y + y0, z + Mth.sin(g0) * w0, 15, u0, v0, a, k); vert(x + Mth.cos(g1) * w0, y + y0, z + Mth.sin(g1) * w0, 15, u1, v0, a, k); vert(x + Mth.cos(g1) * w1, y + y1, z + Mth.sin(g1) * w1, 15, u1, v1, a, k); vert(x + Mth.cos(g0) * w1, y + y1, z + Mth.sin(g0) * w1, 15, u0, v1, a, k); } }
				annulus(x, y + .06, z, EX, EZ, rr - .22f, rr + .18f, 4, 24, 0, b, al); tube(x, y, z, rr, rr, .9f, 7, 24, now * .03f, b, .7f * al);
			}
			case CHARGE -> { float g = out(p); under = .3f; for (int i = 0; i < 22; i++) { float k = 1 - (t * .11f + rnd(seed, i)) % 1, q = rnd(seed, i + 30) * TAU, h = rnd(seed, i + 60) * 2 - 1, w = Mth.sqrt(1 - h * h); double o = r * 2.4 * k, o2 = o + .5 + r * .25; double[] l = {x + Mth.cos(q) * w * o2, y + h * o2, z + Mth.sin(q) * w * o2, x + Mth.cos(q) * w * o, y + h * o, z + Mth.sin(q) * w * o}; ribbon(l, 2, 0, .05f + r * .03f, 4, 0, 0, a, b, 0, 1 - k * .6f); } bill(0, x, y, z, r * (.4f + g * 1.4f), 0, a, .9f); bill(1, x, y, z, r * (.4f + g * 1.9f), now * .3f, b, 1); under = 0; bill(0, x, y, z, r * g * .6f, 0, 0xffffff, 1); bill(2, x, y, z, r * 2.2f * (1 - p) + .1f, 0, b, p); }
			case ORBIT -> { int n = f.data().length; float in = Math.min(1, t / 8) * (1 - ss(.94f, 1, p)); for (int i = 0; i < n; i++) { float w = (t / 2 * (.1f + i * .02f)) * 1.6f + i * 6.283f / n, o = r * (.7f + .12f * i) * in; int c = f.data()[i]; int m = 12; double[] l = new double[m * 3]; for (int j = 0; j < m; j++) { float g = w - j * .1f; l[j * 3] = x + Mth.cos(g) * o; l[j * 3 + 1] = y + 1 + Mth.sin(t * .05f + i) * .3f; l[j * 3 + 2] = z + Mth.sin(g) * o; } under = .4f; ribbon(l, m, .3f, 0, 4, .4f, now * .2f, c, c, .9f, 0); bill(0, l[0], l[1], l[2], .85f * in, 0, c, 1); bill(6, l[0], l[1], l[2], .42f * in, now * .1f + i, blend(c, 0xffffff, .3f), 1); under = 0; bill(0, l[0], l[1], l[2], .32f * in, 0, 0xffffff, 1); if (i % 2 == 0) plane(2, l[0], l[1], l[2], EX, new Vec3(0, .4, .9), .62f * in, 0, c, .9f); } }
			case CRACK -> { float al = Math.min(1, t / 2) * fade, g = out(t / 5); under = 1.4f; mixplane(8, x, y + .045, z, r * g * 1.04f, seed, 0x0a0608, al); under = .5f; plane(8, x, y + .055, z, EX, EZ, r * g, seed, a, al * (1 - p * .6f)); under = 0; plane(8, x, y + .06, z, EX, EZ, r * g * .8f, seed, b, .8f * al * (1 - ss(0, .6f, p))); plane(0, x, y + .07, z, EX, EZ, r * 1.1f, 0, a, .6f * al * (1 - p)); }
			case NUMBER -> {
				float k = r * .27f * (t < 5 ? 1 + .9f * Mth.sin(t / 5 * PI) : 1) * (1 - ss(.75f, 1, p) * .5f), al = 1 - ss(.65f, 1, p), yy = out(p) * .9f; int dm = f.data()[0]; String txt = dm >= 100 || dm % 10 == 0 ? "" + Math.round(dm / 10f) : dm / 10 + "." + dm % 10; double step = k * 1.25, at = -(txt.length() - 1) * step / 2;
				for (int i = 0; i < txt.length(); i++, at += step) { int cell = txt.charAt(i) == '.' ? 42 : 32 + txt.charAt(i) - '0'; double px = x + right.x * at + up.x * yy, py = y + right.y * at + up.y * yy, pz = z + right.z * at + up.z * yy; float o = k * .09f; for (int q = 0; q < 8; q++) { float g = q * PI / 4; ink(cell, px + (right.x * Mth.cos(g) + up.x * Mth.sin(g)) * o, py + (right.y * Mth.cos(g) + up.y * Mth.sin(g)) * o, pz + (right.z * Mth.cos(g) + up.z * Mth.sin(g)) * o, k, 0x140a10, al); } }
				at = -(txt.length() - 1) * step / 2; for (int i = 0; i < txt.length(); i++, at += step) ink(txt.charAt(i) == '.' ? 42 : 32 + txt.charAt(i) - '0', x + right.x * at + up.x * yy, y + right.y * at + up.y * yy, z + right.z * at + up.z * yy, k, blend(0xffffff, blend(a, 0xffffff, .25f), t / 7), al);
			}
			case BROKEN -> { // postura rota: esquirlas que saltan y estrellas que giran sobre la cabeza
				if (e.on instanceof PotzMob m) s = tall(m); float in = back(t / 7), al = Math.min(1, t / 3) * (1 - ss(.78f, 1, p)), o = r * .8f + .3f, sz = .17f + r * .13f; int gold = blend(a, 0xffe27a, .55f), hi = blend(gold, 0xffffff, .55f); double hy = y + s + .4 + r * .15 + .06 * Mth.sin(now * .12f); under = .5f;
				if (t < 16) { float q = t / 16; sparks(x, y + s * .7, z, 14, .9f + r * 1.5f, .45f, .9f, q, .1f + r * .06f, Vfx.SHARD, a, b, seed); under = .3f; bill(0, x, y + s * .7, z, r * 1.8f + .8f, 0, b, .8f * (1 - ss(0, .45f, q))); bill(2, x, y + s * .7, z, (r * 1.6f + .8f) * out(q), 0, hi, .9f * (1 - ss(.2f, 1, q))); under = .5f; }
				Vec3 tilt = new Vec3(.16 * Mth.sin(now * .05f), 1, .16 * Mth.cos(now * .05f)).normalize(); Vec3[] q2 = basis(tilt); annulus(x, hy, z, q2[0], q2[1], o * in - .05f, o * in + .05f, 4, 8, now * .05f, gold, .45f * al);
				for (int i = 0; i < 4; i++) { float g = now * .13f + i * PI / 2, flip = .35f + .65f * Math.abs(Mth.cos(now * .11f + i * 1.3f)); int m = 8; double[] l = new double[m * 3]; for (int j = 0; j < m; j++) { float g2 = g - j * .11f; l[j * 3] = x + (q2[0].x * Mth.cos(g2) + q2[1].x * Mth.sin(g2)) * o * in; l[j * 3 + 1] = hy + (q2[0].y * Mth.cos(g2) + q2[1].y * Mth.sin(g2)) * o * in; l[j * 3 + 2] = z + (q2[0].z * Mth.cos(g2) + q2[1].z * Mth.sin(g2)) * o * in; } ribbon(l, m, sz * .4f, 0, 4, 0, 0, gold, a, .6f * al, 0);
					inkOnly = true; bill(STAR, l[0], l[1], l[2], sz * 1.3f * flip, sz * 1.3f, 0, 0x1a1008, .75f * al); inkOnly = false; under = 1; bill(STAR, l[0], l[1], l[2], sz * flip, sz, 0, gold, al); under = 0; bill(STAR, l[0], l[1], l[2], sz * .55f * flip, sz * .55f, 0, hi, .8f * al); under = .5f; }
				for (int i = 0; i < 7; i++) { float g = -now * .07f + i * TAU / 7, k = .35f + .3f * rnd(seed, i + 11); bill(Vfx.SHARD, x + Mth.cos(g) * o * 1.35f * in, hy - .12 + .14 * Mth.sin(now * .1f + i * 2), z + Mth.sin(g) * o * 1.35f * in, sz * k, now * .09f + i, a, .8f * al); }
			}
			case SHAKE, POSE -> { }
		}
	}
	/** Punto de la entidad cuando nació el efecto, para seguirla sin perder el desfase. */
	private static final Map<Live, Vec3> ANCHOR = new java.util.WeakHashMap<>();
	private static Vec3 anchor(Live e, Vec3 q) { return ANCHOR.computeIfAbsent(e, k -> q); }

	private static void ink(int cell, double x, double y, double z, float size, int rgb, float a) { for (int i = 0; i < 4; i++) { float p = i == 0 || i == 3 ? -1 : 1, q = i < 2 ? -1 : 1; mix.put(x + (right.x * p + up.x * q) * size, y + (right.y * p + up.y * q) * size, z + (right.z * p + up.z * q) * size, u(cell, (p + 1) / 2), w(cell, (1 - q) / 2), argb(rgb, a)); } }
	private static void mixplane(int cell, double x, double y, double z, float size, float rot, int rgb, float a) { float c = Mth.cos(rot) * size, s = Mth.sin(rot) * size; for (int i = 0; i < 4; i++) { float p = i == 0 || i == 3 ? -1 : 1, q = i < 2 ? -1 : 1; mix.put(x + p * c - q * s, y, z + p * s + q * c, u(cell, (p + 1) / 2), w(cell, (1 - q) / 2), argb(rgb, a)); } }
	private static void arcs(double x, double y, double z, Vec3 d, double len, int seed, float w, int c, float a, int core) {
		int n = Mth.clamp((int) (len * 1.6), 5, 48); double[] p = straight(x, y, z, d, n); Vec3[] q = basis(d.normalize()); double jit = Math.min(1.1, .16 + len * .045), wx = 0, wy = 0; for (int i = 1; i + 1 < n; i++) { float k = Mth.sin(PI * i / (n - 1)); wx = wx * .55 + (rnd(seed, i * 2) - .5) * 1.5 * jit; wy = wy * .55 + (rnd(seed, i * 2 + 1) - .5) * 1.5 * jit; for (int j = 0; j < 3; j++) p[i * 3 + j] += ((j == 0 ? q[0].x : j == 1 ? q[0].y : q[0].z) * wx + (j == 0 ? q[1].x : j == 1 ? q[1].y : q[1].z) * wy) * Math.min(1, k * 2); }
		ribbon(p, n, w * 3.4f, w * 3.4f, 4, .3f, 0, c, c, .5f * a, .5f * a); ribbon(p, n, w * 1.3f, w * 1.1f, 4, 0, 0, c, c, a, a); if (core == 1) { float o = under; under = 0; ribbon(p, n, w * .6f, w * .5f, 4, 0, 0, 0xffffff, 0xffffff, a, a); under = o; }
	}
	private static void moon(double x, double y, double z, Vec3 n, Vec3 e2, float r, int rgb, float a, float thick) {
		if (a <= .004f) return; int m = 22; float half = 1.25f; for (int i = 0; i < m; i++) for (int k = 0; k < 4; k++) { int j = k == 0 || k == 3 ? i : i + 1; float g = -half + 2 * half * j / m, in = r * (1 - .52f * thick * Mth.cos(g / half * PI / 2)); boolean outer = k == 1 || k == 2; spoke2(x, y, z, n, e2, k == 0 || k == 1 ? -half + 2 * half * i / m : -half + 2 * half * (i + 1) / m, r, thick, half, outer, rgb, a); }
	}
	private static void spoke2(double x, double y, double z, Vec3 e1, Vec3 e2, float g, float r, float thick, float half, boolean outer, int rgb, float a) { float k = Mth.cos(g / half * PI / 2), q = outer ? r : r * (1 - .52f * thick * k); spoke(x, y, z, e1, e2, g, q, 3, .82f, outer ? 0 : 1, rgb, a * Math.min(1, k * 2.2f + .05f)); }

	private static int light(Minecraft mc, double x, double y, double z) { var b = net.minecraft.core.BlockPos.containing(x, y, z); return Math.max(mc.level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, b), 4) << 4 | mc.level.getBrightness(net.minecraft.world.level.LightLayer.SKY, b) << 20; }
	private static ItemStackRenderState item(Minecraft mc, ItemStack s) { ItemStackRenderState o = new ItemStackRenderState(); mc.getItemModelResolver().updateForTopItem(o, s, ItemDisplayContext.FIXED, mc.level, null, 0); return o; }

	/** Arma espectral gigante. En el sprite la hoja apunta arriba a la derecha: se gira 45 grados para que el eje Y sea el filo. */
	private static void ghost(Minecraft mc, PoseStack ps, SubmitNodeCollector out, Live e, float t, float p, double x, double y, double z) {
		Vfx f = e.f; if (e.items == null) e.items = new ItemStackRenderState[] {item(mc, new ItemStack(BuiltInRegistries.ITEM.byId(f.data()[0])))}; int copies = Math.max(1, f.data()[1]); Vec3 d = f.d().lengthSqr() < 1e-6 ? EZ : f.d().normalize(), flat = new Vec3(d.x, 0, d.z).lengthSqr() < 1e-6 ? EZ : new Vec3(d.x, 0, d.z).normalize(), side = flat.cross(EY); float size = f.r(), reach = f.s(), end = 1 - ss(.82f, 1, p); int a = f.a(), b = f.b();
		if (f.e() >= 0) { Entity on = mc.level.getEntity(f.e()); if (on != null) { Vec3 q = on.getPosition(partial).subtract(on.position()); Vec3 w = on.getPosition(partial); if (f.v() == Vfx.SPIN || f.v() == Vfx.HOVER || f.v() == Vfx.CROWN) { x = w.x - (f.x() - x); z = w.z - (f.z() - z); y += w.y - (e.items.length > 0 ? base(e, w.y) : w.y); } } }
		if (f.v() == Vfx.SLAM && x * x + z * z < 2.6) { x += side.x * 1.1; y -= .35; z += side.z * 1.1; } // en primera persona, el mango no tapa la vista
		for (int i = 0; i < copies; i++) {
			Vec3 blade, normal; double px = x, py = y, pz = z; float k = size * end; under = .45f;
			switch (f.v()) {
				case Vfx.SLAM -> { float up = out(t / (f.life() * .22f)), hit = ss(.24f, .4f, p), g = Mth.lerp(up, .6f, 2.15f) - hit * 2.05f; hit = hit * hit; blade = flat.scale(Mth.cos(g)).add(0, Mth.sin(g), 0); normal = side; k *= up; if (p > .24f) { float al = 1 - ss(.42f, .72f, p); sweep(x, y, z, flat, EY, size * .35f, size * 1.02f, 2.1f, g, a, al); under = 0; sweep(x, y, z, flat, EY, size * .7f, size * 1.03f, Mth.lerp(.5f, 2.1f, g), g, b, al); } }
				case Vfx.DROP -> { float q = Mth.clamp(p / .4f, 0, 1); q *= q; blade = new Vec3(0, -1, 0); normal = side; if (copies > 1) { float g = TAU * i / copies; px += Mth.cos(g) * reach; pz += Mth.sin(g) * reach; } py = y + (1 - q) * 16 + size * .86; double[] l = {px, py + 6 * (1 - ss(.4f, .6f, p)), pz, px, py, pz}; ribbon(l, 2, 0, size * .28f, 4, 0, 0, a, b, 0, .9f * (1 - ss(.4f, .65f, p))); }
				case Vfx.THRUST -> { float q = out(p / .55f); blade = d; normal = d.cross(EY).lengthSqr() < 1e-4 ? EX : d.cross(EY).normalize(); double o = -size * .3 + reach * q; px += d.x * o; py += d.y * o; pz += d.z * o; double[] l = {x, y, z, px + d.x * size * .8, py + d.y * size * .8, pz + d.z * size * .8}; ribbon(l, 2, 0, size * .3f, 4, .2f, -now * .6f, a, b, 0, .9f * end); }
				case Vfx.SPIN -> { float g = -t * reach + TAU * i / copies; blade = new Vec3(Mth.cos(g), 0, Mth.sin(g)); normal = EY; k *= Math.min(1, t / 4); px += blade.x * size * .15; pz += blade.z * size * .15; sweep(x, y, z, EX, EZ, size * .4f, size * 1.18f, g + Math.min(t * reach, 1.9f), g, a, end); under = 0; sweep(x, y, z, EX, EZ, size * .8f, size * 1.2f, g + Math.min(t * reach, 1.1f), g, b, end); }
				case Vfx.DISC -> { float g = -t * 1.1f; double o = Math.sin(p * PI) * reach; px += d.x * o; pz += d.z * o; py += d.y * o; blade = new Vec3(Mth.cos(g), 0, Mth.sin(g)); normal = EY; sweep(px, py, pz, EX, EZ, size * .15f, size * .62f, g + 2.4f, g, a, end); sweep(px, py, pz, EX, EZ, size * .15f, size * .62f, g + PI + 2.4f, g + PI, a, end); under = 0; sweep(px, py, pz, EX, EZ, size * .4f, size * .64f, g + 1.4f, g, b, end); px -= blade.x * size * .5; pz -= blade.z * size * .5; }
				case Vfx.CROWN -> { float g = now * .09f + TAU * i / copies, q = back(t / 9), dive = ss(.6f, .78f, p); blade = new Vec3(Mth.cos(g) * dive, -1 + dive * .7, Mth.sin(g) * dive).normalize(); normal = new Vec3(-Mth.sin(g), 0, Mth.cos(g)); double o = reach * q + dive * reach * 1.6; px += Mth.cos(g) * o; pz += Mth.sin(g) * o; py += 1.6 + size * .8 - dive * 1.2; bill(0, px, py - size * .4, pz, size * .7f, 0, a, .5f * end); }
				default -> { float g = now * .12f; blade = EY; normal = new Vec3(Mth.cos(g), 0, Mth.sin(g)); k *= back(t / 7); py += Mth.sin(now * .15f) * .08; bill(0, px, py + size * .5, pz, size * 1.1f, 0, a, .8f * end); bill(1, px, py + size * .5, pz, size * 1.5f, now * .06f, b, .9f * end); }
			}
			if (k < .03f) continue; Vec3 cx = blade.cross(normal).normalize(); Matrix3f m = new Matrix3f((float) cx.x, (float) cx.y, (float) cx.z, (float) blade.x, (float) blade.y, (float) blade.z, (float) normal.x, (float) normal.y, (float) normal.z); double h = size * .5;
			bill(0, px + blade.x * size * .7, py + blade.y * size * .7, pz + blade.z * size * .7, size * .55f, 0, a, .65f * end);
			ps.pushPose(); ps.translate(px + blade.x * h, py + blade.y * h, pz + blade.z * h); ps.rotate(new Quaternionf().setFromNormalized(m)); ps.rotateDegrees(Axis.YP, 180); ps.rotateDegrees(Axis.ZP, -45); float sc = k / 1.3f; ps.scale(sc, sc, sc); e.items[0].submit(ps, out, FULL, OverlayTexture.NO_OVERLAY, 0); ps.popPose();
		}
	}
	private static final Map<Live, Double> BASE = new java.util.WeakHashMap<>();
	private static double base(Live e, double y) { return BASE.computeIfAbsent(e, k -> y); }

	// ---------------------------------------------------------------- cámara y posturas (los usan los mixins)
	/** Sacudida actual en grados {giro, cabeceo}: sube en un par de ticks, se amortigua sola y nunca pasa de SHAKE_MAX; respeta el ajuste de inclinación por daño. */
	public static float[] shake(float partial) {
		float k = Mth.lerp(partial, ampOld, amp); if (k < .004f) return null; float m = k * Minecraft.getInstance().options.damageTiltStrength().get().floatValue(), t = clock + partial; return new float[] {(.7f * Mth.sin(t * 1.7f) + .3f * Mth.sin(t * 2.9f + 1)) * m * .8f, (.7f * Mth.sin(t * 2.1f + 2) + .3f * Mth.sin(t * 3.3f)) * m};
	}
	/** Avance 0..1 de la postura de una entidad, o -1. */
	private static float pose(int id) { Live e = POSES.get(id); if (e == null) return -1; float p = (clock + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false) - e.born) / e.f.life(); return p < 0 || p >= 1 ? -1 : p; }

	/** Cuerpo entero, visto desde fuera. */
	public static void body(PlayerModel m, AvatarRenderState s) {
		float p = pose(s.id); if (p < 0) return; int kind = POSES.get(s.id).f.v(); boolean lefty = s.mainArm == HumanoidArm.LEFT; ModelPart arm = lefty ? m.leftArm : m.rightArm, off = lefty ? m.rightArm : m.leftArm; float q = lefty ? -1 : 1, in = ss(0, .22f, p), w = in * (1 - ss(.78f, 1, p)), hx = m.head.xRot;
		switch (kind) {
			case Vfx.P_SLAM -> { float g = Mth.lerp(in, 0, -3) + 2.5f * ss(.32f, .5f, p); to(arm, g, -.25f * q, 0, w); to(off, g, .45f * q, 0, w); m.body.xRot += w * (-.18f + .65f * ss(.32f, .5f, p)); }
			case Vfx.P_SWEEP -> { float g = -1.25f + 2.5f * out((p - .2f) / .35f); to(arm, -1.5f, -g * q, .15f, w); to(off, -.4f, 0, -.7f * q, w); m.body.yRot += -g * .35f * q * w; }
			case Vfx.P_THRUST -> { float g = ss(.25f, .42f, p); to(arm, Mth.lerp(g, .7f, -1.6f) + hx, (.35f - .35f * g) * q, 0, w); to(off, Mth.lerp(g, -1.1f, .5f), 0, -.3f * q, w); m.body.yRot += (.55f - .95f * g) * q * w; }
			case Vfx.P_SPIN -> { to(arm, -1.5f, 0, 1.35f * q, w); to(off, -1.4f, 0, -1.35f * q, w); m.root().yRot += out(p) * TAU * 2 * -q; }
			case Vfx.P_LIFT -> { float b = Mth.sin(now * .6f) * .06f; to(arm, -2.75f + b, -.2f * q, .35f * q, w); to(off, -2.75f - b, .2f * q, -.35f * q, w); m.head.xRot = Mth.lerp(w, hx, -.5f); }
			case Vfx.P_BOW -> { float g = ss(.35f, .45f, p); to(off, -1.57f + hx, .1f * q, 0, w); to(arm, -1.5f + hx, (-.35f + 1.1f * g) * q, 0, w); m.body.yRot += .5f * q * w; }
			default -> { float g = ss(.25f, .4f, p); to(arm, Mth.lerp(g, -2.7f, -1.55f) + hx * g, -.1f * q, 0, w); to(off, Mth.lerp(g, -.3f, -1.2f), .5f * q, -.35f * q * (1 - g), w); m.body.xRot += w * (.12f * g - .08f); }
		}
	}
	private static void to(ModelPart a, float x, float y, float z, float w) { a.xRot = Mth.lerp(w, a.xRot, x); a.yRot = Mth.lerp(w, a.yRot, y); a.zRot = Mth.lerp(w, a.zRot, z); }

	/** Mano en primera persona. */
	public static void hand(PoseStack ps, HumanoidArm side) {
		var me = Minecraft.getInstance().player; if (me == null) return; float p = pose(me.getId()); if (p < 0) return; int kind = POSES.get(me.getId()).f.v(); float q = side == HumanoidArm.LEFT ? -1 : 1, in = ss(0, .22f, p), w = in * (1 - ss(.75f, 1, p));
		switch (kind) {
			case Vfx.P_SLAM -> { float g = ss(.32f, .48f, p); ps.translate(-.35f * q * w, (.55f - 1.05f * g) * w, -.25f * g * w); ps.rotateDegrees(Axis.XP, (55 - 125 * g) * w); }
			case Vfx.P_SWEEP -> { float g = out((p - .2f) / .35f); ps.translate((.45f - 1.5f * g) * q * w, .1f * w, -.3f * w); ps.rotateDegrees(Axis.YP, (-45 + 130 * g) * q * w); ps.rotateDegrees(Axis.ZP, 60 * q * w); }
			case Vfx.P_THRUST -> { float g = ss(.25f, .4f, p); ps.translate(-.25f * q * g * w, .12f * w, (.45f - 1.25f * g) * w); ps.rotateDegrees(Axis.XP, -62 * w); }
			case Vfx.P_SPIN -> { float g = out(p); ps.rotateDegrees(Axis.YP, 720 * g * q); }
			case Vfx.P_LIFT -> { ps.translate(-.42f * q * w, (.38f + .03f * Mth.sin(now * .5f)) * w, -.12f * w); ps.rotateDegrees(Axis.YP, 18 * q * w); }
			case Vfx.P_BOW -> { float g = ss(.35f, .43f, p); ps.translate(-.32f * q * w, .16f * w, (.35f - .55f * g) * w); }
			default -> { float g = ss(.25f, .38f, p); ps.translate(-.22f * q * w, (.34f - .24f * g) * w, (.18f - .62f * g) * w); ps.rotateDegrees(Axis.XP, (28 - 68 * g) * w); }
		}
	}
	private VfxClient() { }
}
