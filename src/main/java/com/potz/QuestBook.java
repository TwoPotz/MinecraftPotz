package com.potz;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class QuestBook extends Item {
	/** Lo asigna el cliente: abre la pantalla. */
	public static Runnable open = () -> { };
	public QuestBook(Properties p) { super(p); }
	@Override public InteractionResult use(Level level, Player p, InteractionHand hand) { if (level.isClientSide()) open.run(); return InteractionResult.SUCCESS; }
}
