package com.potz;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Rótulos grandes al entrar en una ruina o empezar una horda, con la dificultad en estrellas. */
public final class Herald {
	/** Aspecto del rótulo. */
	public static final int PLACE = 0, HORDE = 1, WON = 2, LOST = 3;
	/** {@code over}: línea pequeña de arriba; {@code stars}: medias estrellas de 0 (sin dificultad) a 10; {@code icon}: emblema. */
	public record Sign(int kind, Component over, Component name, Component under, int stars, int rgb, ItemStack icon) implements CustomPacketPayload {
		public static final Type<Sign> TYPE = new Type<>(Potz.id("sign"));
		static final StreamCodec<RegistryFriendlyByteBuf, Sign> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Sign::kind, ComponentSerialization.STREAM_CODEC, Sign::over, ComponentSerialization.STREAM_CODEC, Sign::name, ComponentSerialization.STREAM_CODEC, Sign::under, ByteBufCodecs.VAR_INT, Sign::stars, ByteBufCodecs.INT, Sign::rgb, ItemStack.OPTIONAL_STREAM_CODEC, Sign::icon, Sign::new);
		@Override public Type<Sign> type() { return TYPE; }
	}
	private Herald() { }

	/** Medias estrellas de un lugar. El rango va de 0 a 9; los dos finales siempre llenan las cinco. Heroico suma una estrella y mítico dos. */
	public static int stars(Ruins.Site s, int rank) { return s.index() == Origin.INDEX || s.index() == Ruins.ARCHITECT ? 10 : Math.clamp(s.rank() + 1 + 2 * rank, 2, 10); }
	public static int stars(Spec s, int rank) { return s.boss() ? stars(Ruins.byBoss(s.id()), rank) : tier(s.tier()); }
	/** Hordas, asedios y criaturas: nivel de 0 a 4. */
	public static int tier(int t) { return Math.clamp(2 * t + 2, 2, 10); }
	/** La Torre aprieta sin parar: a partir del piso 45, cinco estrellas. */
	public static int floor(int f) { return Math.clamp(1 + f / 5, 2, 10); }
	/** Palabra para esas estrellas: de 0 (fácil) a 4 (pesadilla). */
	public static int word(int stars) { return Math.clamp((stars - 1) / 2, 0, 4); }

	static void show(ServerPlayer p, int kind, Component over, Component name, Component under, int stars, int rgb, ItemStack icon) {
		if (ServerPlayNetworking.canSend(p, Sign.TYPE)) ServerPlayNetworking.send(p, new Sign(kind, over, name, under, stars, rgb, icon)); else Realms.title(p, name, under, 10, 60, 20);
	}
	/** Emblema de un jefe: su sello o, en los mitos, que no tienen, su huevo. */
	public static ItemStack emblem(String boss) { var i = Content.item("sigil_" + boss); return new ItemStack(i != null ? i : Content.item(boss.equals(Origin.ID) ? "origin_key" : boss + "_spawn_egg")); }
	static void place(ServerPlayer p, Ruins.Site s, Component over, Component name, Component under, int rank) { show(p, PLACE, over, name, under, stars(s, rank), s.color(), emblem(s.boss())); }
	static void register() { PayloadTypeRegistry.clientboundPlay().register(Sign.TYPE, Sign.CODEC); }
}
