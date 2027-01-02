package com.potz;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Eco de un jefe vencido: su sigilo lo llama y pelea unos segundos junto a quien lo lleva, con las habilidades del original. Cuantos más sigilos iguales juntos, más fuerte. */
public final class Echo extends Companion {
	public static final int LIFE = 400, REST = 3600, FULL = 5;
	/** Con estos sigilos juntos usa también las habilidades de la última fase. */
	public static final int LAST = 3;
	private static final int FAREWELL = 18;
	public static final Identifier GROUP = Potz.id("echo");
	public static final Map<String, EntityType<Echo>> TYPES = new LinkedHashMap<>();
	private static final Map<UUID, Echo> OUT = new HashMap<>();
	private static final Map<UUID, Long> READY = new HashMap<>();
	private int life = LIFE, count = 1;

	public Echo(EntityType<? extends PotzMob> type, Level level) { super(type, level); }

	// ---------------------------------------------------------------- registro
	static String boss(String id) { return id.substring(4); }
	/** La ficha del jefe, a escala de aliado: más pequeño, sin lo que solo tiene sentido contra jugadores. */
	static void specs() {
		for (Ruins.Site r : Ruins.ruins()) { Spec s = Spec.ALL.get(r.boss()); String flags = java.util.Arrays.stream(s.flags().split(" ")).filter(f -> java.util.Set.of("fly", "fire", "frost", "swim", "climb", "kite", "shell", "reflect").contains(f)).collect(java.util.stream.Collectors.joining(" "));
			Spec.EXTRA.put("eco_" + r.boss(), new Spec("eco_" + r.boss(), s.tier(), 160 + 30 * r.rank(), 9 + 1.7 * r.rank(), 3 + .6 * r.rank(), Math.max(.34, s.speed()), 8, s.w(), s.h(), s.scale() * .62f, s.voice(), flags, s.hit() != null && s.hit().solo() ? null : s.hit(), s.powers().stream().filter(p -> !p.act().solo()).toList())); }
	}
	static void types() {
		for (String id : Spec.BOSSES) { Spec s = Spec.find("eco_" + id); ResourceKey<EntityType<?>> k = ResourceKey.create(Registries.ENTITY_TYPE, Potz.id(s.id())); EntityType<Echo> t = Registry.register(BuiltInRegistries.ENTITY_TYPE, k, EntityType.Builder.<Echo>of(Echo::new, MobCategory.MISC).sized(s.w(), s.h()).eyeHeight(s.h() * .85f).clientTrackingRange(10).noLootTable().noSummon().fireImmune().build(k)); TYPES.put(id, t); FabricDefaultAttributeRegistry.register(t, PotzMob.attributes(s)); }
	}
	static void register() {
		Quests.onPlayerSecond(p -> { Long at = READY.get(p.getUUID()); if (at != null && left(p) <= 0) { READY.remove(p.getUUID()); p.sendOverlayMessage(Component.translatable("potz.echo.ready")); Fx.sound(p.level(), p.position(), SoundEvents.AMETHYST_BLOCK_RESONATE, .7f, 1.4f); } });
		net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.LEAVE.register(p -> { Echo e = OUT.remove(p.getUUID()); if (e != null && !e.isRemoved()) e.discard(); });
	}
	static void clear() { OUT.clear(); READY.clear(); }

	// ---------------------------------------------------------------- llamada
	/** El sigilo. No se gasta al llamar. */
	public static final class Sigil extends Item {
		public final String boss; public Sigil(Properties p, String boss) { super(p); this.boss = boss; }
		/** En el cliente no adelanta nada: si el servidor dice que no, el descanso no debe empezar. */
		@Override public InteractionResult use(Level level, Player who, InteractionHand hand) { if (!(who instanceof ServerPlayer p) || !call(p, p.getItemInHand(hand))) return InteractionResult.FAIL; p.swing(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true); return InteractionResult.SUCCESS; }
	}
	public static Echo out(Player p) { Echo e = OUT.get(p.getUUID()); return e == null || e.isRemoved() || !e.isAlive() ? null : e; }
	private static long now(ServerPlayer p) { return p.level().getServer().overworld().getGameTime(); }
	static long left(ServerPlayer p) { long n = READY.getOrDefault(p.getUUID(), 0L) - now(p); return n > REST ? 0 : Math.max(0, n); }

	static boolean call(ServerPlayer p, ItemStack s) {
		if (!(s.getItem() instanceof Sigil k) || Revive.down(p)) return false; long wait = left(p); if (wait > 0) { p.getCooldowns().addCooldown(s, (int) wait); return say(p, Component.translatable("potz.echo.resting", (wait + 19) / 20)); }
		ServerLevel l = p.level(); LivingEntity foe = nearest(l, p, p); if (foe == null) return say(p, Component.translatable("potz.echo.nobody"));
		Echo e = TYPES.get(k.boss).create(l, EntitySpawnReason.TRIGGERED); if (e == null) return false; e.bind(p, ""); e.count = Math.min(FULL, s.getCount()); if (!e.place(l, p, foe)) return say(p, Component.translatable("potz.echo.tight"));
		e.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(e.spec.dmg() * (1 + .15 * (e.count - 1)) * (1 + Stats.of(p, "pet") / 100)); e.setHealth(e.getMaxHealth()); e.eager(); e.name(); e.setCustomNameVisible(true); e.setTarget(foe); l.addFreshEntity(e); OUT.put(p.getUUID(), e); READY.put(p.getUUID(), now(p) + REST); p.getCooldowns().addCooldown(s, REST);
		int c = e.tint(), b = Fx.light(c); Vec3 q = e.position(); Vfx.sigil(l, q, new Vec3(0, 1, 0), 2 + e.getBbWidth(), e.crest(), c, b, 40, null); Vfx.pillar(l, q, .8 + e.getBbWidth() * .4, 10, c, b, 26); Vfx.shock(l, q, 5, 1.6, c, b, 16); Fx.sound(l, q, SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.4f, .6f); Fx.sound(l, q, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6f, .7f); p.sendOverlayMessage(Component.translatable("potz.echo.come", Component.translatable("entity.potz." + k.boss))); return true;
	}
	private static boolean say(ServerPlayer p, Component c) { p.sendOverlayMessage(c); return false; }
	/** Por orden: a un lado de la línea de tiro, y solo si no cabe, delante o detrás. */
	private static final float[] ASIDE = {.95f, -.95f, 1.5f, -1.5f, .5f, -.5f, 2.2f, -2.2f, 0, 3.14f};
	/** Un hueco libre al lado de su dueño; en un pasillo bajo viene más pequeño. */
	private boolean place(ServerLevel l, ServerPlayer p, LivingEntity foe) {
		float yaw = (float) Math.toDegrees(Math.atan2(-(foe.getX() - p.getX()), foe.getZ() - p.getZ())); double full = this.spec.scale(); Vec3 f = Fx.flat(foe.position().subtract(p.position()));
		for (double k : new double[] {1, .7, .45}) { this.getAttribute(Attributes.SCALE).setBaseValue(full * k); this.refreshDimensions(); double r = 2 + this.getBbWidth();
			for (int i = 0; i <= ASIDE.length; i++) { Vec3 q = i == ASIDE.length ? p.position() : p.position().add(f.yRot(ASIDE[i]).scale(r)); for (int up = 0; up < 2; up++) { this.snapTo(q.x, q.y + .1 + up, q.z, yaw, 0); if (l.noCollision(this) && (this.spec.is("fly") || !l.noCollision(this, this.getBoundingBox().move(0, -2.5, 0)))) return true; } } }
		return false;
	}
	/** El enemigo más cercano a {@code from} que de verdad puede atacar: primero los que persiguen a alguien. */
	private static LivingEntity nearest(ServerLevel l, ServerPlayer p, LivingEntity from) {
		LivingEntity best = null; double d = 1e9; for (LivingEntity t : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(28), t -> foe(t, p))) { double q = t.distanceTo(from) + (t instanceof net.minecraft.world.entity.Mob m && m.getTarget() != null ? 0 : 20) + (from.hasLineOfSight(t) ? 0 : 12) - (t == p.getLastHurtMob() ? 10 : 0); if (q < d) { d = q; best = t; } } return best;
	}
	private static boolean foe(LivingEntity t, ServerPlayer p) { return t instanceof net.minecraft.world.entity.monster.Enemy && !(t instanceof net.minecraft.world.entity.NeutralMob n && n.getTarget() == null && t != p.getLastHurtMob()) && !(t instanceof Companion) && !(t instanceof Townsfolk) && t.isAlive() && !t.isInvulnerable() && t.level() == p.level(); }

	// ---------------------------------------------------------------- vida
	/** Parte de la vida de un jefe que puede quitar un eco: ayuda, pero el combate es tuyo. */
	public static final float SHARE = .15f;
	private float dealt;
	boolean spent(LivingEntity boss) { return this.dealt >= boss.getMaxHealth() * SHARE; }
	void dealt(float hp) { this.dealt += Math.max(0, hp); }
	private void name() { this.setCustomName(Component.translatable("potz.echo.name", Component.translatable("entity.potz." + boss(this.spec.id())), (this.life + 19) / 20)); }
	@Override public int phase() { return this.count >= LAST ? 2 : 1; }
	@Override int tint() { return Ruins.byBoss(boss(this.spec.id())).color(); }
	@Override void aim(ServerLevel l, ServerPlayer p) { LivingEntity t = this.getTarget(); if (t == null || !foe(t, p) || t.distanceTo(p) > 32) this.setTarget(nearest(l, p, this)); }

	@Override protected void customServerAiStep(ServerLevel level) {
		ServerPlayer p = this.owner(); if (p == null || p.level() != level || Echo.OUT.get(p.getUUID()) != this) { this.discard(); return; }
		if (--this.life <= 0) { this.fade(level); return; } if (this.life % 20 == 0) this.name();
		if (this.life == FAREWELL) { this.stagger(FAREWELL + 4); int c = this.tint(); Vfx.sigil(level, this.floor(), new Vec3(0, 1, 0), 3 + this.getBbWidth(), this.crest(), c, Fx.light(c), FAREWELL, this); Fx.sound(level, this.position(), SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), 1.4f, .6f); Fx.zone(level, this, this.floor(), 5 + this.getBbWidth() / 2, FAREWELL - 3, c, this.dmg(1.6), this.ruin(2), null); } // se despide con todo lo que le queda
		super.customServerAiStep(level);
	}
	private void fade(ServerLevel l) { int c = this.tint(); Vfx.shock(l, this.floor(), 6, 2, c, Fx.light(c), 16); Fx.burst(l, ParticleTypes.END_ROD, this.getBoundingBox().getCenter(), 30, .8, .08); Fx.sound(l, this.position(), SoundEvents.AMETHYST_BLOCK_BREAK, 1.4f, .6f); this.discard(); }
	/** Si lo derriban antes de tiempo, solo se deshace. */
	@Override public void die(DamageSource source) { if (this.level() instanceof ServerLevel l) this.fade(l); }

	// es un reflejo: no estorba, no tapa la mira ni empuja
	@Override public boolean isPickable() { return false; }
	@Override public boolean isPushable() { return false; }
	@Override protected void pushEntities() { }
	@Override protected void doPush(Entity e) { }
	@Override protected InteractionResult mobInteract(Player who, InteractionHand hand) { return InteractionResult.PASS; }
	@Override protected Component getTypeName() { return Component.translatable("entity.potz." + this.spec.id()); }
}
