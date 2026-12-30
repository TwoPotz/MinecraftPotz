package com.potz.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.potz.Potz;
import com.potz.Powers;
import com.potz.Spec;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** Modelo genérico: la geometría viene de /potz/models/*.json y el nombre de cada pieza decide cómo se anima. */
public class PotzModel extends EntityModel<PotzState> {
	private final Map<String, ModelPart> parts = new HashMap<>();
	private final boolean biped, spider, armed;

	public PotzModel(ModelPart root, Spec spec) {
		super(root);
		for (JsonElement e : json(spec.id()).getAsJsonArray("parts")) { JsonObject o = e.getAsJsonObject(); String n = o.get("name").getAsString(); ModelPart up = o.get("parent").isJsonNull() ? root : this.parts.get(o.get("parent").getAsString()); this.parts.put(n, up.getChild(n)); }
		this.biped = this.parts.containsKey("right_leg"); this.spider = this.parts.containsKey("leg4"); this.armed = this.parts.containsKey("weapon");
	}

	static ModelLayerLocation layer(String id) { return new ModelLayerLocation(Potz.id(id), "main"); }
	private static JsonObject json(String id) { try (var in = new InputStreamReader(PotzModel.class.getResourceAsStream("/potz/models/" + id + ".json"), StandardCharsets.UTF_8)) { return JsonParser.parseReader(in).getAsJsonObject(); } catch (Exception e) { throw new IllegalStateException("Modelo " + id, e); } }

	static LayerDefinition load(String id) {
		JsonObject o = json(id); MeshDefinition mesh = new MeshDefinition(); Map<String, PartDefinition> done = new HashMap<>();
		for (JsonElement e : o.getAsJsonArray("parts")) {
			JsonObject p = e.getAsJsonObject(); CubeListBuilder cubes = CubeListBuilder.create();
			for (JsonElement q : p.getAsJsonArray("cubes")) { JsonObject c = q.getAsJsonObject(); JsonArray uv = c.getAsJsonArray("uv"), at = c.getAsJsonArray("origin"), s = c.getAsJsonArray("size"); cubes.texOffs(uv.get(0).getAsInt(), uv.get(1).getAsInt()).addBox(f(at, 0), f(at, 1), f(at, 2), f(s, 0), f(s, 1), f(s, 2), new CubeDeformation(c.get("inflate").getAsFloat())); }
			JsonArray v = p.getAsJsonArray("pivot"), r = p.getAsJsonArray("rot"); PartDefinition up = p.get("parent").isJsonNull() ? mesh.getRoot() : done.get(p.get("parent").getAsString()); String n = p.get("name").getAsString();
			done.put(n, up.addOrReplaceChild(n, cubes, PartPose.offsetAndRotation(f(v, 0), f(v, 1), f(v, 2), f(r, 0), f(r, 1), f(r, 2))));
		}
		JsonArray t = o.getAsJsonArray("texture"); return LayerDefinition.create(mesh, t.get(0).getAsInt(), t.get(1).getAsInt());
	}
	private static float f(JsonArray a, int i) { return a.get(i).getAsFloat(); }

	private void rot(String n, float x, float y, float z) { ModelPart p = this.parts.get(n); if (p != null) { p.xRot += x; p.yRot += y; p.zRot += z; } }
	private void move(String n, float x, float y, float z) { ModelPart p = this.parts.get(n); if (p != null) { p.x += x; p.y += y; p.z += z; } }

	@Override
	public void setupAnim(PotzState s) {
		super.setupAnim(s);
		float t = s.ageInTicks, w = s.walkAnimationPos * .6662f, a = Math.min(1, s.walkAnimationSpeed), yaw = s.yRot * Mth.DEG_TO_RAD, pitch = s.xRot * Mth.DEG_TO_RAD, hit = Mth.sin(Mth.sqrt(s.swing) * Mth.PI);
		this.rot("head", pitch, yaw, 0); this.rot("headr", pitch * .7f + Mth.sin(t * .09f) * .12f, yaw * .6f, 0); this.rot("headl", pitch * .7f + Mth.cos(t * .08f) * .12f, yaw * .6f, 0);
		float breathe = Mth.sin(t * .08f) * .03f;
		// ---- patas
		if (this.biped) {
			this.rot("right_leg", Mth.cos(w) * 1.1f * a, 0, 0); this.rot("left_leg", Mth.cos(w + Mth.PI) * 1.1f * a, 0, 0);
		} else if (this.spider) for (int i = 0; i < 8; i++) { float ph = w * 1.6f + (i / 2) * 1.6f + (i % 2) * Mth.PI, side = i % 2 == 0 ? 1 : -1; this.rot("leg" + i, 0, Mth.cos(ph) * .45f * a, side * Math.abs(Mth.sin(ph)) * .35f * a); }
		else for (int i = 0; i < 4; i++) this.rot("leg" + i, Mth.cos(w * 1.2f + (i == 0 || i == 3 ? 0 : Mth.PI)) * 1.1f * a, 0, 0);
		// ---- brazos
		float idle = Mth.sin(t * .067f) * .05f;
		this.rot("right_arm", Mth.cos(w + Mth.PI) * (this.armed ? .4f : .9f) * a - hit * 1.9f, hit * .35f, Mth.cos(t * .09f) * .05f + .05f); this.rot("left_arm", Mth.cos(w) * .9f * a - (this.armed ? hit * .5f : hit * 1.4f), 0, -Mth.cos(t * .09f) * .05f - .05f);
		this.rot("body", breathe * .5f, hit * -.15f, 0); this.rot("torso", breathe, 0, 0); this.rot("jaw", .12f + hit * .6f + Math.max(0, Mth.sin(t * .05f)) * .08f, 0, 0); this.rot("abdomen", breathe * 2, Mth.sin(t * .07f) * .04f, 0);
		// ---- colas, telas, alas y órbitas
		for (int i = 0; i < 3; i++) this.rot("tail" + i, Mth.sin(t * .07f - i * .7f) * .07f, Mth.sin(t * .1f - i * .8f) * (.16f + a * .2f), 0);
		for (int i = 0; i < 6; i++) this.rot("seg" + i, 0, Mth.sin(t * .18f - i * .9f) * (.1f + .22f * a), 0);
		this.rot("sting", Mth.sin(t * .1f) * .15f, 0, 0); this.rot("cape", .08f + a * .55f + Mth.sin(t * .06f) * .05f, 0, 0); this.rot("skirt", Mth.sin(t * .08f) * .05f + a * .15f, 0, Mth.cos(t * .06f) * .03f); this.rot("skirt2", Mth.sin(t * .08f - .8f) * .08f + a * .2f, 0, Mth.cos(t * .06f - .6f) * .05f);
		for (int i = 0; i < 5; i++) this.rot("tent" + i, Mth.sin(t * .1f + i * 1.25f) * .22f, 0, Mth.cos(t * .09f + i * 1.7f) * .16f);
		float flap = Mth.sin(t * (s.cast == Powers.DASH ? 1.1f : .38f)) * .5f; this.rot("wing_r", 0, flap * .4f, flap); this.rot("wing_l", 0, -flap * .4f, -flap);
		this.rot("orbit", 0, t * (s.cast != 0 ? .22f : .06f), 0); for (int i = 0; i < 6; i++) { this.move("shard" + i, 0, Mth.sin(t * .11f + i * 1.05f) * 1.2f, 0); this.rot("shard" + i, 0, t * .09f, 0); }
		// ---- posturas de habilidad
		if (s.cast == 0) return;
		float c = s.castTicks, up = Mth.clamp(c / 9, 0, 1), ease = up * up * (3 - 2 * up);
		switch (s.cast) {
			case Powers.SLAM -> { float fall = Mth.clamp((c - 18) / 4, 0, 1), k = ease * (1 - fall); this.rot("right_arm", -2.7f * k - .5f * fall, 0, -.2f * k); this.rot("left_arm", -2.7f * k - .5f * fall, 0, .2f * k); this.rot("body", -.18f * k + .3f * fall, 0, 0); this.rot("head", -.25f * k + .2f * fall, 0, 0); this.move("head", 0, 0, -2f * fall); for (int i = 0; i < 2; i++) this.rot("leg" + i, -.9f * k, 0, 0); }
			case Powers.CAST -> { float q = Mth.sin(c * .6f) * .12f; this.rot("right_arm", -2.1f * ease + q, 0, -.35f * ease); this.rot("left_arm", -1.9f * ease - q, 0, .45f * ease); this.rot("head", -.2f * ease, 0, q * .5f); this.rot("jaw", .5f * ease, 0, 0); this.rot("abdomen", .4f * ease, 0, 0); }
			case Powers.SPIN -> { this.root.yRot += c * .75f * ease; this.rot("right_arm", -1.3f * ease, 0, 1.1f * ease); this.rot("left_arm", -.4f * ease, 0, -1.3f * ease); }
			case Powers.DASH -> { this.rot("body", .35f * ease, 0, 0); this.rot("right_arm", -.9f * ease, -.3f * ease, 0); this.rot("left_arm", .7f * ease, 0, -.3f * ease); this.rot("cape", .8f * ease, 0, 0); this.rot("jaw", .5f * ease, 0, 0); }
			case Powers.ROAR -> { float q = Mth.sin(c * 1.4f) * .06f * ease; this.rot("head", -.55f * ease, q, 0); this.rot("jaw", .75f * ease, 0, 0); this.rot("right_arm", -.5f * ease, 0, 1.15f * ease); this.rot("left_arm", -.5f * ease, 0, -1.15f * ease); this.rot("body", -.15f * ease, 0, 0); this.rot("headr", -.4f * ease, q, 0); this.rot("headl", -.4f * ease, -q, 0); }
			case Powers.GUARD -> { this.rot("left_arm", -1.35f * ease, .6f * ease, 0); this.rot("right_arm", .3f * ease, 0, 0); this.rot("head", .15f * ease, 0, 0); this.rot("body", .12f * ease, 0, 0); }
			default -> { }
		}
	}
}
