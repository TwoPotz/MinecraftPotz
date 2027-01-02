package com.potz;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Potz implements ModInitializer {
	public static final String ID = "potz";
	public static final Logger LOG = LoggerFactory.getLogger("Cincuenta Ruinas");

	public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(ID, path); }

	@Override
	public void onInitialize() {
		Config.load(); Vfx.register(); Crater.register(); Content.register(); Worldgen.register(); Realms.register(); Quests.register(); SetBonus.register(); Trims.register(); Arcana.register(); Horde.register(); Stats.register(); Trinkets.register(); Contracts.register(); Revive.register(); Tower.register(); Siege.register(); Ward.register(); Pets.register(); Echo.register(); Omen.register(); Hub.register(); Desk.register(); Herald.register(); Spawns.register(); Watch.register();
		ServerTickEvents.END_SERVER_TICK.register(s -> Fx.tick());
		ServerLifecycleEvents.SERVER_STOPPED.register(s -> { Fx.clear(); Footing.clear(); Horde.clear(); Siege.clear(); Ward.clear(); Tower.clear(); Pets.clear(); Echo.clear(); Omen.clear(); Revive.clear(); });
		LOG.info("{} criaturas, {} misiones, {} ruinas y {} mitos listos", Content.MOBS.size(), Quests.ALL.size(), Ruins.ruins().size(), Ruins.myths().size());
	}
}
