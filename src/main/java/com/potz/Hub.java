package com.potz;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Entradas a las ventanas: la tecla K, {@code /potz} y la Forja de las Ruinas. */
public final class Hub {
	/** El cliente pulsó la tecla del menú. */
	public record Open() implements CustomPacketPayload { public static final Type<Open> TYPE = new Type<>(Potz.id("hub")); static final StreamCodec<RegistryFriendlyByteBuf, Open> CODEC = StreamCodec.unit(new Open()); @Override public Type<Open> type() { return TYPE; } }
	private Hub() { }

	public static final class Forge extends Block {
		public Forge(BlockBehaviour.Properties p) { super(p); }
		@Override protected InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.Level l, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player who, net.minecraft.world.phys.BlockHitResult h) { if (who instanceof net.minecraft.server.level.ServerPlayer p) Menus.forge(p); return InteractionResult.SUCCESS; }
	}

	static void register() {
		PayloadTypeRegistry.serverboundPlay().register(Open.TYPE, Open.CODEC); ServerPlayNetworking.registerGlobalReceiver(Open.TYPE, (o, c) -> { if (c.player().isAlive() && !Revive.down(c.player())) Menus.hub(c.player()); });
		CommandRegistrationCallback.EVENT.register((d, ctx, env) -> d.register(Commands.literal("potz")
			.then(Commands.literal("menu").executes(c -> { Menus.hub(c.getSource().getPlayerOrException()); return 1; }))
			.then(Commands.literal("reload").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).executes(c -> { String e = Config.load(); if (e != null) { c.getSource().sendFailure(Component.translatable("potz.reload.bad", e)); return 0; } c.getSource().sendSuccess(() -> Component.translatable("potz.reload.ok"), true); return 1; }))
			.then(Commands.literal("event").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("kind", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(java.util.List.of("none", "blood", "eclipse", "stars"), b)).executes(c -> {
				String k = StringArgumentType.getString(c, "kind"); for (Omen.Kind o : Omen.Kind.values()) if (o.name().equalsIgnoreCase(k)) { Omen.begin(c.getSource().getServer(), o); return 1; } c.getSource().sendFailure(Component.literal(k + "?")); return 0; })))));
	}
}
