package com.potz.client;

import com.potz.Potz;
import com.potz.PotzMob;
import com.potz.Spec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Mide el temblor de criaturas que se mueven de verdad: su IA, la red y la interpolación del cliente. Cuatro muestras por tick (80 fotogramas/s), con un esqueleto propio para no depender de los fotogramas que dé la máquina.
 * «Temblor» es lo que queda de cada canal al quitarle lo que dura más de un cuarto de segundo; «paso» son zancadas completas por segundo.
 */
public final class Tremor {
	private Tremor() { }
	private static int TICK;
	static final int SUB = 4; private static final boolean TWICE = System.getenv("POTZ_TWICE") != null;
	private static final class Track { PotzModel model; Rig rig; PotzState st = new PotzState(); final List<float[]> rows = new ArrayList<>(); float step0; int n; double dist; double lx, lz; float sway; }
	private static final Map<Integer, Track> ALL = new HashMap<>();
	public static void clear() { ALL.clear(); }

	/** Una llamada por tick de cliente. */
	public static void sample(Minecraft mc) {
		if (mc.level == null) return; TICK++;
		for (var x : mc.level.entitiesForRendering()) if (x instanceof PotzMob e && e.isAlive() && !(e instanceof com.potz.Companion)) {
			Track t = ALL.computeIfAbsent(e.getId(), i -> { Track q = new Track(); q.model = new PotzModel(PotzModel.load(e.spec.look()).bakeRoot(), e.spec); q.rig = new Rig(q.model.traits); q.st.rig = q.rig; return q; });
			for (int i = 0; i < SUB; i++) {
				float p = i / (float) SUB, body = Mth.rotLerp(p, e.yBodyRotO, e.yBodyRot), head = Mth.wrapDegrees(Mth.rotLerp(p, e.yHeadRotO, e.yHeadRot) - body); t.rig.update(e, TICK + p, p, body, head, e.getXRot(p), e.getSwingAnimation(p), 0); if (TWICE) { var d = mc.getEntityRenderDispatcher(); d.extractEntity(e, 1); d.extractEntity(e, .2f); d.extractEntity(e, p); if (t.n == SUB * 20) t.step0 = PotzRenderer.step(e); } // otro mod que pide la misma criatura en otros instantes
				t.model.setupAnim(t.st); var pos = e.getPosition(p); var parts = t.model.root().getAllParts(); float[] row = new float[7 + parts.size() * 3];
				float a = t.rig.bodyYaw * Mth.DEG_TO_RAD; double vx = pos.x - t.lx, vz = pos.z - t.lz; if (t.n > 0) t.dist += Math.hypot(vx, vz); t.lx = pos.x; t.lz = pos.z;
				// en píxeles de pantalla equivalentes: posición en 1/16 de bloque, ángulos en grados
				row[0] = (float) ((pos.x % 1024) * 16); row[1] = (float) ((pos.y + t.rig.rise) * 16); row[2] = (float) ((pos.z % 1024) * 16); ModelPart root = t.model.root(); row[3] = root.y * e.getScale(); row[4] = un(t, 4, t.rig.bodyYaw); row[5] = t.rig.step; row[6] = e.cast() != 0 || e.getSwingAnimation(p) > 0 || e.hurtTime > 0 ? 1 : 0;
				for (int k = 0; k < parts.size(); k++) { var q = parts.get(k); row[7 + k * 3] = un(t, 7 + k * 3, q.xRot * 57.2958f); row[8 + k * 3] = un(t, 8 + k * 3, q.yRot * 57.2958f); row[9 + k * 3] = un(t, 9 + k * 3, q.zRot * 57.2958f); }
				t.rows.add(row); t.n++;
			}
		}
	}
	private static float un(Track t, int c, float v) { if (t.rows.isEmpty()) return v; float w = t.rows.getLast()[c]; return w + Mth.wrapDegrees(v - w); }

	public static void report(Minecraft mc, String tag) {
		for (var en : ALL.entrySet()) {
			if (!(mc.level.getEntity(en.getKey()) instanceof PotzMob e)) continue; Track t = en.getValue(); int n = t.rows.size(), from = Math.min(n, SUB * 20); if (n - from < SUB * 30) continue; Spec s = e.spec; int w = SUB * 5; // media móvil de 5 ticks
			int cs = t.rows.getFirst().length; double[] hf = new double[cs]; double top = 0; int arg = 0;
			for (int c = 0; c < cs; c++) { if (c == 5 || c == 6) continue; double sum = 0; int m = 0; for (int i = from + w / 2; i < n - w / 2; i++) { if (t.rows.get(i)[6] > 0) continue; double avg = 0; for (int j = -w / 2; j <= w / 2; j++) avg += t.rows.get(i + j)[c] * (Math.abs(j) == w / 2 ? .5 : 1); double d = t.rows.get(i)[c] - avg / w; sum += d * d; m++; } hf[c] = m == 0 ? 0 : Math.sqrt(sum / m); if (c >= 7 && hf[c] > top) { top = hf[c]; arg = c; } }
			double path = 0, rev = 0; for (int i = from + 1; i < n; i++) { float d = t.rows.get(i)[5] - t.rows.get(i - 1)[5]; path += Math.abs(d); if (i > from + 1 && d * (t.rows.get(i - 1)[5] - t.rows.get(i - 2)[5]) < 0) rev++; } double sec = (n - from) / (20.0 * SUB);
			Potz.LOG.info("TEMBLOR {} {} {} vel={} paso={} giros={} pos={} mundo={} alto={} yaw={} raiz={} pieza={} {}", tag, s.id(), t.rig == null ? "" : t.model.traits.plan + (t.model.traits.air ? "+aire" : ""), f(t.dist / (n / (20.0 * SUB))), f(path / 6.283 / sec), f(rev / sec), f(Math.hypot(hf[0], hf[2])), TWICE ? f(Math.abs(PotzRenderer.step(e) - t.step0) / 6.283 / sec) : "-", f(hf[1]), f(hf[4]), f(hf[3]), f(top), name(t.model, (arg - 7) / 3) + "." + "xyz".charAt((arg - 7) % 3));
		}
		Potz.LOG.info("TEMBLOR fin {}", tag);
	}
	private static String f(double v) { return String.format(Locale.ROOT, "%.2f", v); }
	private static String name(PotzModel m, int i) { return PoseCheck.name(m, i); }
}
