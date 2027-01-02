package com.potz;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Entradas a las ventanas: la tecla K, {@code /potz} y la Forja de las Ruinas. */
public final class Hub {
	/** Páginas: la cruz de entrada y una en cada dirección. */
	public static final int HOME = 0, TALENTS = 1, GEAR = 2, PATH = 3, CONTRACTS = 4;
	/** Lo que pide el cliente. */
	public static final int OPEN = 0, REFRESH = 1, LEARN = 2, FORGET = 3, CLAIM = 4, TAKE = 5, WEAR = 6, PIN = 7;
	public record Act(int what, int a, int b) implements CustomPacketPayload {
		public static final Type<Act> TYPE = new Type<>(Potz.id("hub")); static final StreamCodec<RegistryFriendlyByteBuf, Act> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Act::what, ByteBufCodecs.VAR_INT, Act::a, ByteBufCodecs.VAR_INT, Act::b, Act::new); @Override public Type<Act> type() { return TYPE; }
	}
	/** {@code mob}: la presa, o vacío; {@code where} y {@code when}: claves de dónde y cuándo sale; {@code raw} y {@code xp}: lo que paga aparte de las marcas. */
	public record Job(String kind, Component text, ItemStack icon, int have, int need, int marks, boolean paid, String mob, String where, String when, ItemStack raw, int xp) {
		static final StreamCodec<RegistryFriendlyByteBuf, Job> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Job::kind, ComponentSerialization.STREAM_CODEC, Job::text, ItemStack.OPTIONAL_STREAM_CODEC, Job::icon, ByteBufCodecs.VAR_INT, Job::have, ByteBufCodecs.VAR_INT, Job::need, ByteBufCodecs.VAR_INT, Job::marks, ByteBufCodecs.BOOL, Job::paid, ByteBufCodecs.STRING_UTF8, Job::mob, ByteBufCodecs.STRING_UTF8, Job::where, ByteBufCodecs.STRING_UTF8, Job::when, ItemStack.OPTIONAL_STREAM_CODEC, Job::raw, ByteBufCodecs.VAR_INT, Job::xp, Job::new);
		public boolean ready() { return !this.paid && this.have >= this.need; }
	}
	/** Todo lo que pinta el Refugio. {@code page}: la que se abre, o -1 si solo se actualiza. {@code dawn}: ticks hasta los encargos nuevos. {@code next}: siguiente ruina, o -1. */
	public record View(int page, int free, List<Integer> levels, List<ItemStack> worn, Map<String, Double> stats, List<Job> jobs, int dawn, int tower, int won, int next, int marks) implements CustomPacketPayload {
		public static final Type<View> TYPE = new Type<>(Potz.id("lodge"));
		static final StreamCodec<RegistryFriendlyByteBuf, View> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, View::page, ByteBufCodecs.VAR_INT, View::free, ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), View::levels, ItemStack.OPTIONAL_LIST_STREAM_CODEC, View::worn, ByteBufCodecs.map(n -> new java.util.TreeMap<>(), ByteBufCodecs.STRING_UTF8, ByteBufCodecs.DOUBLE), View::stats, Job.CODEC.apply(ByteBufCodecs.list()), View::jobs, ByteBufCodecs.VAR_INT, View::dawn, ByteBufCodecs.VAR_INT, View::tower, ByteBufCodecs.VAR_INT, View::won, ByteBufCodecs.VAR_INT, View::next, ByteBufCodecs.VAR_INT, View::marks, View::new);
		@Override public Type<View> type() { return TYPE; }
		/** Nivel del nodo {@code i} de la rama {@code b}. */
		public int level(int b, int i) { int k = i; for (int j = 0; j < b; j++) k += Systems.TALENTS.get(j).nodes().size(); return this.levels.get(k); }
		public int spent(int b) { int n = 0; for (int i = 0; i < Systems.TALENTS.get(b).nodes().size(); i++) n += this.level(b, i); return n; }
	}
	/** Puntos que hay que llevar gastados en la rama para abrir ese talento. */
	public static int gate(int i) { return Talents.gate(i); }

	static View view(ServerPlayer p, int page) {
		List<Integer> lv = new ArrayList<>(); for (Systems.Branch b : Systems.TALENTS) for (Systems.Node n : b.nodes()) lv.add(Talents.level(p, n)); List<Job> jobs = new ArrayList<>(); List<Contracts.Task> l = Contracts.today(p);
		for (int i = 0; i < l.size(); i++) { Contracts.Task c = l.get(i); String mob = c.kind().equals("hunt") ? c.key().substring(5) : ""; jobs.add(new Job(c.kind(), c.text(), new ItemStack(switch (c.kind()) { case "hunt" -> Content.item(c.key().substring(5) + "_spawn_egg"); case "boss" -> Content.item("altar_core"); case "horde" -> Content.item("horde_horn"); case "spawner" -> Items.SPAWNER; case "forge" -> Content.item("ruin_forge"); case "tower" -> Content.item("tower_key"); default -> Items.IRON_SWORD; }), Contracts.progress(p, i), c.n(), c.marks(), Contracts.paid(p, i), mob, mob.isEmpty() ? "" : Contracts.where(mob), mob.isEmpty() ? "" : Contracts.when(mob), Contracts.raw(p), Contracts.xp(p))); }
		int won = 0; for (Ruins.Site s : Ruins.ruins()) if (Quests.count(p, "kill:" + s.boss()) > 0) won++; int next = Ruins.ruins().stream().filter(s -> Quests.count(p, "kill:" + s.boss()) == 0).min(java.util.Comparator.comparingInt(Ruins.Site::rank)).map(Ruins.Site::index).orElse(-1);
		int dawn = 24000 - (int) (p.level().getServer().overworld().getOverworldClockTime() % 24000); return new View(page, Talents.earned(p) - Talents.spent(p), lv, Trinkets.worn(p), Stats.all(p), jobs, dawn, Quests.count(p, "tower:best"), won, next, Gear.have(p, Content.item("hunter_mark")));
	}
	/** Abre el Refugio por una página concreta. */
	public static void show(ServerPlayer p, int page) { if (ServerPlayNetworking.canSend(p, View.TYPE)) ServerPlayNetworking.send(p, view(p, page)); }
	/** El servidor decide: cada petición se comprueba entera. @return falso si no se puede. */
	static boolean act(ServerPlayer p, int what, int a, int b) {
		if (!p.isAlive() || p.isSpectator() || Revive.down(p)) return false;
		switch (what) {
			case OPEN, REFRESH -> { return true; }
			case LEARN -> { return a >= 0 && a < Systems.TALENTS.size() && b >= 0 && b < Systems.TALENTS.get(a).nodes().size() && Talents.learn(p, Systems.TALENTS.get(a), b); }
			case FORGET -> { if (Talents.spent(p) == 0 || !Gear.pay(p, Map.of(Content.item("hunter_mark"), 10))) return false; Talents.forget(p); return true; }
			case CLAIM -> { return a >= 0 && a < 3 && Contracts.claim(p, a); }
			case TAKE -> { if (a < 0 || a >= Trinkets.SLOTS.size()) return false; ItemStack was = Trinkets.worn(p).get(a); if (was.isEmpty()) return false; Trinkets.put(p, a, ItemStack.EMPTY); Gear.give(p, was.copy()); return true; }
			case WEAR -> { if (a < 0 || a >= p.getInventory().getContainerSize()) return false; ItemStack s = p.getInventory().getItem(a); if (s.isEmpty()) return false; ItemStack old = Trinkets.wear(p, s.copyWithCount(1)); if (old == null) return false; s.shrink(1); if (!old.isEmpty()) Gear.give(p, old.copy()); return true; }
			case PIN -> { if (a < 0 || a > 2 || Contracts.paid(p, a)) return false; Quests.set(p, "pin:" + a, Quests.count(p, "pin:" + a) > 0 ? 0 : 1); return true; }
			default -> { return false; }
		}
	}
	private Hub() { }

	public static final class Forge extends Block {
		public Forge(BlockBehaviour.Properties p) { super(p); }
		@Override protected InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.Level l, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player who, net.minecraft.world.phys.BlockHitResult h) { if (who instanceof net.minecraft.server.level.ServerPlayer p) Menus.forge(p); return InteractionResult.SUCCESS; }
	}

	static void register() {
		Tune.register(); PayloadTypeRegistry.clientboundPlay().register(View.TYPE, View.CODEC); PayloadTypeRegistry.serverboundPlay().register(Act.TYPE, Act.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Act.TYPE, (o, c) -> { boolean ok = act(c.player(), o.what, o.a, o.b); if (!ok && o.what > REFRESH) Desk.deny(c.player()); if (ok || o.what > REFRESH) show(c.player(), o.what == OPEN ? HOME : -1); });
		CommandRegistrationCallback.EVENT.register((d, ctx, env) -> d.register(Commands.literal("potz")
			.then(Commands.literal("menu").executes(c -> { show(c.getSource().getPlayerOrException(), HOME); return 1; }))
			.then(Commands.literal("settings").executes(c -> { Tune.show(c.getSource().getPlayerOrException(), true); return 1; }))
			.then(Commands.literal("reload").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).executes(c -> { String e = Config.load(); if (e != null) { c.getSource().sendFailure(Component.translatable("potz.reload.bad", e)); return 0; } c.getSource().sendSuccess(() -> Component.translatable("potz.reload.ok"), true); for (ServerPlayer p : c.getSource().getServer().getPlayerList().getPlayers()) Tune.show(p, false); return 1; }))
			.then(Commands.literal("event").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("kind", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(java.util.List.of("none", "blood", "eclipse", "stars"), b)).executes(c -> {
				String k = StringArgumentType.getString(c, "kind"); for (Omen.Kind o : Omen.Kind.values()) if (o.name().equalsIgnoreCase(k)) { Omen.begin(c.getSource().getServer(), o); return 1; } c.getSource().sendFailure(Component.literal(k + "?")); return 0; })))));
	}
}
