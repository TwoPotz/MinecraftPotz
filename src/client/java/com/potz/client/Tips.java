package com.potz.client;

import com.potz.Gear;
import com.potz.Systems;
import com.potz.Trinkets;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** Nivel de forja y bonificaciones reales de cada objeto. */
final class Tips {
	private static final int[] TINT = {0xffffff, 0x9ad0a8, 0x9ad0a8, 0x9ad0a8, 0x70b8ff, 0x70b8ff, 0x70b8ff, 0xd080ff, 0xd080ff, 0xffb040, 0xffd860};
	private Tips() { }
	static void register() {
		ItemTooltipCallback.EVENT.register((s, c, f, l) -> {
			if (l.isEmpty()) return; int n = Gear.level(s); List<Component> add = new ArrayList<>();
			if (s.getItem() instanceof Trinkets.Jewel j) j.data.stats().entrySet().stream().sorted(java.util.Map.Entry.comparingByKey()).forEach(e -> add.add(Component.empty().append(Systems.line(e.getKey(), e.getValue() * (1 + .12 * n))).withStyle(ChatFormatting.GREEN)));
			if (n > 0) { l.set(0, Component.empty().append(l.getFirst()).append(Component.literal(" +" + n).withColor(TINT[n]))); add.addFirst(Component.translatable("potz.level.tip", n).withColor(TINT[n])); } l.addAll(1, add); Codex.fit(s, l); Codex.add(s, l);
		});
	}
}
