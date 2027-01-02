package com.potz.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.potz.Potz;
import com.potz.PotzMob;
import com.potz.Powers;
import com.potz.Spec;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PotzRenderer extends MobRenderer<PotzMob, PotzState, PotzModel> {
	private final Identifier texture;

	public PotzRenderer(EntityRendererProvider.Context c, Spec s) {
		super(c, new PotzModel(c.bakeLayer(PotzModel.layer(s.look())), s), s.w() * .7f);
		this.texture = Potz.id("textures/entity/" + s.look() + ".png"); RenderType glow = RenderTypes.eyes(Potz.id("textures/entity/" + s.look() + "_glow.png"));
		this.addLayer(new EyesLayer<>(this) {
			@Override public RenderType renderType() { return glow; }
			@Override public void submit(PoseStack p, SubmitNodeCollector n, int light, PotzState st, float y, float x) { int a = (int) (255 * glow(st)); if (!st.hidden && a > 3) n.order(1).submitModel(this.getParentModel(), st, p, glow, light, OverlayTexture.NO_OVERLAY, a << 24 | 0xffffff, null, st.outlineColor); }
		});
	}

	/** El brillo late despacio; se enciende al conjurar y con cada fase, y se apaga al morir. */
	private static float glow(PotzState s) {
		Rig g = s.rig; float beat = .74f + .2f * Mth.sin(g.glowP) + .14f * g.rage, hot = Math.max(g.castW * Math.min(1, g.castT / g.wind), Math.max(g.shift, g.hurt * .7f));
		return Mth.clamp(Mth.lerp(hot, beat, 1) * (1 - g.asleep * .85f) * (1 - s.birth) * (g.dying > 0 ? (1 - g.dying) * (.55f + .45f * Mth.sin(g.dying * 46)) : 1), 0, 1);
	}
	/** Transparencia al deshacerse. */
	private static float fade(PotzState s, Traits k) { float d = s.rig.dying; return d <= 0 ? 1 : k.end == Traits.End.DISSOLVE ? 1 - Mth.clamp((d - .25f) / .72f, 0, 1) : k.end == Traits.End.TUMBLE || k.end == Traits.End.BURST ? 1 - Mth.clamp((d - .7f) / .3f, 0, 1) : 1; }

	@Override public Identifier getTextureLocation(PotzState s) { return this.texture; }
	@Override public Vec3 getRenderOffset(PotzState s) { return super.getRenderOffset(s).add(0, s.rig == null ? 0 : s.rig.rise, 0); }
	/** Fase del paso, para las pruebas. */
	public static float step(net.minecraft.world.entity.Entity e) { return e instanceof PotzMob m && m.rig instanceof Rig r ? r.step : 0; }
	@Override public PotzState createRenderState() { return new PotzState(); }
	@Override protected AABB getBoundingBoxForCulling(PotzMob e, float partial) { return e.getBoundingBox().inflate(e.getBbWidth() + 1); }
	@Override protected int getModelTint(PotzState s) { return (int) (255 * fade(s, this.model.traits) * (s.ghost != 0 ? .55f : 1)) << 24 | (s.ghost != 0 ? s.ghost : 0xffffff); }
	@Override protected float getWhiteOverlayProgress(PotzState s) { Rig g = s.rig; return g.shift > 0 ? Math.max(0, Mth.sin(g.shift * 34)) * .45f * g.shift : 0; }
	@Override protected RenderType getRenderType(PotzState s, boolean visible, boolean clear, boolean glows) { return visible && (s.ghost != 0 || fade(s, this.model.traits) < 1) ? RenderTypes.entityTranslucentCull(this.texture) : super.getRenderType(s, visible, clear, glows); }

	@Override
	public void extractRenderState(PotzMob e, PotzState s, float partial) {
		// las del mundo usan siempre la hora del fotograma, la pida quien la pida; las de las ventanas y los trofeos, la suya
		boolean world = e.level() != null && e.level().getEntity(e.getId()) == e; if (world) partial = net.minecraft.client.Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(!e.level().tickRateManager().isEntityFrozen(e));
		Rig g = e.rig instanceof Rig r ? r : new Rig(this.model.traits); e.rig = s.rig = g; super.extractRenderState(e, s, partial);
		g.update(e, world ? Rig.clock(partial) : e.tickCount + partial, partial, s.bodyRot, s.yRot, s.xRot, e.getSwingAnimation(partial), s.deathTime); s.yRot = Mth.wrapDegrees(s.yRot + s.bodyRot - g.bodyYaw); s.bodyRot = g.bodyYaw;
		// la caída lateral de siempre no: cada cuerpo muere a su manera (PotzModel)
		if (s.deathTime > 0) { s.deathTime = 0; s.hasRedOverlay = e.hurtTime > 0 && g.dying < .3f; }
		s.ghost = e instanceof com.potz.Echo ? 1 | net.minecraft.util.ARGB.linearLerp(.35f, com.potz.Ruins.byBoss(e.spec.look()).color() | 0xff000000, 0xffffffff) & 0xffffff : 0; s.birth = (this.model.traits.boss || s.ghost != 0) && !e.isNoAi() ? 1 - Mth.clamp((e.tickCount + partial) / 34, 0, 1) : 0;
		// enterrándose y al emerger todavía se le ve
		boolean seen = g.cast == Powers.BURIED && (g.castT < 9 || g.castT > g.wind - 3); if (seen) s.isInvisible = false; s.hidden = s.isInvisible || g.cast == Powers.BURIED && !seen;
	}
}
