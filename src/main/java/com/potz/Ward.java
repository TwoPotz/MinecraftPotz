package com.potz;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Zonas seguras: cuatro postes cierran un terreno de cualquier tamaño, de la roca madre al cielo. Dentro, solo los jugadores rompen o hieren. */
public final class Ward {
	static final int CORNERS = 4, COLOR = 0x50f0e0;
	private static final double EDGE = .8; // los propios postes y su columna quedan dentro
	private Ward() { }

	/** Un terreno: sus postes y de quién es. Protege solo cuando están los cuatro. */
	static final class Zone {
		static final Codec<Zone> CODEC = RecordCodecBuilder.create(i -> i.group(UUIDUtil.CODEC.fieldOf("owner").forGetter(z -> z.owner), BlockPos.CODEC.listOf().fieldOf("posts").forGetter(z -> z.posts)).apply(i, Zone::new));
		final UUID owner; final List<BlockPos> posts; private final double x0, x1, z0, z1;
		Zone(UUID owner, List<BlockPos> posts) {
			this.owner = owner; double cx = posts.stream().mapToInt(BlockPos::getX).average().orElse(0), cz = posts.stream().mapToInt(BlockPos::getZ).average().orElse(0);
			this.posts = posts.stream().sorted(Comparator.comparingDouble(p -> Math.atan2(p.getZ() - cz, p.getX() - cx))).toList(); // en redondo: da igual el orden en que se coloquen
			this.x0 = posts.stream().mapToInt(BlockPos::getX).min().orElse(0) + .5 - EDGE; this.x1 = posts.stream().mapToInt(BlockPos::getX).max().orElse(0) + .5 + EDGE; this.z0 = posts.stream().mapToInt(BlockPos::getZ).min().orElse(0) + .5 - EDGE; this.z1 = posts.stream().mapToInt(BlockPos::getZ).max().orElse(0) + .5 + EDGE;
		}
		boolean closed() { return this.posts.size() == CORNERS; }
		double area() { double a = 0; for (int i = 0; i < this.posts.size(); i++) { BlockPos p = this.posts.get(i), q = this.posts.get((i + 1) % this.posts.size()); a += (double) p.getX() * q.getZ() - (double) q.getX() * p.getZ(); } return Math.abs(a) / 2; }
		/** Punto del borde más cercano. */
		Vec3 edge(double x, double z) {
			Vec3 best = null; double d = Double.MAX_VALUE; for (int i = 0; i < this.posts.size(); i++) { BlockPos p = this.posts.get(i), q = this.posts.get((i + 1) % this.posts.size()); double ax = p.getX() + .5, az = p.getZ() + .5, bx = q.getX() + .5 - ax, bz = q.getZ() + .5 - az, k = Math.clamp(((x - ax) * bx + (z - az) * bz) / Math.max(1e-6, bx * bx + bz * bz), 0, 1); Vec3 e = new Vec3(ax + bx * k, 0, az + bz * k); double n = e.distanceToSqr(x, 0, z); if (n < d) { d = n; best = e; } } return best;
		}
		boolean has(double x, double z) {
			if (!this.closed() || x < this.x0 || x > this.x1 || z < this.z0 || z > this.z1) return false; boolean in = false;
			for (int i = 0, j = this.posts.size() - 1; i < this.posts.size(); j = i++) { double ax = this.posts.get(i).getX() + .5, az = this.posts.get(i).getZ() + .5, bx = this.posts.get(j).getX() + .5, bz = this.posts.get(j).getZ() + .5; if (az > z != bz > z && x < (bx - ax) * (z - az) / (bz - az) + ax) in = !in; }
			return in || this.edge(x, z).distanceToSqr(x, 0, z) <= EDGE * EDGE;
		}
	}
	private static final AttachmentType<List<Zone>> ZONES = AttachmentRegistry.create(Potz.id("wards"), b -> b.persistent(Zone.CODEC.listOf()));
	static List<Zone> zones(Level l) { List<Zone> z = l.getAttached(ZONES); return z == null ? List.of() : z; }
	private static void save(ServerLevel l, List<Zone> z) { l.setAttached(ZONES, List.copyOf(z)); }

	static Zone at(Level l, double x, double z) { if (l instanceof ServerLevel) for (Zone q : zones(l)) if (q.has(x, z)) return q; return null; }
	public static boolean safe(Level l, BlockPos p) { return at(l, p.getX() + .5, p.getZ() + .5) != null; }
	public static boolean safe(Entity e) { return at(e.level(), e.getX(), e.getZ()) != null; }

	// ---------------------------------------------------------------- quién puede qué
	private static boolean foe(Entity e) { return e instanceof Enemy && !(e instanceof Companion); }
	private static boolean friend(Entity e) { return e == null || e instanceof Player || e instanceof Companion || e instanceof TamableAnimal t && t.isTame(); }
	/** ¿Está {@code victim} a salvo de {@code by}? Los monstruos nunca lo están: dentro se les puede matar. */
	public static boolean shields(Entity victim, Entity by) { return victim != null && !friend(by) && !foe(victim) && safe(victim); }
	public static boolean shields(Entity victim, DamageSource s) {
		if (s.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || foe(victim)) return false; return s.is(DamageTypeTags.IS_EXPLOSION) || s.is(DamageTypeTags.IS_LIGHTNING) ? safe(victim) : shields(victim, s.getEntity());
	}

	/** Entidad cuyo tick está en marcha, si no debe tocar bloques ajenos. */
	private static Entity culprit; private static boolean refused;
	public static void begin(Entity e) { culprit = foe(e) || e instanceof Rabbit || e instanceof LightningBolt || e instanceof Projectile p && !friend(p.getOwner()) ? e : null; refused = false; if (e instanceof Mob m && foe(m) && (m.tickCount + m.getId()) % 4 == 0) repel(m); }
	public static void end() { culprit = null; }
	/** Cualquier cambio de bloque hecho por un monstruo, sea del mod que sea. */
	public static boolean refuse(Level l, BlockPos p) { if (culprit == null || !(l instanceof ServerLevel) || culprit.level() != l || !safe(l, p)) return false; refused = true; return true; }
	public static boolean refused() { return refused; }

	/** Los que ya estaban dentro (una granja, uno con nombre) se quedan, inofensivos; los que intentan entrar rebotan en el borde. */
	private static final Set<Mob> TENANTS = Collections.newSetFromMap(new WeakHashMap<>());
	private static void repel(Mob m) {
		Zone z = at(m.level(), m.getX(), m.getZ()); if (z == null) { TENANTS.remove(m); return; } if (m.tickCount < 8) { TENANTS.add(m); return; } if (TENANTS.contains(m) || m.isPassenger() || m.isLeashed()) return;
		Vec3 e = z.edge(m.getX(), m.getZ()), d = new Vec3(e.x - m.getX(), 0, e.z - m.getZ()); double far = d.length(); if (far > 8 + m.getBbWidth()) { TENANTS.add(m); return; }
		d = far < 1e-3 ? new Vec3(1, 0, 0) : d.scale(1 / far); for (int i = 0; i < 4 && z.has(e.x + d.x * (EDGE + .1), e.z + d.z * (EDGE + .1)); i++) d = i == 1 ? new Vec3(-d.z, 0, d.x) : d.scale(-1); // hacia fuera, también si aún pisa el propio borde
		m.getNavigation().stop(); m.setDeltaMovement(d.x * .45, Math.max(m.getDeltaMovement().y, m.onGround() ? .2 : 0), d.z * .45); m.needsSync = true;
		if (m.level() instanceof ServerLevel l) l.sendParticles(new DustParticleOptions(COLOR, 1.4f), m.getX(), m.getY() + m.getBbHeight() * .5, m.getZ(), 10, .3, m.getBbHeight() * .3, .3, 0);
	}

	// ---------------------------------------------------------------- postes
	/** Motivo por el que aquí no cabe un poste, o null. */
	static Component problem(ServerLevel l, UUID who, BlockPos pos) {
		if (Realms.of(l) >= 0 || Tower.in(l)) return Component.translatable("potz.ward.no"); Zone z = open(l, who, pos); if (z == null || z.posts.size() < CORNERS - 1) return null;
		List<BlockPos> p = new ArrayList<>(z.posts); p.add(pos); return new Zone(who, p).area() < 4 ? Component.translatable("potz.ward.flat") : null;
	}
	/** La zona a medias de ese jugador más cercana. */
	private static Zone open(ServerLevel l, UUID who, BlockPos pos) { return zones(l).stream().filter(z -> !z.closed() && z.owner.equals(who)).min(Comparator.comparingDouble(z -> z.posts.stream().mapToDouble(p -> p.distSqr(pos)).min().orElse(0))).orElse(null); }

	static void add(ServerLevel l, UUID who, BlockPos at, ServerPlayer p) {
		BlockPos pos = at.immutable(); List<Zone> all = new ArrayList<>(zones(l)); if (all.stream().anyMatch(q -> q.posts.contains(pos))) return; Zone old = open(l, who, pos); List<BlockPos> posts = new ArrayList<>(old == null ? List.of() : old.posts); posts.add(pos); Zone z = new Zone(who, posts); all.remove(old); all.add(z); save(l, all); Vec3 c = Vec3.atCenterOf(pos);
		if (!z.closed()) { Fx.sound(l, c, SoundEvents.BEACON_POWER_SELECT, 1, 1 + posts.size() * .15f); if (p != null) { p.sendOverlayMessage(Component.translatable("potz.ward.corner", posts.size(), CORNERS)); show(p, 200); } return; }
		light(l, z, true); for (Mob m : l.getEntitiesOfClass(Mob.class, new AABB(z.x0, l.getMinY(), z.z0, z.x1, l.getMaxY() + 64, z.z1), m -> foe(m) && z.has(m.getX(), m.getZ()))) { if (m.isPersistenceRequired() || m.hasCustomName() || m instanceof PotzBoss || m.isPassenger()) { TENANTS.add(m); m.setTarget(null); } else { l.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, m.getX(), m.getY() + .8, m.getZ(), 10, .3, .5, .3, .02); m.discard(); } }
		Fx.sound(l, c, SoundEvents.BEACON_ACTIVATE, 2, 1.1f); if (p != null) { Realms.title(p, Component.translatable("potz.ward.on").withStyle(s -> s.withColor(COLOR)), size(z), 10, 50, 15); show(p, 400); }
	}
	static void drop(ServerLevel l, BlockPos pos) {
		for (Zone z : zones(l)) if (z.posts.contains(pos)) { List<Zone> all = new ArrayList<>(zones(l)); all.remove(z); List<BlockPos> left = new ArrayList<>(z.posts); left.remove(pos); if (!left.isEmpty()) all.add(new Zone(z.owner, left)); save(l, all); if (!z.closed()) return;
			light(l, new Zone(z.owner, left), false); Fx.sound(l, Vec3.atCenterOf(pos), SoundEvents.BEACON_DEACTIVATE, 2, .9f); for (ServerPlayer p : l.getPlayers(q -> q.getUUID().equals(z.owner) || q.blockPosition().distSqr(pos) < 1024)) p.sendSystemMessage(Component.translatable("potz.ward.off", pos.getX(), pos.getZ()).withStyle(net.minecraft.ChatFormatting.RED)); return; }
	}
	private static void light(ServerLevel l, Zone z, boolean on) { for (BlockPos p : z.posts) { BlockState s = l.getBlockState(p); if (s.getBlock() instanceof Post && s.getValue(Post.LIT) != on) l.setBlock(p, s.setValue(Post.LIT, on), 2); } }
	private static Component size(Zone z) { return Component.translatable("potz.ward.size", (int) Math.round(z.x1 - z.x0 - 2 * EDGE) + 1, (int) Math.round(z.z1 - z.z0 - 2 * EDGE) + 1); }

	public static final class Post extends Block {
		static final BooleanProperty LIT = BlockStateProperties.LIT;
		private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 16, 13);
		public Post(BlockBehaviour.Properties p) { super(p); this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false)); }
		@Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(LIT); }
		@Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
		@Override public BlockState getStateForPlacement(BlockPlaceContext c) { if (c.getLevel() instanceof ServerLevel l && c.getPlayer() instanceof ServerPlayer p) { Component no = problem(l, p.getUUID(), c.getClickedPos()); if (no != null) { p.sendOverlayMessage(no); return null; } } return this.defaultBlockState(); }
		@Override public void setPlacedBy(Level l, BlockPos pos, BlockState s, LivingEntity by, ItemStack i) { super.setPlacedBy(l, pos, s, by, i); if (l instanceof ServerLevel sl && by instanceof ServerPlayer p) add(sl, p.getUUID(), pos, p); }
		@Override protected void affectNeighborsAfterRemoval(BlockState s, ServerLevel l, BlockPos pos, boolean piston) { super.affectNeighborsAfterRemoval(s, l, pos, piston); if (!l.getBlockState(pos).is(this)) drop(l, pos); }
		@Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player who, BlockHitResult h) {
			if (l instanceof ServerLevel sl && who instanceof ServerPlayer p) { show(p, 400); Zone z = zones(sl).stream().filter(q -> q.posts.contains(pos)).findFirst().orElse(null); if (z != null) p.sendOverlayMessage(z.closed() ? size(z) : Component.translatable("potz.ward.corner", z.posts.size(), CORNERS)); } return InteractionResult.SUCCESS;
		}
	}

	// ---------------------------------------------------------------- avisos y borde a la vista
	private static final Map<UUID, Integer> SHOW = new HashMap<>(); private static final Map<UUID, Boolean> INSIDE = new HashMap<>();
	private static void show(ServerPlayer p, int ticks) { SHOW.put(p.getUUID(), p.level().getServer().getTickCount() + ticks); }
	static void clear() { SHOW.clear(); INSIDE.clear(); TENANTS.clear(); culprit = null; }
	static void register() {
		ServerTickEvents.END_SERVER_TICK.register(s -> { if (s.getTickCount() % 8 != 0) return; for (ServerPlayer p : s.getPlayerList().getPlayers()) {
			boolean in = safe(p); Boolean was = INSIDE.put(p.getUUID(), in); if (was != null && was != in) p.sendOverlayMessage(Component.translatable(in ? "potz.ward.enter" : "potz.ward.leave").withStyle(z -> z.withColor(in ? COLOR : 0xffb050)));
			if (SHOW.getOrDefault(p.getUUID(), 0) > s.getTickCount() || p.getMainHandItem().is(Content.item("ward_post")) || p.getOffhandItem().is(Content.item("ward_post"))) outline(p);
		} });
	}
	/** Dibuja los bordes que ese jugador tenga a menos de 28 bloques; los que aún no cierran, en naranja. */
	private static void outline(ServerPlayer p) {
		for (Zone z : zones(p.level())) { int n = z.posts.size(); var dust = new DustParticleOptions(z.closed() ? COLOR : 0xffa030, 1.3f); if (n < 2) continue;
			for (int i = 0; i < (n == 2 ? 1 : n); i++) { BlockPos a = z.posts.get(i), b = z.posts.get((i + 1) % n); double ax = a.getX() + .5, az = a.getZ() + .5, dx = b.getX() + .5 - ax, dz = b.getZ() + .5 - az, len = Math.sqrt(dx * dx + dz * dz); if (len < 1e-6) continue; dx /= len; dz /= len; double mid = (p.getX() - ax) * dx + (p.getZ() - az) * dz, off = Math.abs((p.getX() - ax) * dz - (p.getZ() - az) * dx); if (off > 28) continue;
				for (double k = Math.ceil(Math.max(0, mid - 28)); k <= Math.min(len, mid + 28); k++) for (int y = 0; y < 3; y++) p.connection.send(new ClientboundLevelParticlesPacket(dust, true, false, ax + dx * k, p.getY() + .2 + y * .9, az + dz * k, 0, 0, 0, 0, 1)); } }
	}
}
