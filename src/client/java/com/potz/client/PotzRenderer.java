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
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

public class PotzRenderer extends MobRenderer<PotzMob, PotzState, PotzModel> {
	private final Identifier texture;

	public PotzRenderer(EntityRendererProvider.Context c, Spec s) {
		super(c, new PotzModel(c.bakeLayer(PotzModel.layer(s.id())), s), s.w() * .7f);
		this.texture = Potz.id("textures/entity/" + s.id() + ".png"); RenderType glow = RenderTypes.eyes(Potz.id("textures/entity/" + s.id() + "_glow.png"));
		this.addLayer(new EyesLayer<>(this) {
			@Override public RenderType renderType() { return glow; }
			@Override public void submit(PoseStack p, SubmitNodeCollector n, int light, PotzState st, float y, float x) { if (!st.hidden) super.submit(p, n, light, st, y, x); }
		});
	}

	@Override public Identifier getTextureLocation(PotzState s) { return this.texture; }
	@Override public PotzState createRenderState() { return new PotzState(); }
	@Override protected AABB getBoundingBoxForCulling(PotzMob e, float partial) { return e.getBoundingBox().inflate(e.getBbWidth() + 1); }

	@Override
	public void extractRenderState(PotzMob e, PotzState s, float partial) {
		super.extractRenderState(e, s, partial); s.cast = e.cast(); s.castTicks = s.cast == 0 ? 0 : e.castTicks + partial; s.swing = e.getSwingAnimation(partial); s.hidden = e.isInvisible() || s.cast == Powers.BURIED;
	}
}
