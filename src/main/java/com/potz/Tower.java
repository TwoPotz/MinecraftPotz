package com.potz;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** La Torre sin Fin: pisos cada vez más duros en su propia dimensión, un jefe cada cinco y una regla distinta en cada uno. */
public final class Tower {
	public static final ResourceKey<Level> DIM = ResourceKey.create(Registries.DIMENSION, Potz.id("endless_tower"));
	static final int Y = 100, R = 20;
	/** Regla del piso. Las tres primeras plantas no tienen. */
	public enum Rule { NONE, NO_HEAL, GLASS, SWARM, GIANTS, DARK, LIGHT, STORM, FROST }
	private static final List<Run> RUNS = new ArrayList<>();
	private static int next;
	private Tower() { }

	public static boolean in(Level l) { return l.dimension() == DIM; }
	public static int active() { return RUNS.size(); }
	static Run of(Player p) { for (Run r : RUNS) if (r.party.contains(p.getUUID())) return r; return null; }
	/** Multiplicador del piso de cristal: se pega y se recibe más. */
	static double edge(ServerPlayer p, boolean dealing) { if (!in(p.level())) return 1; Run r = of(p); return r != null && r.fighting && r.rule == Rule.GLASS ? 1.35 : 1; }

	/** Llave: reúne a quien esté a menos de 12 bloques y sube. */
	public static final class Key extends Item {
		public Key(Properties p) { super(p); }
		@Override public InteractionResult use(Level level, Player who, InteractionHand hand) {
			if (!(who instanceof ServerPlayer p)) return InteractionResult.SUCCESS; if (Realms.of(level) >= 0 || in(level)) return InteractionResult.FAIL; int best = Quests.count(p, "tower:best") / 10 * 10;
			Desk.open(p, Desk.CARDS, Component.translatable("potz.ui.tower"), "", 0xA070F0, d -> { d.note = Component.empty().append(Desk.t("potz.ui.tower.best", Quests.count(p, "tower:best"))).append(" · ").append(Desk.t("potz.rank.party"));
				for (int f = Math.max(0, best - 60); f <= best; f += 10) { int from = f; d.add(new Desk.Entry("f" + f, new ItemStack(f == 0 ? Items.OAK_DOOR : Items.IRON_DOOR), Desk.t("potz.tower.floor", f + 1), best > 0 ? List.of() : List.of(Desk.t("potz.tower.rules1"), Desk.t("potz.tower.rules2"), Desk.t("potz.tower.rules3")), Desk.t("potz.desk.enter"), 0, Herald.floor(f + 1), true), q -> { if (!Gear.pay(q, Map.of(Content.item("tower_key"), 1))) { Desk.deny(q); return; } Desk.close(q); start(q, from); }); } }); return InteractionResult.SUCCESS;
		}
	}
	/** Umbral entre pisos. */
	public static final class Gate extends Block {
		public Gate(BlockBehaviour.Properties p) { super(p); }
		@Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player who, BlockHitResult h) {
			if (who instanceof ServerPlayer p && in(l)) { Run r = of(p); if (r == null) Realms.leave(p, false); else Desk.open(p, Desk.CARDS, Component.translatable("potz.tower.clear", r.floor), "", 0xA070F0, d -> { d.add(new Desk.Entry("up", new ItemStack(Items.LADDER), Desk.t("potz.tower.up", r.floor + 1), List.of(Desk.t("potz.tower.up.hint")), Desk.t("potz.desk.climb"), 0, Herald.floor(r.floor + 1), true), q -> { Desk.close(q); if (!r.fighting) r.climb(); }); d.add(new Desk.Entry("out", new ItemStack(Items.OAK_DOOR), Desk.t("potz.tower.out"), List.of(Desk.t("potz.tower.out.hint")), Desk.t("potz.desk.leave"), 0, 0, true), q -> { Desk.close(q); r.drop(q); }); }); } return InteractionResult.SUCCESS;
		}
	}

	/** @param from pisos ya superados por los que no se vuelve a pasar. */
	public static Run start(ServerPlayer p, int from) {
		ServerLevel l = p.level().getServer().getLevel(DIM); if (l == null) return null; List<ServerPlayer> party = p.level().getPlayers(q -> q.isAlive() && !q.isSpectator() && q.distanceTo(p) < 12 && of(q) == null); Run r = new Run(l, new BlockPos(next++ % 400 * 512 + 8, Y, 8), from); r.build(); int k = 0;
		for (ServerPlayer q : party) { r.party.add(q.getUUID()); Realms.remember(q); q.stopRiding(); double a = k++ * 1.2; q.teleport(new TeleportTransition(l, r.c.add(Math.cos(a) * 3, 0, Math.sin(a) * 3), Vec3.ZERO, 0, 0, TeleportTransition.PLAY_PORTAL_SOUND)); q.resetFallDistance(); } RUNS.add(r); r.climb(); return r;
	}

	// ---------------------------------------------------------------- arena
	private static final Block[][] LOOK = {{Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS, Blocks.LANTERN}, {Blocks.PACKED_ICE, Blocks.BLUE_ICE, Blocks.POLISHED_DIORITE, Blocks.SEA_LANTERN}, {Blocks.SMOOTH_SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.CHISELED_SANDSTONE, Blocks.GLOWSTONE}, {Blocks.PRISMARINE_BRICKS, Blocks.DARK_PRISMARINE, Blocks.PRISMARINE, Blocks.SEA_LANTERN},
		{Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES, Blocks.CHISELED_DEEPSLATE, Blocks.SOUL_LANTERN}, {Blocks.NETHER_BRICKS, Blocks.CRACKED_NETHER_BRICKS, Blocks.CHISELED_NETHER_BRICKS, Blocks.SHROOMLIGHT}, {Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.GILDED_BLACKSTONE, Blocks.CHISELED_POLISHED_BLACKSTONE, Blocks.SOUL_LANTERN}, {Blocks.PURPUR_BLOCK, Blocks.PURPUR_PILLAR, Blocks.END_STONE_BRICKS, Blocks.SEA_LANTERN}, {Blocks.QUARTZ_BRICKS, Blocks.QUARTZ_PILLAR, Blocks.GOLD_BLOCK, Blocks.SEA_LANTERN}};
	/** Plaza redonda con muro, ocho pilares y raíces de piedra que se pierden en el vacío. {@code look} elige los materiales. */
	static void arena(ServerLevel l, BlockPos o, int look) {
		Block[] b = LOOK[Math.floorMod(look, LOOK.length)]; int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
		for (int x = -R - 2; x <= R + 2; x++) for (int z = -R - 2; z <= R + 2; z++) { double d = Math.sqrt(x * x + z * z), a = Math.atan2(z, x); if (d > R + 1.5) continue; boolean ring = Math.abs(d - 7) < .6 || Math.abs(d - 14) < .6, ray = d > 7 && d < 14 && Math.abs(Math.sin(a * 4)) < .09, wall = d > R;
			for (int y = 1; y < 12; y++) if (!wall) l.setBlock(o.offset(x, y - 1, z), Blocks.AIR.defaultBlockState(), flags); l.setBlock(o.offset(x, -1, z), (ring || ray ? b[2] : l.getRandom().nextInt(5) == 0 ? b[1] : b[0]).defaultBlockState(), flags); l.setBlock(o.offset(x, -2, z), b[0].defaultBlockState(), flags);
			int deep = (int) (26 * Math.pow(1 - d / (R + 2.0), .8)) + (Math.floorMod(x * 31 + z * 17, 5)); for (int y = 3; y < deep; y++) if (d > 3) { if (y > 6 && d < 12 && y < deep - 3) continue; l.setBlock(o.offset(x, -y, z), b[y % 7 == 0 ? 2 : 0].defaultBlockState(), flags); }
			if (wall) for (int y = 0; y < 4; y++) l.setBlock(o.offset(x, y, z), b[y == 3 ? 2 : 0].defaultBlockState(), flags); }
		for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4 + .39; int x = (int) Math.round(Math.cos(a) * 17), z = (int) Math.round(Math.sin(a) * 17); for (int y = 0; y < 9; y++) l.setBlock(o.offset(x, y, z), b[y == 0 || y == 7 ? 2 : 1].defaultBlockState(), flags); BlockState lamp = b[3].defaultBlockState(); l.setBlock(o.offset(x, 9, z), b[2].defaultBlockState(), flags); l.setBlock(o.offset(x, 10, z), lamp, flags); }
	}

	public static final class Run {
		final ServerLevel l; final BlockPos o; final Vec3 c; final java.util.Set<UUID> party = new java.util.HashSet<>(); final List<PotzMob> alive = new ArrayList<>(); final Map<UUID, Float> life = new HashMap<>(); public int floor; public boolean fighting; public Rule rule = Rule.NONE; int age, total, look = -1; PotzBoss boss;
		private final ServerBossEvent bar = new ServerBossEvent(UUID.randomUUID(), Component.empty(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
		Run(ServerLevel l, BlockPos o, int floor) { this.l = l; this.o = o; this.c = Vec3.atBottomCenterOf(o); this.floor = floor; }
		List<ServerPlayer> players() { List<ServerPlayer> r = new ArrayList<>(); for (ServerPlayer p : this.l.players()) if (this.party.contains(p.getUUID())) r.add(p); return r; }
		public List<PotzMob> foes() { return this.alive; }
		void build() { int k = this.floor / 5; if (k != this.look) { arena(this.l, this.o, k); this.look = k; } }

		void climb() {
			this.floor++; this.build(); this.l.setBlockAndUpdate(this.o, Blocks.AIR.defaultBlockState()); this.fighting = true; this.age = 0; this.life.clear(); var rnd = this.l.getRandom(); int f = this.floor, tier = Math.min(4, f / 8), n = Math.max(1, this.players().size()); boolean lord = f % 5 == 0; this.rule = f < 4 ? Rule.NONE : Rule.values()[1 + rnd.nextInt(Rule.values().length - 1)]; if (lord && (this.rule == Rule.SWARM || this.rule == Rule.GIANTS)) this.rule = Rule.GLASS;
			double hp = .05 * f + .5 * (n - 1) * (lord ? 0 : 1), dmg = .035 * f; if (this.rule == Rule.SWARM) hp -= .4; if (this.rule == Rule.GIANTS) { hp += 1.2; dmg += .25; }
			if (lord) { int rank = Math.min(9, f / 5 - 1); List<Ruins.Site> ok = Ruins.ALL.stream().filter(s -> s.rank() == rank).toList(); this.boss = Siege.event(this.l, ok.get(rnd.nextInt(ok.size())).boss(), this.c.add(0, .1, 8), this.c); if (this.boss != null) { this.boss.over = Math.max(0, f - 50) * .02; this.alive.add(this.boss); } }
			else { List<Horde.Band> ok = Horde.BANDS.stream().filter(b -> b.tier() <= tier && b.tier() >= tier - 1).toList(); Horde.Band b = ok.get(rnd.nextInt(ok.size())); int q = Math.min(16, 5 + f / 6 + 2 * (n - 1)); if (this.rule == Rule.SWARM) q = q * 8 / 5; if (this.rule == Rule.GIANTS) q = Math.max(2, q / 3);
				for (int i = 0; i < q; i++) { double a = i * 6.283 / q; PotzMob m = Horde.make(this.l, b.mobs().get(rnd.nextInt(b.mobs().size())), this.c.add(Math.cos(a) * 12, .1, Math.sin(a) * 12), false); if (m == null) continue; tune(m, Attributes.MAX_HEALTH, hp); tune(m, Attributes.ATTACK_DAMAGE, dmg); if (this.rule == Rule.GIANTS) tune(m, Attributes.SCALE, .5); m.setHealth(m.getMaxHealth()); this.alive.add(m); } }
			this.total = Math.max(1, this.alive.size()); this.bar.setName(Component.translatable("potz.horde.tower", this.floor, Herald.floor(this.floor))); for (ServerPlayer p : this.players()) { this.bar.addPlayer(p); Herald.show(p, lord ? Herald.HORDE : Herald.PLACE, Component.translatable("potz.ui.tower"), Component.translatable("potz.tower.floor", f), this.rule == Rule.NONE && this.boss != null ? Component.translatable("potz.sign.boss", this.boss.getType().getDescription()) : Component.translatable("potz.tower.rule." + this.rule.name().toLowerCase(java.util.Locale.ROOT)), Herald.floor(f), lord ? 0xFF4A38 : 0xA070F0, new ItemStack(Content.item("tower_key"))); } Fx.sound(this.l, this.c, lord ? SoundEvents.WITHER_SPAWN : SoundEvents.RAID_HORN.value(), 3, .8f);
		}
		private static void tune(PotzMob m, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double v) { var i = m.getAttribute(a); if (i != null && v != 0) i.addPermanentModifier(new AttributeModifier(Potz.id("tower"), Math.max(-.8, v), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)); }

		private boolean tick() {
			List<ServerPlayer> ps = this.players(); this.age++; if (ps.isEmpty()) { if (this.age % 20 == 0 && this.party.stream().noneMatch(u -> this.l.getServer().getPlayerList().getPlayer(u) != null)) { this.close(); return true; } if (this.age > 400) { this.close(); return true; } return false; }
			for (ServerPlayer p : ps) if (p.getY() < Y - 12 || p.position().distanceTo(this.c) > R + 16) { p.teleportTo(this.c.x, this.c.y, this.c.z - 6); p.setDeltaMovement(Vec3.ZERO); p.resetFallDistance(); p.hurtServer(this.l, Fx.ruin(this.l, null), 6); }
			if (!this.fighting) return false; this.alive.removeIf(m -> !m.isAlive() || m.isRemoved());
			if (this.age % 20 == 0) for (PotzMob m : this.alive) { if (m.getY() < Y - 8 || m.position().distanceTo(this.c) > R + 8) m.teleportTo(this.c.x, this.c.y, this.c.z); if (m.getTarget() == null || !m.getTarget().isAlive()) m.setTarget(ps.get(this.l.getRandom().nextInt(ps.size()))); }
			this.rules(ps); this.bar.setProgress(Math.clamp(this.boss != null && this.boss.isAlive() ? this.boss.getHealth() / this.boss.getMaxHealth() : (float) this.alive.size() / this.total, 0, 1)); if (this.alive.isEmpty()) this.won(ps); return false;
		}
		private void rules(List<ServerPlayer> ps) {
			var rnd = this.l.getRandom(); switch (this.rule) {
				case NO_HEAL -> { for (ServerPlayer p : ps) { float was = this.life.getOrDefault(p.getUUID(), p.getHealth()); if (p.getHealth() > was) p.setHealth(was); this.life.put(p.getUUID(), p.getHealth()); } }
				case DARK -> { if (this.age % 40 == 0) for (ServerPlayer p : ps) Fx.effect(p, MobEffects.DARKNESS, 70, 0); }
				case LIGHT -> { if (this.age % 40 == 0) for (ServerPlayer p : ps) { Fx.effect(p, MobEffects.JUMP_BOOST, 60, 3); Fx.effect(p, MobEffects.SLOW_FALLING, 60, 0); } }
				case STORM -> { if (this.age % 70 == 0 && !this.alive.isEmpty()) { PotzMob by = this.alive.getFirst(); for (ServerPlayer p : ps) Fx.zone(this.l, by, Fx.ground(this.l, p.position().add(0, 1, 0)), 2.8, 30, 0x80d8ff, 8 + this.floor * .4, 3, t -> { }); } }
				case FROST -> { for (ServerPlayer p : ps) if (!p.isSprinting() && p.getDeltaMovement().horizontalDistanceSqr() < .004) p.setTicksFrozen(Math.min(300, p.getTicksFrozen() + 4)); }
				default -> { } }
		}
		private void won(List<ServerPlayer> ps) {
			this.fighting = false; this.boss = null; this.bar.removeAllPlayers(); int f = this.floor, tier = Math.min(4, f / 8); this.l.setBlockAndUpdate(this.o, Content.block("tower_gate").defaultBlockState()); Fx.sound(this.l, this.c, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 2, 1.1f); Vfx.pillar(this.l, this.c, 1.2, 24, 0xc080ff, 0xffffff, 60);
			for (ServerPlayer p : ps) { if (!p.isAlive()) continue; Quests.atLeast(p, "tower:best", f); Quests.bump(p, "floors:*", 1); p.heal(p.getMaxHealth() * .35f); p.setTicksFrozen(0); p.giveExperiencePoints(30 + 14 * f); Gear.give(p, "hunter_mark", 1 + f / 6); if (f % 2 == 0) Gear.give(p, Content.RAW[tier], 3 + tier);
				if (f % 5 == 0) { Gear.give(p, "hunter_mark", 4); Gear.give(p, Content.TIERS[tier] + "_ingot", 3 + tier); Gear.give(p, "vital_elixir", 2); } if (f % 10 == 0) { Gear.give(p, "ascension_core", 1 + f / 30); p.sendSystemMessage(Component.translatable("potz.tower.check", f).withStyle(ChatFormatting.GOLD)); } Herald.show(p, Herald.WON, Component.translatable("potz.ui.tower"), Component.translatable("potz.tower.clear", f), Component.translatable("potz.tower.gate"), 0, 0xFFD868, new ItemStack(Content.item("tower_key"))); }
		}
		/** Saca a un jugador de la Torre. */
		void drop(ServerPlayer p) { this.party.remove(p.getUUID()); this.bar.removePlayer(p); if (in(p.level())) Realms.leave(p, false); if (this.party.isEmpty()) { this.close(); RUNS.remove(this); } }
		private void close() { this.bar.removeAllPlayers(); for (PotzMob m : this.alive) m.discard(); this.alive.clear(); }
	}

	/** Caer aquí no mata: la Torre te expulsa con tus cosas. Vale también para el Trono del Origen. */
	private static boolean spare(ServerPlayer p) {
		if (!in(p.level()) || Revive.totem(p)) return false; p.setHealth(p.getMaxHealth() * .5f); p.removeAllEffects(); p.clearFire(); p.setTicksFrozen(0); Run r = of(p); int f = r == null ? 0 : r.floor; if (r != null) r.drop(p); else Realms.leave(p, true); Fx.effect(p, MobEffects.RESISTANCE, 60, 4); Realms.title(p, Component.translatable("potz.tower.fell").withStyle(ChatFormatting.RED), r == null ? Component.translatable("potz.origin.fell") : Component.translatable("potz.tower.fell.hint", f), 5, 70, 20); return true;
	}

	static void register() {
		ServerTickEvents.END_SERVER_TICK.register(s -> { if (!RUNS.isEmpty()) for (Run r : List.copyOf(RUNS)) if (r.tick()) RUNS.remove(r); });
		ServerLivingEntityEvents.ALLOW_DEATH.register((e, src, amount) -> !(e instanceof ServerPlayer p) || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !spare(p));
		// quien aparece aquí sin partida (cerró el servidor a mitad) vuelve a donde estaba
		Quests.onPlayerSecond(p -> { if (in(p.level()) && !p.isCreative() && !p.isSpectator() && of(p) == null && !Origin.guest(p)) Realms.leave(p, false); });
		PlayerBlockBreakEvents.BEFORE.register((l, p, pos, s, be) -> !in(l) || p.isCreative());
		UseBlockCallback.EVENT.register((p, l, hand, hit) -> { if (!in(l) || p.isCreative()) return InteractionResult.PASS; if (l.getBlockState(hit.getBlockPos()).is(Content.block("tower_gate"))) return InteractionResult.PASS; var i = p.getItemInHand(hand).getItem(); return i instanceof net.minecraft.world.item.BlockItem || i instanceof net.minecraft.world.item.BucketItem || i instanceof net.minecraft.world.item.EndCrystalItem || i instanceof net.minecraft.world.item.FlintAndSteelItem || i instanceof net.minecraft.world.item.FireChargeItem ? InteractionResult.FAIL : InteractionResult.PASS; });
	}
	static void clear() { RUNS.clear(); }
}
