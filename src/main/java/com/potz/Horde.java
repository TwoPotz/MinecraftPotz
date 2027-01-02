package com.potz;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Hordas por oleadas: de noche en el mundo, al irrumpir en una ruina y con el Cuerno de Horda. */
public final class Horde {
	/** Bandas con sentido: nombre (clave de idioma), nivel mínimo y criaturas; la última hace de capitana. */
	record Band(String id, int tier, List<String> mobs, String captain) { }
	private static Band b(String id, int tier, String mobs, String captain) { return new Band(id, tier, List.of(mobs.split(" ")), captain); }
	static final List<Band> BANDS = List.of(b("grave", 0, "crypt_stalker bone_reaver plague_rat", "grave_brute"), b("circus", 0, "marionette jester tin_soldier", "scarecrow"), b("swarm", 0, "broodling broodling amber_wasp", "weaver"), b("harvest", 0, "pumpkin_imp pumpkin_imp scarecrow", "candle_monk"),
		b("phalanx", 1, "hoplite spartoi satyr", "petrified"), b("winter", 1, "frost_knight frost_shade yeti", "ice_mammoth"), b("hunt", 1, "dire_wolf plumed_raptor ronin", "thorn_ent"), b("dunes", 1, "sand_wraith scarab star_acolyte", "sand_worm"),
		b("olympus", 2, "hoplite centaur stymphalian", "gladiator"), b("abyss", 2, "deep_diver storm_jelly drowned_sailor", "siren"), b("plague", 2, "plague_medic giant_leech plague_rat", "headsman"), b("thunder", 2, "storm_harpy gargoyle crystal_sentinel", "storm_golem"),
		b("inferno", 3, "ember_hound fire_djinn hell_knight", "basalt_giant"), b("blood", 3, "blood_bat crimson_mage empusa", "headsman"), b("oblivion", 4, "void_walker faceless paradox", "sculk_howler"), b("gambit", 4, "chess_pawn chess_pawn architect_drone", "chess_knight"));
	private static final List<Horde> ACTIVE = new ArrayList<>();
	private static final Set<String> AMBUSHED = new HashSet<>();

	private final ServerLevel level; private final ServerPlayer prey; private final Band band; private final int waves, tier; private final Vec3 home;
	private final List<PotzMob> alive = new ArrayList<>(); private int wave, total, pause = 60, idle;
	private final ServerBossEvent bar = new ServerBossEvent(UUID.randomUUID(), Component.empty(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);

	private Horde(ServerLevel level, ServerPlayer prey, Band band, int tier, int waves) { this.level = level; this.prey = prey; this.band = band; this.tier = tier; this.waves = waves; this.home = prey.position(); this.bar.setName(Component.translatable("horde.potz." + band.id)); }

	static void register() { ServerTickEvents.END_SERVER_TICK.register(s -> { ACTIVE.removeIf(Horde::tick); if (s.getTickCount() % 200 == 0) for (ServerPlayer p : s.getPlayerList().getPlayers()) roll(p); }); }
	static void clear() { ACTIVE.clear(); AMBUSHED.clear(); }
	public static int active() { return ACTIVE.size(); }

	/** De noche, cada jugador expuesto corre un 2% de riesgo cada 10 s: más o menos una horda cada noche y media. Las tres primeras noches son tranquilas. */
	private static void roll(ServerPlayer p) {
		ServerLevel l = p.level(); if (l.dimension() != Level.OVERWORLD || !l.isDarkOutside() || l.getOverworldClockTime() < 60000 || p.isCreative() || p.isSpectator() || !l.canSeeSky(p.blockPosition()) || l.getRandom().nextInt(50) != 0 || Ward.safe(p)) return;
		if (l.getRandom().nextDouble() < Config.get().horde_frequency * Config.crowding(l.getDifficulty())) start(p, -1);
	}

	/** Dificultad alcanzada por el jugador: crece con los jefes vencidos. */
	static int reach(ServerPlayer p) { int n = 0; for (Ruins.Site s : Ruins.ALL) if (Quests.count(p, "kill:" + s.boss()) > 0) n = Math.max(n, s.tier() + 1); return Math.min(4, n); }

	/** ¿Puede este jugador con criaturas de ese nivel? Pide el jefe del nivel anterior; a los niveles 1 y 2 también basta una buena armadura. */
	static boolean ready(ServerPlayer p, int tier) { return tier <= 0 || reach(p) >= Math.max(1, tier - 1) || tier <= 2 && p.getArmorValue() >= 12 + 3 * tier; }

	public static boolean start(ServerPlayer p, int band) {
		ServerLevel l = p.level(); if (l.getDifficulty() == Difficulty.PEACEFUL) return false; for (Horde h : ACTIVE) if (h.level == l && h.home.distanceTo(p.position()) < 120) return false;
		int t = reach(p); List<Band> ok = BANDS.stream().filter(x -> x.tier <= t && x.tier >= t - 1).toList(); Band b = band >= 0 ? BANDS.get(band) : ok.get(l.getRandom().nextInt(ok.size())); ACTIVE.add(new Horde(l, p, b, t, 3 + t / 2)); announce(l, p, b, t, 3 + t / 2); return true;
	}

	/** Primera entrada de la sesión a una ruina: sus habitantes salen en tromba. */
	static void ambush(ServerPlayer p, int site) {
		ServerLevel l = p.level(); if (p.isCreative() || l.getDifficulty() == Difficulty.PEACEFUL || !ready(p, Ruins.get(site).tier()) || !AMBUSHED.add(p.getUUID() + ":" + site)) return; Ruins.Site s = Ruins.get(site); if (s.mobs().isEmpty()) return;
		Fx.later(l, 200, () -> { if (!p.isAlive() || p.level() != l || ACTIVE.stream().anyMatch(h -> h.prey == p)) return; Band b = new Band("ambush", s.tier(), s.mobs(), s.mobs().getLast()); ACTIVE.add(new Horde(l, p, b, s.tier(), 2)); announce(l, p, b, s.tier(), 2); });
	}

	private static void announce(ServerLevel l, ServerPlayer p, Band b, int tier, int waves) { for (ServerPlayer q : l.getPlayers(q -> q.distanceTo(p) < 64)) { Herald.show(q, Herald.HORDE, Component.translatable("potz.sign.horde"), Component.translatable("horde.potz." + b.id), Component.translatable("potz.sign.waves", waves, Component.translatable("entity.potz." + b.captain)), Herald.tier(tier), 0xFF4A38, new ItemStack(Content.item(b.captain + "_spawn_egg"))); l.playSound(null, q.blockPosition(), SoundEvents.RAID_HORN.value(), net.minecraft.sounds.SoundSource.HOSTILE, 8, .7f); } }

	private boolean tick() {
		if (this.prey.isRemoved() || !this.prey.isAlive() || this.prey.level() != this.level || this.level.getDifficulty() == Difficulty.PEACEFUL || ++this.idle > 20 * 240) return this.end(false);
		this.alive.removeIf(m -> !m.isAlive() || m.isRemoved());
		if (this.level.getServer().getTickCount() % 10 == 0) { for (ServerPlayer p : List.copyOf(this.bar.getPlayers())) if (p.isRemoved() || p.level() != this.level || p.distanceTo(this.prey) >= 64) this.bar.removePlayer(p); for (ServerPlayer p : this.level.players()) if (p.distanceTo(this.prey) < 64) this.bar.addPlayer(p); for (PotzMob m : this.alive) { if (m.getTarget() == null) m.setTarget(this.prey); if (m.distanceTo(this.prey) > 60) { Vec3 q = this.spot(); if (q != null) m.teleportTo(q.x, q.y, q.z); } } }
		this.bar.setProgress(this.total == 0 ? 1 : Math.clamp((float) this.alive.size() / this.total, 0, 1));
		if (this.alive.size() > this.total / 5 || this.pause-- > 0) return false;
		if (this.wave >= this.waves) return this.alive.isEmpty() && this.end(true);
		this.wave++; this.pause = 80; this.bar.setName(Component.translatable("potz.horde.bar", Component.translatable("horde.potz." + this.band.id), this.wave, this.waves, Herald.tier(this.tier)));
		int party = Math.max(1, this.level.getPlayers(p -> p.distanceTo(this.prey) < 64).size()), n = Config.pack(this.level.getDifficulty(), 4 + this.wave * 2 + this.tier + (party - 1) * 3);
		for (int i = 0; i < n; i++) this.spawn(this.band.mobs.get(this.level.getRandom().nextInt(this.band.mobs.size())), false); if (this.wave == this.waves) this.spawn(this.band.captain, true);
		this.total = this.alive.size(); if (this.total == 0) { this.wave--; this.pause = 100; return false; } // sin sitio donde salir la oleada no cuenta: nada de ganar gratis en alta mar
		this.idle = 0; Fx.sound(this.level, this.prey.position(), SoundEvents.RAID_HORN.value(), 5, .9f); return false;
	}

	private Vec3 spot() { return spot(this.level, this.prey.position(), 12, 24); }
	/** Suelo firme y despejado a esa distancia, o null. */
	static Vec3 spot(ServerLevel l, Vec3 c, double min, double max) {
		for (int k = 0; k < 24; k++) { double a = l.getRandom().nextDouble() * 6.283, r = min + l.getRandom().nextDouble() * (max - min); BlockPos.MutableBlockPos q = BlockPos.containing(c.x + Math.cos(a) * r, c.y + 6, c.z + Math.sin(a) * r).mutable();
			for (int y = 0; y < 14; y++, q.move(0, -1, 0)) if (l.isLoaded(q) && !Ward.safe(l, q) && l.getBlockState(q.below()).isFaceSturdy(l, q.below(), net.minecraft.core.Direction.UP) && l.getBlockState(q).getCollisionShape(l, q).isEmpty() && l.getBlockState(q.above()).getCollisionShape(l, q.above()).isEmpty() && !l.getBlockState(q.below()).is(Blocks.CHEST)) return Vec3.atBottomCenterOf(q); }
		return null;
	}

	private void spawn(String id, boolean captain) { Vec3 q = this.spot(); PotzMob m = q == null ? null : make(this.level, id, q, captain); if (m != null) { m.setTarget(this.prey); this.alive.add(m); } }
	/** Criatura de oleada, ya en el mundo; null si no cabe. */
	static PotzMob make(ServerLevel l, String id, Vec3 q, boolean captain) {
		PotzMob m = (PotzMob) Content.MOBS.get(id).create(l, EntitySpawnReason.EVENT); if (m == null) return null; m.snapTo(q.x, q.y, q.z, l.getRandom().nextFloat() * 360, 0); if (!l.noCollision(m)) return null;
		m.horde = true; m.getAttribute(Attributes.FOLLOW_RANGE).addPermanentModifier(new AttributeModifier(Potz.id("horde"), 40, AttributeModifier.Operation.ADD_VALUE));
		if (captain) { m.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier(Potz.id("captain"), 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)); m.getAttribute(Attributes.ATTACK_DAMAGE).addPermanentModifier(new AttributeModifier(Potz.id("captain"), .25, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)); m.getAttribute(Attributes.SCALE).addPermanentModifier(new AttributeModifier(Potz.id("captain"), .35, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)); m.setHealth(m.getMaxHealth()); m.setCustomName(Component.translatable("potz.horde.captain", m.getType().getDescription())); m.setCustomNameVisible(true); }
		l.addFreshEntity(m); Fx.burst(l, ParticleTypes.LARGE_SMOKE, q.add(0, 1, 0), 16, .4, .03); return m;
	}

	private boolean end(boolean won) {
		this.bar.removeAllPlayers(); for (PotzMob m : this.alive) m.horde = false; if (!won) return true;
		for (ServerPlayer p : this.level.getPlayers(p -> p.distanceTo(this.prey) < 64)) {
			Quests.bump(p, "horde:*", 1); Herald.show(p, Herald.WON, Component.translatable("horde.potz." + this.band.id), Component.translatable("potz.horde.won"), Component.translatable("potz.sign.spoils"), 0, 0xFFD868, new ItemStack(Content.item("horde_horn"))); p.giveExperiencePoints(120 + 90 * this.tier); this.level.playSound(null, p.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, net.minecraft.sounds.SoundSource.PLAYERS, 1, 1);
			for (ItemStack s : List.of(new ItemStack(Content.item(Content.RAW[this.tier]), 6 + 2 * this.tier), new ItemStack(Content.item("vital_elixir"), 2), new ItemStack(net.minecraft.world.item.Items.DIAMOND, 1 + this.tier), new ItemStack(essence(this.tier), 4 + this.tier))) if (!p.addItem(s)) p.drop(s, false, net.minecraft.util.Prediction.SERVER_ONLY);
		}
		return true;
	}
	private net.minecraft.world.item.Item essence(int tier) { List<String> ok = Content.ESSENCES.entrySet().stream().filter(e -> Math.abs(e.getValue() - tier) <= 1).map(java.util.Map.Entry::getKey).toList(); return Content.item(ok.get(this.level.getRandom().nextInt(ok.size())) + "_essence"); }
}
