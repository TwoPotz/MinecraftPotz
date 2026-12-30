package com.potz.client;

import com.potz.Content;
import com.potz.QuestBook;
import com.potz.Spec;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class PotzClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		TrimLook.register(); VfxClient.register();
		for (Spec s : Spec.ALL.values()) {
			ModelLayerRegistry.registerModelLayer(PotzModel.layer(s.id()), () -> PotzModel.load(s.id()));
			EntityRendererRegistry.register(Content.MOBS.get(s.id()), c -> new PotzRenderer(c, s));
		}
		EntityRendererRegistry.register(Content.BOLT, c -> new ThrownItemRenderer<>(c, 1.6f, true));
		QuestBook.open = () -> Minecraft.getInstance().gui.setScreen(new QuestScreen());
	}
}
