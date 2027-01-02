package com.potz;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/** Misiones. Los contadores son globales por jugador: lo hecho antes de desbloquear una misión también cuenta. */
public final class Quests {
	public record Reward(Identifier item, int count) { }
	public record Quest(String id, int chapter, String type, String target, int count, Identifier icon, List<Reward> rewards, int xp, List<String> requires) { }
	/** Contadores y misiones reclamadas. Inmutable: cada cambio crea otra para que la sincronización lo detecte. */
	public record Progress(Map<String, Integer> counters, Set<String> claimed) {
		public static final Progress EMPTY = new Progress(Map.of(), Set.of());
		static final Codec<Progress> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.unboundedMap(Codec.STRING, Codec.INT).fieldOf("counters").forGetter(Progress::counters), Codec.STRING.listOf().<Set<String>>xmap(Set::copyOf, List::copyOf).fieldOf("claimed").forGetter(Progress::claimed)).apply(i, Progress::new));
		static final StreamCodec<RegistryFriendlyByteBuf, Progress> STREAM = StreamCodec.composite(ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT), p -> new HashMap<>(p.counters), ByteBufCodecs.collection(HashSet::new, ByteBufCodecs.STRING_UTF8), p -> new HashSet<>(p.claimed), Progress::new);
		public int get(String key) { return this.counters.getOrDefault(key, 0); }
	}
	/** Fija o suelta una misión en pantalla. */
	public record Pin(String id) implements CustomPacketPayload {
		public static final Type<Pin> TYPE = new Type<>(Potz.id("pin"));
		static final StreamCodec<RegistryFriendlyByteBuf, Pin> CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(64), Pin::id, Pin::new);
		@Override public Type<Pin> type() { return TYPE; }
	}
	/** Cuántas misiones se pueden llevar fijadas, encargos aparte. */
	public static final int PINS = 3;
	static boolean pin(ServerPlayer p, String id) { if (!ALL.containsKey(id)) return false; boolean on = count(p, "pin:" + id) > 0; if (!on && (of(p).claimed().contains(id) || ALL.keySet().stream().filter(k -> count(p, "pin:" + k) > 0).count() >= PINS)) return false; set(p, "pin:" + id, on ? 0 : 1); return true; }
	/** Petición de reclamar una misión; "*" reclama todas las listas. */
	public record Claim(String id) implements CustomPacketPayload {
		public static final Type<Claim> TYPE = new Type<>(Potz.id("claim"));
		static final StreamCodec<RegistryFriendlyByteBuf, Claim> CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(64), Claim::id, Claim::new);
		@Override public Type<Claim> type() { return TYPE; }
	}

	public static final Map<String, Quest> ALL = load();
	public static final AttachmentType<Progress> PROGRESS = AttachmentRegistry.create(Potz.id("quests"), b -> b.persistent(Progress.CODEC).copyOnDeath().initializer(() -> Progress.EMPTY).syncWith(Progress.STREAM, AttachmentSyncPredicate.targetOnly()));
	private static final List<Consumer<ServerPlayer>> EACH_SECOND = new ArrayList<>();
	private static final Map<ServerPlayer, Set<String>> TOLD = new WeakHashMap<>();
	private static final Map<ServerPlayer, Integer> INSIDE = new WeakHashMap<>();

	private Quests() { }

	private static Map<String, Quest> load() {
		Map<String, Quest> m = new LinkedHashMap<>();
		try (var in = new InputStreamReader(Quests.class.getResourceAsStream("/potz/quests.json"), StandardCharsets.UTF_8)) {
			for (JsonElement e : JsonParser.parseReader(in).getAsJsonArray()) {
				JsonObject o = e.getAsJsonObject(); List<Reward> r = new ArrayList<>(); for (JsonElement x : o.getAsJsonArray("rewards")) r.add(new Reward(Identifier.parse(x.getAsJsonObject().get("item").getAsString()), x.getAsJsonObject().get("count").getAsInt()));
				List<String> q = new ArrayList<>(); for (JsonElement x : (JsonArray) o.get("requires")) q.add(x.getAsString());
				m.put(o.get("id").getAsString(), new Quest(o.get("id").getAsString(), o.get("chapter").getAsInt(), o.get("type").getAsString(), o.get("target").getAsString(), o.get("count").getAsInt(), Identifier.parse(o.get("icon").getAsString()), List.copyOf(r), o.get("xp").getAsInt(), List.copyOf(q)));
			}
		} catch (Exception e) { throw new IllegalStateException("quests.json", e); }
		return m;
	}

	// ---------------------------------------------------------------- lectura (cliente y servidor)
	public static Progress of(Player p) { return p.getAttachedOrElse(PROGRESS, Progress.EMPTY); }
	public static int count(Player p, String key) { return of(p).get(key); }
	public static String key(Quest q) { return q.type().equals("boss_time") ? "time:" + q.target() : q.type() + ":" + q.target(); }
	public static boolean unlocked(Progress p, Quest q) { return p.claimed().containsAll(q.requires()); }
	public static boolean done(Progress p, Quest q) { int n = p.get(key(q)); return q.type().equals("boss_time") ? n > 0 && n <= q.count() : n >= q.count(); }
	public static boolean ready(Progress p, Quest q) { return !p.claimed().contains(q.id()) && unlocked(p, q) && done(p, q); }

	// ---------------------------------------------------------------- escritura
	static void set(ServerPlayer p, String key, int value) {
		Progress o = of(p); if (o.get(key) == value) return; Map<String, Integer> m = new HashMap<>(o.counters); m.put(key, value); p.setAttached(PROGRESS, new Progress(Map.copyOf(m), o.claimed)); tell(p);
	}
	public static void bump(ServerPlayer p, String key, int n) { set(p, key, count(p, key) + n); }
	public static void atLeast(ServerPlayer p, String key, int n) { if (count(p, key) < n) set(p, key, n); }

	private static void tell(ServerPlayer p) {
		Progress now = of(p); Set<String> told = TOLD.computeIfAbsent(p, k -> new HashSet<>());
		for (Quest q : ALL.values()) if (ready(now, q) && told.add(q.id())) { p.sendSystemMessage(Component.translatable("potz.quest.done", Component.translatable("quest.potz." + q.id())).withStyle(net.minecraft.ChatFormatting.GOLD)); p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, .6f, 1.6f); }
	}

	public static boolean claim(ServerPlayer p, String id) {
		if (id.equals("*")) { boolean any = false; for (Quest q : List.copyOf(ALL.values())) if (ready(of(p), q)) any |= claim(p, q.id()); return any; }
		Quest q = ALL.get(id); Progress o = of(p); if (q == null || !ready(o, q)) return false;
		Set<String> c = new HashSet<>(o.claimed); c.add(id); p.setAttached(PROGRESS, new Progress(o.counters, Set.copyOf(c))); set(p, "pin:" + id, 0);
		for (Reward r : q.rewards()) { int left = r.count(); var item = BuiltInRegistries.ITEM.getValue(r.item()); while (left > 0) { ItemStack s = new ItemStack(item, Math.min(left, item.getDefaultMaxStackSize())); left -= s.getCount(); if (!p.addItem(s)) p.drop(s, false, net.minecraft.util.Prediction.SERVER_ONLY); } }
		p.giveExperiencePoints(q.xp()); p.level().playSound(null, p.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, .5f, 1.3f);
		if (q.type().equals("kill") && q.count() == 1 && q.chapter() < 9 && id.startsWith("boss_")) p.sendSystemMessage(Component.translatable("potz.quest.new", Component.translatable("chapter.potz." + (q.chapter() + 1))).withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
		tell(p); return true;
	}

	static void onPlayerSecond(Consumer<ServerPlayer> c) { EACH_SECOND.add(c); }

	static void bossKilled(ServerPlayer p, String boss, int seconds) { bossKilled(p, boss, seconds, 0, false); }
	/** {@code event}: jefe de asedio o de Torre; suma como presa, no como ruina vencida. */
	static void bossKilled(ServerPlayer p, String boss, int seconds, int rank, boolean event) {
		bump(p, "bosses:*", 1); if (event) { bump(p, "kill:*", 1); return; } if (rank > 0) bump(p, "heroic:" + boss, 1); if (rank > 1) bump(p, "mythic:" + boss, 1); if (rank > 0) bump(p, (rank == 1 ? "heroic" : "mythic") + ":*", 1);
		bump(p, "kill:" + boss, 1); bump(p, "kill:*", 1); int best = count(p, "time:" + boss), s = Math.max(1, seconds); if (best == 0 || s < best) set(p, "time:" + boss, s);
	}

	private static int dungeonAt(ServerLevel l, BlockPos pos) {
		var s = l.structureManager().getStructureWithPieceAt(pos, TagKey.create(Registries.STRUCTURE, Potz.id("dungeons"))); return s.isValid() && s.getStructure() instanceof Worldgen.Dungeon d ? d.index : -1;
	}

	static void register() {
		PayloadTypeRegistry.serverboundPlay().register(Pin.TYPE, Pin.CODEC); ServerPlayNetworking.registerGlobalReceiver(Pin.TYPE, (c, ctx) -> { if (!pin(ctx.player(), c.id())) Desk.deny(ctx.player()); }); PayloadTypeRegistry.serverboundPlay().register(Claim.TYPE, Claim.CODEC); ServerPlayNetworking.registerGlobalReceiver(Claim.TYPE, (c, ctx) -> claim(ctx.player(), c.id()));
		ServerPlayerEvents.JOIN.register(p -> { if (count(p, "joined") == 0) { set(p, "joined", 1); p.addItem(new ItemStack(Content.item("quest_book"))); } });
		ServerLivingEntityEvents.AFTER_DEATH.register((e, src) -> {
			if (!(e instanceof PotzMob m) || e instanceof PotzBoss || e instanceof Companion || e instanceof Townsfolk) return; ServerPlayer p = src.getEntity() instanceof ServerPlayer q ? q : src.getEntity() instanceof Companion c ? c.owner() : null; if (p == null) return; if (p != src.getEntity() && !(src.getEntity() instanceof Echo)) bump(p, "pet_kill:*", 1);
		
			bump(p, "kill:" + m.spec.id(), 1); bump(p, "kill:*", 1); if (p != src.getEntity()) return; var w = BuiltInRegistries.ITEM.getKey(p.getMainHandItem().getItem()); if (w.getNamespace().equals(Potz.ID)) bump(p, "kill_with:" + w, 1);
		});
		PlayerBlockBreakEvents.AFTER.register((l, p, pos, s, be) -> { if (s.is(Blocks.SPAWNER) && p instanceof ServerPlayer sp && l instanceof ServerLevel sl) { int d = dungeonAt(sl, pos); if (d >= 0) { bump(sp, "spawner:" + Ruins.get(d).id(), 1); bump(sp, "spawner:*", 1); } } });
		Set<Identifier> wanted = new HashSet<>(); for (Quest q : ALL.values()) if (q.type().equals("item")) wanted.add(Identifier.parse(q.target()));
		ServerTickEvents.END_SERVER_TICK.register(server -> { for (ServerPlayer p : server.getPlayerList().getPlayers()) if ((p.tickCount + p.getId()) % 20 == 0 && p.isAlive()) {
			Map<Identifier, Integer> have = new HashMap<>(); var inv = p.getInventory(); for (int i = 0; i < inv.getContainerSize(); i++) { ItemStack s = inv.getItem(i); if (s.isEmpty()) continue; Identifier id = BuiltInRegistries.ITEM.getKey(s.getItem()); if (wanted.contains(id)) have.merge(id, s.getCount(), Integer::sum); }
			have.forEach((id, n) -> atLeast(p, "item:" + id, n));
			int d = Realms.of(p.level()) >= 0 ? -1 : dungeonAt(p.level(), p.blockPosition()); Integer was = INSIDE.put(p, d); if (d >= 0 && (was == null || was != d)) { atLeast(p, "visit:" + Ruins.get(d).id(), 1); Horde.ambush(p, d); Ruins.Site at = Ruins.get(d); Herald.place(p, at, Component.translatable(at.myth() ? "potz.sign.myth" : "potz.sign.ruin"), Component.translatable("dungeon.potz." + d), Component.translatable("potz.sign.boss", Component.translatable("entity.potz." + at.boss())), 0); p.level().playSound(null, p.blockPosition(), SoundEvents.AMBIENT_CAVE.value(), SoundSource.AMBIENT, 2, .6f); }
			for (var c : EACH_SECOND) c.accept(p);
		} });
	}
}
