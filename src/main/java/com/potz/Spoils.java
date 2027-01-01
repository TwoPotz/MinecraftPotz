package com.potz;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Botín personal de un jefe: marcas, núcleos, reliquia, trofeo y silbato. La primera victoria lo da todo seguro. */
final class Spoils {
	private static final double[] CHANCE = {.15, .3, .6};
	private Spoils() { }
	static void boss(ServerPlayer p, PotzBoss b) {
		String id = b.spec.id(); boolean first = Quests.count(p, "spoils:" + id) == 0; Quests.bump(p, "spoils:" + id, 1); double c = CHANCE[b.rank]; var r = p.getRandom();
		Gear.give(p, "hunter_mark", (3 + b.spec.rank() / 2) * (1 + b.rank)); if (b.rank > 0) { Gear.give(p, "ascension_core", b.rank == 1 ? 1 : 2 + b.spec.rank() / 4); Gear.give(p, Content.TIERS[Math.min(4, b.spec.tier())] + "_ingot", 4 * b.rank); } else if (b.spec.rank() >= 5 && r.nextDouble() < .4) Gear.give(p, "ascension_core", 1);
		if (first || r.nextDouble() < c) tell(p, new ItemStack(Content.item("relic_" + id))); if (first || r.nextDouble() < c * .5) tell(p, Trophy.of(id));
		for (var e : Systems.PETS.entrySet()) if (e.getValue().equals(id) && (first || r.nextDouble() < c)) tell(p, new ItemStack(Content.item("whistle_" + e.getKey())));
		if (Origin.worthy(p) && Quests.count(p, "origin_key") == 0) { Quests.atLeast(p, "origin_key", 1); tell(p, new ItemStack(Content.item("origin_key"))); p.sendSystemMessage(Component.translatable("potz.origin.call").withStyle(ChatFormatting.ITALIC, ChatFormatting.LIGHT_PURPLE)); }
	}
	private static void tell(ServerPlayer p, ItemStack s) { p.sendSystemMessage(Component.translatable("potz.spoils", s.getDisplayName()).withStyle(ChatFormatting.GOLD)); Gear.give(p, s); }
}
