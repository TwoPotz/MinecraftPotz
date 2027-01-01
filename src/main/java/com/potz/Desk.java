package com.potz;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Ventanas con pantalla propia: forja, altar, tiendas, cronista, Torre y mascotas. El servidor manda la lista de opciones y solo acepta las que él mismo ofreció; el cliente únicamente la dibuja. */
public final class Desk {
	public static final int CLOSED = -1, FORGE = 0, ALTAR = 1, SHOP = 2, CARDS = 3, PET = 4;
	/** Una opción. {@code act}: texto del botón; {@code price}: marcas; {@code stars}: dificultad en medias estrellas; {@code on}: si se puede pulsar. */
	public record Entry(String key, ItemStack icon, Component name, List<Component> lines, Component act, int price, int stars, boolean on) {
		static final StreamCodec<RegistryFriendlyByteBuf, Entry> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Entry::key, ItemStack.OPTIONAL_STREAM_CODEC, Entry::icon, ComponentSerialization.STREAM_CODEC, Entry::name, ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list()), Entry::lines, ComponentSerialization.STREAM_CODEC, Entry::act, ByteBufCodecs.VAR_INT, Entry::price, ByteBufCodecs.VAR_INT, Entry::stars, ByteBufCodecs.BOOL, Entry::on, Entry::new);
	}
	/** {@code fresh}: se acaba de abrir; si no, solo se actualiza. {@code figure}: criatura que se enseña, o vacío. */
	public record View(int kind, boolean fresh, Component title, Component note, String figure, int rgb, int marks, List<Entry> list) implements CustomPacketPayload {
		public static final Type<View> TYPE = new Type<>(Potz.id("desk"));
		static final StreamCodec<RegistryFriendlyByteBuf, View> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, View::kind, ByteBufCodecs.BOOL, View::fresh, ComponentSerialization.STREAM_CODEC, View::title, ComponentSerialization.STREAM_CODEC, View::note, ByteBufCodecs.STRING_UTF8, View::figure, ByteBufCodecs.INT, View::rgb, ByteBufCodecs.VAR_INT, View::marks, Entry.CODEC.apply(ByteBufCodecs.list()), View::list, View::new);
		@Override public Type<View> type() { return TYPE; }
	}
	/** Pulsar una opción; "" pide la lista otra vez y "x" avisa de que se cerró. */
	public record Press(String key) implements CustomPacketPayload {
		public static final Type<Press> TYPE = new Type<>(Potz.id("desk_press"));
		static final StreamCodec<RegistryFriendlyByteBuf, Press> CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(64), Press::key, Press::new);
		@Override public Type<Press> type() { return TYPE; }
	}

	private static final Map<UUID, Desk> OPEN = new HashMap<>();
	private static final double REACH = 10;
	private final int kind; private final Component title; private final String figure; private final int rgb; private final Consumer<Desk> fill; private final ServerLevel level; private final Vec3 at;
	private final List<Entry> list = new ArrayList<>(); private final Map<String, Consumer<ServerPlayer>> acts = new HashMap<>(); Component note = Component.empty();

	private Desk(ServerPlayer p, int kind, Component title, String figure, int rgb, Consumer<Desk> fill) { this.kind = kind; this.title = title; this.figure = figure; this.rgb = rgb; this.fill = fill; this.level = p.level(); this.at = p.position(); }

	static void open(ServerPlayer p, int kind, Component title, String figure, int rgb, Consumer<Desk> fill) { Desk d = new Desk(p, kind, title, figure, rgb, fill); OPEN.put(p.getUUID(), d); d.send(p, true); }
	static void close(ServerPlayer p) { if (OPEN.remove(p.getUUID()) != null && ServerPlayNetworking.canSend(p, View.TYPE)) ServerPlayNetworking.send(p, new View(CLOSED, false, Component.empty(), Component.empty(), "", 0, 0, List.of())); }
	/** Lo que tiene abierto ese jugador, o null. */
	public static Desk of(ServerPlayer p) { return OPEN.get(p.getUUID()); }
	public List<Entry> list() { return this.list; }

	void add(Entry e, Consumer<ServerPlayer> act) { this.list.add(e); if (act != null) this.acts.put(e.key, act); }
	View view(ServerPlayer p, boolean fresh) { this.list.clear(); this.acts.clear(); this.fill.accept(this); return new View(this.kind, fresh, this.title, this.note, this.figure, this.rgb, Gear.have(p, Content.item("hunter_mark")), List.copyOf(this.list)); }
	private void send(ServerPlayer p, boolean fresh) { View v = this.view(p, fresh); if (ServerPlayNetworking.canSend(p, View.TYPE)) ServerPlayNetworking.send(p, v); }

	/** @return falso si esa opción no estaba sobre la mesa. */
	public static boolean press(ServerPlayer p, String key) {
		Desk d = OPEN.get(p.getUUID()); if (d == null) return false; if (key.equals("x")) { OPEN.remove(p.getUUID()); return true; }
		if (!p.isAlive() || p.isSpectator() || Revive.down(p) || p.level() != d.level || p.position().distanceTo(d.at) > REACH) { close(p); return false; }
		Consumer<ServerPlayer> act = key.isEmpty() ? null : d.acts.get(key); if (act != null) act.accept(p); else if (!key.isEmpty()) deny(p); if (OPEN.get(p.getUUID()) == d) d.send(p, false); return act != null;
	}

	static void register() {
		PayloadTypeRegistry.clientboundPlay().register(View.TYPE, View.CODEC); PayloadTypeRegistry.serverboundPlay().register(Press.TYPE, Press.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Press.TYPE, (o, c) -> press(c.player(), o.key)); ServerPlayConnectionEvents.DISCONNECT.register((h, s) -> OPEN.remove(h.player.getUUID()));
	}

	static Component t(String key, Object... a) { return Component.translatable(key, a); }
	static void deny(ServerPlayer p) { p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_NO, net.minecraft.sounds.SoundSource.PLAYERS, .5f, 1); }
}
