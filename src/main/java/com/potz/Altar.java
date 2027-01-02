package com.potz;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Puerta entre un monumento y el reino de su jefe. */
public class Altar extends Block {
	public static final IntegerProperty REALM = IntegerProperty.create("realm", 0, 69);
	public static final BooleanProperty CHARGED = BooleanProperty.create("charged");

	public Altar(BlockBehaviour.Properties p) { super(p); this.registerDefaultState(this.defaultBlockState().setValue(REALM, 0).setValue(CHARGED, true)); }
	@Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(REALM, CHARGED); }

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		// el sigilo de un jefe vale como núcleo, pero solo en su propio altar
		boolean seal = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().startsWith("sigil_") && BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals(Potz.ID); if (seal && !state.getValue(CHARGED) && Realms.of(level) < 0 && !stack.is(Content.item("sigil_" + Ruins.get(state.getValue(REALM)).boss()))) { if (player instanceof ServerPlayer p) p.sendOverlayMessage(Component.translatable("potz.altar.wrong_sigil")); return InteractionResult.FAIL; }
		if (!seal && !stack.is(Content.item("altar_core")) || state.getValue(CHARGED) || Realms.of(level) >= 0) return super.useItemOn(stack, state, level, pos, player, hand, hit);
		if (level instanceof ServerLevel l) { stack.consume(1, player); l.setBlockAndUpdate(pos, state.setValue(CHARGED, true)); l.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.5f, .7f); l.sendParticles(ParticleTypes.REVERSE_PORTAL, pos.getX() + .5, pos.getY() + 1.2, pos.getZ() + .5, 60, .4, .5, .4, .1); }
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (player instanceof ServerPlayer p) { if (Realms.of(level) >= 0) Realms.leave(p, false); else Menus.altar(p, (ServerLevel) level, pos, state.getValue(REALM)); }
		return InteractionResult.SUCCESS;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!state.getValue(CHARGED)) return;
		for (int i = 0; i < 3; i++) level.addParticle(ParticleTypes.ENCHANT, pos.getX() + .5, pos.getY() + 2, pos.getZ() + .5, random.nextGaussian() * 1.2, random.nextDouble() - .5, random.nextGaussian() * 1.2);
		level.addParticle(ParticleTypes.END_ROD, pos.getX() + random.nextDouble(), pos.getY() + 1.1, pos.getZ() + random.nextDouble(), 0, .06 + random.nextDouble() * .1, 0);
	}
}
