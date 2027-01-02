package com.potz;

import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

/** Ajustes desde dentro del juego. Manda el servidor: enseña los suyos a cualquiera y solo deja cambiarlos al dueño del mundo o a un operador. */
public final class Tune {
	private static final StreamCodec<io.netty.buffer.ByteBuf, Map<String, Double>> VALUES = ByteBufCodecs.map(LinkedHashMap::new, ByteBufCodecs.stringUtf8(64), ByteBufCodecs.DOUBLE, 64);
	/** {@code open}: abrir la pantalla; si no, solo ponerla al día. */
	public record View(Map<String, Double> values, boolean edit, boolean open) implements CustomPacketPayload {
		public static final Type<View> TYPE = new Type<>(Potz.id("tune"));
		static final StreamCodec<RegistryFriendlyByteBuf, View> CODEC = StreamCodec.composite(VALUES, View::values, ByteBufCodecs.BOOL, View::edit, ByteBufCodecs.BOOL, View::open, View::new);
		@Override public Type<View> type() { return TYPE; }
	}
	/** Vacío pide abrir la pantalla; con valores, los cambia. */
	public record Set(Map<String, Double> values) implements CustomPacketPayload {
		public static final Type<Set> TYPE = new Type<>(Potz.id("tune_set"));
		static final StreamCodec<RegistryFriendlyByteBuf, Set> CODEC = StreamCodec.composite(VALUES, Set::values, Set::new);
		@Override public Type<Set> type() { return TYPE; }
	}
	private Tune() { }

	static boolean may(ServerPlayer p) { return p.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) || p.level().getServer().isSingleplayerOwner(p.nameAndId()); }
	public static void show(ServerPlayer p, boolean open) {
		if (!ServerPlayNetworking.canSend(p, View.TYPE)) return; Map<String, Double> m = new LinkedHashMap<>(); Config c = Config.get(); for (Config.Knob k : Config.KNOBS) if (!k.mine()) m.put(k.id(), c.read(k.id())); ServerPlayNetworking.send(p, new View(m, may(p), open));
	}
	/** @return falso si no tiene permiso. Lo que no sea un ajuste del servidor se ignora, y todo valor se recorta a su margen. */
	static boolean set(ServerPlayer p, Map<String, Double> values) {
		if (!may(p)) return false; Config.edit(c -> values.forEach((id, v) -> { Config.Knob k = Config.knob(id); if (k != null && !k.mine() && Double.isFinite(v)) c.write(id, v); }));
		for (ServerPlayer q : p.level().getServer().getPlayerList().getPlayers()) if (q != p) show(q, false); return true;
	}
	static void register() {
		PayloadTypeRegistry.clientboundPlay().register(View.TYPE, View.CODEC); PayloadTypeRegistry.serverboundPlay().register(Set.TYPE, Set.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Set.TYPE, (o, c) -> { if (o.values.isEmpty()) show(c.player(), true); else { if (!set(c.player(), o.values)) Desk.deny(c.player()); show(c.player(), false); } });
	}
}
