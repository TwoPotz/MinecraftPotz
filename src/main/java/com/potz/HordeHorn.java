package com.potz;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Llama a una horda a propósito: más riesgo, más botín. */
public class HordeHorn extends Item {
	public HordeHorn(Properties p) { super(p); }

	@Override
	public InteractionResult use(Level level, Player who, InteractionHand hand) {
		if (who instanceof ServerPlayer p) { if (Realms.of(level) >= 0 || !Horde.start(p, -1)) return InteractionResult.FAIL; level.playSound(null, p.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 6, .8f); p.getItemInHand(hand).consume(1, p); }
		return InteractionResult.SUCCESS;
	}
}
