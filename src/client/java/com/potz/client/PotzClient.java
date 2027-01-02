package com.potz.client;

import com.potz.Content;
import com.mojang.blaze3d.platform.InputConstants;
import com.potz.Hub;
import com.potz.Pets;
import com.potz.Potz;
import com.potz.QuestBook;
import com.potz.Townsfolk;
import com.potz.Trophy;
import com.potz.Spec;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class PotzClient implements ClientModInitializer {
	static KeyMapping hub;
	@Override
	public void onInitializeClient() {
		TrimLook.register(); Rig.register(); VfxClient.register(); OmenSky.register(); BossMusic.register(); Tips.register(); Rescue.register(); Hud.register(); Signs.register(); DeskScreen.register(); SettingsScreen.register();
		for (Spec s : Spec.ALL.values()) {
			ModelLayerRegistry.registerModelLayer(PotzModel.layer(s.id()), () -> PotzModel.load(s.id()));
			EntityRendererRegistry.register(Content.MOBS.get(s.id()), c -> new PotzRenderer(c, s));
		}
		com.potz.Echo.TYPES.forEach((id, t) -> { Spec s = Spec.find("eco_" + id); EntityRendererRegistry.register(t, c -> new PotzRenderer(c, s)); });
		Pets.TYPES.forEach((id, t) -> { Spec s = Spec.find("pet_" + id); if (!Spec.ALL.containsKey(id)) ModelLayerRegistry.registerModelLayer(PotzModel.layer(id), () -> PotzModel.load(id)); EntityRendererRegistry.register(t, c -> new PotzRenderer(c, s)); });
		Townsfolk.TYPES.forEach((id, t) -> { Spec s = Spec.find("town_" + id); ModelLayerRegistry.registerModelLayer(PotzModel.layer(s.id()), () -> PotzModel.load(s.id())); EntityRendererRegistry.register(t, c -> new PotzRenderer(c, s)); });
		BlockEntityRendererRegistry.register(Trophy.TYPE, TrophyRenderer::new);
		Lodge.register(); hub = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.potz.hub", InputConstants.KEY_K, KeyMapping.Category.register(Potz.id("potz"))));
		ClientTickEvents.END_CLIENT_TICK.register(c -> { while (hub.consumeClick()) if (c.player != null && ClientPlayNetworking.canSend(Hub.Act.TYPE)) ClientPlayNetworking.send(new Hub.Act(Hub.OPEN, 0, 0)); });
		EntityRendererRegistry.register(Content.BOLT, c -> new ThrownItemRenderer<>(c, 1.6f, true));
		QuestBook.open = () -> Minecraft.getInstance().gui.setScreen(new QuestScreen());
	}
}
