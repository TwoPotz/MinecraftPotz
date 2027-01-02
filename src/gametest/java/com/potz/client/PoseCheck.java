package com.potz.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.potz.Potz;
import com.potz.Powers;
import com.potz.Spec;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import org.joml.Vector3f;

/** Pasa a cada criatura de tierra por todas las posturas y mide cuánto se hunde bajo el suelo (en píxeles de modelo). */
public final class PoseCheck {
	private PoseCheck() { }
	private static final String[] ACTS = {"idle", "walk", "run", "fight", "strike", "slam", "cast", "spin", "dash", "roar", "guard", "hurt", "spent", "wake", "die"};

	public static void run(ClientGameTestContext c) {
		c.runOnClient(mc -> { if (mc.level != null) tirones(mc.level); });
		c.runOnClient(mc -> { if (mc.level != null) return;
			for (Spec s : Spec.ALL.values()) {
				PotzModel m = new PotzModel(PotzModel.load(s.id()).bakeRoot(), s); Traits k = m.traits; Map<String, String> bad = new TreeMap<>(); float base = depth(m, null);
				for (String a : ACTS) { float worst = 0; int at = 0; for (int i = 0; i < 48; i++) { float d = depth(m, state(k, a, i)); if (!Float.isFinite(d)) { worst = 999; at = i; break; } if (d > worst) { worst = d; at = i; } } worst -= Math.max(0, base); if (worst > 1.5f && !k.air || worst > 900) { depth(m, state(k, a, at)); bad.put(a, String.format(Locale.ROOT, "%.1f@%d %s", worst, at, who)); } }
				Potz.LOG.info("POSTURA {} {} base={} {}", s.id(), k.plan, base, bad);
			}
			Potz.LOG.info("POSTURA fin");
		});
	}
	/** Tras un minuto vivo entra en combate: ninguna pieza puede girar de golpe entre dos fotogramas (medio tick). */
	private static void tirones(net.minecraft.world.level.Level l) {
		TreeMap<String, String> bad = new TreeMap<>(); for (Spec s : Spec.ALL.values()) {
			var e = (com.potz.PotzMob) com.potz.Content.MOBS.get(s.id()).create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND); e.setId(900000 + bad.size()); PotzModel m = new PotzModel(PotzModel.load(s.id()).bakeRoot(), s); Rig g = new Rig(m.traits); PotzState st = new PotzState(); st.rig = g; float[] last = null; float worst = 0; int at = 0; String piece = "";
			for (int i = 0; i < 3000; i++) { e.tickCount = i / 2; e.setAggressive(i > 2400 && i < 2500); g.update(e, i / 2f, i % 2 / 2f, 0, 0, 0, 0, 0); if (i < 2380) continue; m.setupAnim(st); var parts = m.root().getAllParts(); float[] now = new float[parts.size() * 3]; for (int k = 0; k < parts.size(); k++) { var q = parts.get(k); now[k * 3] = q.xRot; now[k * 3 + 1] = q.yRot; now[k * 3 + 2] = q.zRot; }
				if (last != null) for (int k = 0; k < now.length; k++) { float d = Math.abs(net.minecraft.util.Mth.wrapDegrees((now[k] - last[k]) * 57.2958f)); if (d > worst) { worst = d; at = i; piece = name(m, k / 3) + "." + "xyz".charAt(k % 3) + String.format(Locale.ROOT, " %.0f>%.0f", last[k] * 57.3f, now[k] * 57.3f); } } last = now; }
			if (worst > 12) bad.put(s.id(), String.format(Locale.ROOT, "%.0f°@%d %s", worst, at, piece)); }
		Potz.LOG.info("TIRONES {} de {}: {}", bad.size(), Spec.ALL.size(), bad);
	}
	static String name(PotzModel m, int n) { var want = m.root().getAllParts().get(n); String[] r = {"?"}; walk(m.root(), "raíz", want, r); return r[0]; }
	private static void walk(net.minecraft.client.model.geom.ModelPart p, String at, net.minecraft.client.model.geom.ModelPart want, String[] r) { if (p == want) { r[0] = at; return; } for (var c : children(p).entrySet()) walk(c.getValue(), c.getKey(), want, r); }
	@SuppressWarnings("unchecked") private static Map<String, net.minecraft.client.model.geom.ModelPart> children(net.minecraft.client.model.geom.ModelPart p) { try { for (var f : p.getClass().getDeclaredFields()) if (Map.class.isAssignableFrom(f.getType())) { f.setAccessible(true); return (Map<String, net.minecraft.client.model.geom.ModelPart>) f.get(p); } } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } return Map.of(); }
	private static String who = "";

	private static PotzState state(Traits k, String a, int i) {
		Rig g = new Rig(k); PotzState s = new PotzState(); s.rig = g; g.t = i * 7; g.step = i * .39f; g.wing = i * .4f; g.tailP = i * .7f; g.bellP = i; g.veinP = i * .25f; g.hangP = i * 7; g.rage = i % 3 / 2f; g.castT = i * .75f; g.wind = 18; g.gesture = i % 7;
		switch (a) {
			case "walk" -> { g.walk = .6f; g.fwd = .1f; } case "run" -> { g.walk = 1; g.fwd = .25f; } case "fight" -> g.combat = 1; case "strike" -> { g.combat = 1; g.strikes = i % 6; g.strike = i % 16 / 16f; }
			case "slam" -> cast(g, Powers.SLAM); case "cast" -> { cast(g, Powers.CAST); g.castT = 4 + i / 7 * 4; } case "spin" -> cast(g, Powers.SPIN); case "dash" -> cast(g, Powers.DASH); case "roar" -> cast(g, Powers.ROAR);
			case "guard" -> { g.guard = 1; g.combat = 1; } case "hurt" -> g.hurt = 1; case "spent" -> g.stun = 1; case "wake" -> s.birth = i / 48f; case "die" -> g.dying = (i + 1) / 48f; default -> { }
		}
		return s;
	}
	private static void cast(Rig g, int c) { g.cast = c; g.castW = 1; g.combat = 1; }

	private static float depth(PotzModel m, PotzState s) {
		if (s == null) m.resetPose(); else m.setupAnim(s); float[] low = {-99}; Vector3f v = new Vector3f(); who = "";
		m.root().visit(new PoseStack(), (pose, path, i, cube) -> { for (var p : cube.polygons) for (var q : p.vertices()) { pose.pose().transformPosition(q.worldX(), q.worldY(), q.worldZ(), v); float y = v.y * 16 - 24; if (y > low[0] || !Float.isFinite(y)) { low[0] = y; who = path.substring(path.lastIndexOf('/') + 1); } } });
		return low[0];
	}
}
