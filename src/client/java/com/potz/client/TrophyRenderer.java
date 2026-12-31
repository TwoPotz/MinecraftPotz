package com.potz.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.potz.Content;
import com.potz.PotzMob;
import com.potz.Trophy;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;

/** Figura del jefe sobre la peana del trofeo: respira, pero no pelea. */
final class TrophyRenderer implements BlockEntityRenderer<Trophy.Entity, TrophyRenderer.State> {
	static final class State extends BlockEntityRenderState { EntityRenderState figure; float scale, turn; }
	private final EntityRenderDispatcher entities;
	TrophyRenderer(BlockEntityRendererProvider.Context c) { this.entities = c.entityRenderer(); }
	@Override public State createRenderState() { return new State(); }
	@Override public void extractRenderState(Trophy.Entity e, State s, float partial, Vec3 camera, ModelFeatureRenderer.CrumblingOverlay o) {
		BlockEntityRenderer.super.extractRenderState(e, s, partial, camera, o); s.figure = null; if (e.boss.isEmpty() || e.getLevel() == null || !Content.MOBS.containsKey(e.boss)) return;
		if (!(e.figure instanceof PotzMob)) { PotzMob m = (PotzMob) Content.MOBS.get(e.boss).create(e.getLevel(), EntitySpawnReason.LOAD); if (m == null) return; m.setId(-7000000 - (e.getBlockPos().hashCode() & 0xFFFFF)); m.setNoAi(true); m.setSilent(true); var p = Vec3.atBottomCenterOf(e.getBlockPos()); m.snapTo(p.x, p.y, p.z, 0, 0); m.yBodyRot = m.yBodyRotO = m.yHeadRot = m.yHeadRotO = 0; e.figure = m; }
		PotzMob m = (PotzMob) e.figure; m.tickCount = 100 + (int) (e.getLevel().getGameTime() % 72000); s.figure = this.entities.extractEntity(m, partial); s.figure.lightCoords = s.lightCoords; s.figure.shadowPieces.clear(); s.figure.nameTag = null; s.figure.displayFireAnimation = false;
		s.scale = 1.15f / Math.max(m.getBbHeight(), m.getBbWidth() * 1.1f); s.turn = 180 - e.getBlockState().getValue(Trophy.TURN) * 22.5f;
	}
	@Override public void submit(State s, PoseStack p, SubmitNodeCollector c, CameraRenderState camera) {
		if (s.figure == null) return; p.pushPose(); p.translate(.5f, .32f, .5f); p.rotateDegrees(Axis.YP, s.turn); p.scale(s.scale, s.scale, s.scale); this.entities.submit(s.figure, camera, 0, 0, 0, p, c); p.popPose();
	}
}
