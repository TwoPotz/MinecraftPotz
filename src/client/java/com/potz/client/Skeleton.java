package com.potz.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Lee /potz/models/*.json y le pone huesos. En los archivos casi todo cuelga de la raíz, así que inclinar el cuerpo
 * separaría cabeza y brazos: aquí se añaden «spine» (gira por la cadera) y «waist» (torsos sobre patas) y se encadenan
 * cuellos y gusanos, conservando la postura de reposo. Con eso cada articulación arrastra a las siguientes.
 */
final class Skeleton {
	/** Pieza ya colocada: {@code world} es su reposo respecto a la raíz; {@code lo} y {@code hi}, su caja propia. */
	static final class Node {
		final String name; Node up; final JsonArray cubes; Matrix4f world; final float[] lo = {99, 99, 99}, hi = {-99, -99, -99};
		Node(String name, Node up, JsonArray cubes, Matrix4f world) {
			this.name = name; this.up = up; this.cubes = cubes; this.world = world;
			if (cubes != null) for (JsonElement q : cubes) for (int i = 0; i < 3; i++) { float o = f(q.getAsJsonObject().getAsJsonArray("origin"), i); this.lo[i] = Math.min(this.lo[i], o); this.hi[i] = Math.max(this.hi[i], o + f(q.getAsJsonObject().getAsJsonArray("size"), i)); }
		}
		boolean solid() { return this.hi[0] > this.lo[0]; }
		float x() { return this.world.m30(); } float y() { return this.world.m31(); } float z() { return this.world.m32(); }
		/** Hacia dónde cuelga: 1 abajo, -1 arriba. */
		int hang() { return this.lo[1] + this.hi[1] < 0 ? -1 : 1; }
	}

	final Map<String, Node> nodes = new LinkedHashMap<>();
	private final JsonArray texture;

	Skeleton(String id) {
		JsonObject o; try (var in = new InputStreamReader(Skeleton.class.getResourceAsStream("/potz/models/" + id + ".json"), StandardCharsets.UTF_8)) { o = JsonParser.parseReader(in).getAsJsonObject(); } catch (Exception e) { throw new IllegalStateException("Modelo " + id, e); }
		this.texture = o.getAsJsonArray("texture");
		for (JsonElement e : o.getAsJsonArray("parts")) {
			JsonObject p = e.getAsJsonObject(); JsonArray v = p.getAsJsonArray("pivot"), r = p.getAsJsonArray("rot"); Node up = p.get("parent").isJsonNull() ? null : this.nodes.get(p.get("parent").getAsString());
			Matrix4f m = up == null ? new Matrix4f() : new Matrix4f(up.world); m.translate(f(v, 0), f(v, 1), f(v, 2)).rotateZYX(f(r, 2), f(r, 1), f(r, 0)); String n = p.get("name").getAsString(); this.nodes.put(n, new Node(n, up, p.getAsJsonArray("cubes"), m));
		}
		this.bones();
	}

	boolean has(String n) { return this.nodes.containsKey(n); }
	Node get(String n) { return this.nodes.get(n); }
	private boolean loose(String n) { Node p = this.nodes.get(n); return p != null && p.up == null; }

	private void bones() {
		Node body = this.get("body"), head = this.get("head"), leg = this.get("right_leg"); boolean quad = this.has("leg3") && !this.has("leg4"), serpent = this.has("seg0"), coiled = this.has("coil0"), human = this.has("right_arm");
		// lo que se mueve por su cuenta no cuelga del cuerpo, que solo respira
		for (Node p : this.nodes.values()) if (p.up != null && p.up == body && p.name.matches("head|torso|abdomen|neck|cape|skirt|(right|left)_arm|wing_[rl]|tail\\d")) p.up = null;
		// cadera: patas de bípedo, cuartos traseros, bajo de la túnica, base de gusano o centro del cuerpo
		float y = leg != null ? leg.y() : quad ? this.get("leg2").y() : this.loose("skirt") ? this.get("skirt").y() : coiled ? 20 : body != null && human && body.y() < 5 ? 10 : body != null ? body.y() : head.y(), z = quad ? this.get("leg2").z() : body != null ? body.z() : head != null ? head.z() : 0;
		Node spine = new Node("spine", null, null, new Matrix4f().translation(0, y, z)), waist = null, pole = null; boolean coil = this.loose("tail1");
		if (this.loose("torso")) { Node t = this.get("torso"); waist = new Node("waist", spine, null, new Matrix4f().translation(t.x(), t.y(), t.z())); }
		// bailarina de caja de música: todo lo que no es la caja gira sobre ella
		if (this.has("box")) { pole = new Node("pole", null, null, new Matrix4f().translation(0, 24, 0)); spine.up = pole; }
		Node neck = null; java.util.ArrayList<Node> necks = new java.util.ArrayList<>(); for (Node p : this.nodes.values()) if (p.up == null && p.name.matches("nk|neck|neckc\\d*")) necks.add(p); necks.sort(java.util.Comparator.comparing(p -> -p.y()));
		if (!serpent) for (Node p : necks) { p.up = neck == null ? spine : neck; neck = p; } if (this.has("n0")) for (Node p : this.nodes.values()) if (p.name.matches("n\\d")) neck = p;
		if (neck != null && head != null && head.up == null) head.up = neck;
		if (!serpent) for (Node p : this.nodes.values()) {
			if (p.up != null) continue; String n = p.name;
			boolean limb = n.endsWith("_leg") || n.startsWith("leg") && !(quad && (n.equals("leg0") || n.equals("leg1"))) || n.equals("skirt"), ground = limb || n.matches("orbit|boat|perch|cross|drip|box|chest|lid|co(il|b|c)\\d+|cry\\d+|ten.*|big.*|ghost.*") || n.startsWith("tail") && (coil || coiled || body != null && human && p.hang() > 0 && p.y() > 10);
			if (!ground) p.up = waist != null && (n.equals("torso") || n.equals("head") || n.endsWith("_arm") || n.equals("cape")) ? waist : spine; else if (limb) p.up = pole;
		}
		// los padres van antes que los hijos
		Map<String, Node> old = new LinkedHashMap<>(this.nodes); this.nodes.clear(); if (!serpent) this.put(spine); if (waist != null) this.put(waist); for (Node p : old.values()) this.put(p);
	}
	private void put(Node p) { if (p == null || this.nodes.containsKey(p.name)) return; this.put(p.up); this.nodes.put(p.name, p); }

	/** Esquinas de {@code n} y de lo que lleva encima, en su propio espacio; {@code skip} no se cuenta. */
	List<Vector3f> corners(Node n, boolean whole, String skip) {
		List<Vector3f> r = new java.util.ArrayList<>(); Matrix4f inv = new Matrix4f(n.world).invertAffine();
		for (Node p : this.nodes.values()) {
			Node u = p; while (u != n && u != null && !u.name.matches(skip)) u = u.up; if (u != n || p.cubes == null || !whole && p != n) continue; Matrix4f m = new Matrix4f(inv).mul(p.world);
			for (JsonElement e : p.cubes) { JsonObject c = e.getAsJsonObject(); JsonArray o = c.getAsJsonArray("origin"), s = c.getAsJsonArray("size"); for (int i = 0; i < 8; i++) r.add(m.transformPosition(new Vector3f(f(o, 0) + (i & 1) * f(s, 0), f(o, 1) + (i >> 1 & 1) * f(s, 1), f(o, 2) + (i >> 2) * f(s, 2)))); }
		}
		return r;
	}

	LayerDefinition layer() {
		MeshDefinition mesh = new MeshDefinition(); Map<Node, PartDefinition> done = new java.util.HashMap<>(); Vector3f at = new Vector3f(), r = new Vector3f(); Quaternionf q = new Quaternionf();
		for (Node p : this.nodes.values()) {
			CubeListBuilder cubes = CubeListBuilder.create();
			if (p.cubes != null) for (JsonElement e : p.cubes) { JsonObject c = e.getAsJsonObject(); JsonArray uv = c.getAsJsonArray("uv"), o = c.getAsJsonArray("origin"), s = c.getAsJsonArray("size"); cubes.texOffs(uv.get(0).getAsInt(), uv.get(1).getAsInt()).addBox(f(o, 0), f(o, 1), f(o, 2), f(s, 0), f(s, 1), f(s, 2), new CubeDeformation(c.get("inflate").getAsFloat())); }
			Matrix4f m = p.up == null ? p.world : new Matrix4f(p.up.world).invertAffine().mul(p.world); m.getTranslation(at); m.getNormalizedRotation(q).getEulerAnglesZYX(r);
			done.put(p, (p.up == null ? mesh.getRoot() : done.get(p.up)).addOrReplaceChild(p.name, cubes, PartPose.offsetAndRotation(at.x, at.y, at.z, r.x, r.y, r.z)));
		}
		return LayerDefinition.create(mesh, this.texture.get(0).getAsInt(), this.texture.get(1).getAsInt());
	}
	private static float f(JsonArray a, int i) { return a.get(i).getAsFloat(); }
}
