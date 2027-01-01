package com.potz.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Puntas de una pieza y su camino hasta la raíz: dice cuánto baja con la postura actual y corrige la articulación que la hunde. Sin reservas por fotograma. */
final class Reach {
	private static final Matrix4f M = new Matrix4f();
	private final ModelPart[] path; private final float[] at;
	/** Altura que tiene permitida: el suelo, o la de reposo si ya estaba más abajo. */
	final float floor, rest;

	/** @param points esquinas en el espacio de la última pieza; se quedan solo las extremas en cada dirección. */
	Reach(ModelPart[] path, List<Vector3f> points) {
		this.path = path; List<Vector3f> keep = new ArrayList<>();
		for (int d = 0; d < 27; d++) { Vector3f best = null; float top = -1e9f; for (Vector3f p : points) { float v = p.x * (d % 3 - 1) + p.y * (d / 3 % 3 - 1) + p.z * (d / 9 - 1); if (v > top) { top = v; best = p; } } if (best != null && !keep.contains(best)) keep.add(best); }
		this.at = new float[keep.size() * 3]; for (int i = 0; i < keep.size(); i++) { this.at[i * 3] = keep.get(i).x; this.at[i * 3 + 1] = keep.get(i).y; this.at[i * 3 + 2] = keep.get(i).z; }
		this.rest = this.low(); this.floor = Math.max(24, this.rest);
	}

	/** Punto más bajo (24 es el suelo). */
	float low() {
		M.identity(); for (ModelPart p : this.path) { M.translate(p.x, p.y, p.z).rotateZYX(p.zRot, p.yRot, p.xRot); if (p.xScale != 1 || p.yScale != 1 || p.zScale != 1) M.scale(p.xScale, p.yScale, p.zScale); }
		float a = M.m01(), b = M.m11(), c = M.m21(), y = M.m31(), low = -999; for (int i = 0; i < this.at.length; i += 3) low = Math.max(low, a * this.at[i] + b * this.at[i + 1] + c * this.at[i + 2] + y); return low;
	}
	float over() { return this.low() - this.floor; }

	/** Gira {@code joint} (eje x o z) lo justo para sacar la punta del suelo, hasta {@code max} radianes. */
	void lift(ModelPart joint, boolean z, float max) {
		float o = this.over(), sum = 0; for (int i = 0; i < 5 && o > .15f; i++) { spin(joint, z, .04f); float g = (this.over() - o) / .04f; spin(joint, z, -.04f); float s = Math.abs(g) < 1.5f ? -.25f : Math.clamp(-o / g, -.45f, .45f); s = Math.clamp(sum + s, -max, max) - sum; if (s == 0) return; spin(joint, z, s); sum += s; o = this.over(); }
	}
	/** Prueba primero con un eje y, si no basta, con el otro. */
	void free(ModelPart joint, boolean z, float max) { this.lift(joint, z, max); if (this.over() > .3f) this.lift(joint, !z, max); }
	private static void spin(ModelPart p, boolean z, float v) { if (z) p.zRot += v; else p.xRot += v; }
}
