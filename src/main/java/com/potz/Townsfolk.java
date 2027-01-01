package com.potz;

import java.util.List;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Gente del campamento de cazadores: herrera, mercader, cronista y domadora. No pelean ni se les puede dañar. */
public final class Townsfolk extends PotzMob {
	public static final List<String> JOBS = List.of("smith", "trader", "scribe", "tamer");
	public static final Map<String, EntityType<Townsfolk>> TYPES = new java.util.LinkedHashMap<>();
	public Townsfolk(EntityType<? extends PotzMob> type, Level level) { super(type, level); this.xpReward = 0; this.setPersistenceRequired(); }

	static void types() {
		for (String j : JOBS) { Spec s = Spec.find("town_" + j); ResourceKey<EntityType<?>> k = ResourceKey.create(Registries.ENTITY_TYPE, Potz.id(s.id())); EntityType<Townsfolk> t = Registry.register(BuiltInRegistries.ENTITY_TYPE, k, EntityType.Builder.<Townsfolk>of(Townsfolk::new, MobCategory.MISC).sized(s.w(), s.h()).eyeHeight(s.h() * .88f).clientTrackingRange(8).noLootTable().build(k)); TYPES.put(j, t); net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry.register(t, PotzMob.attributes(s)); }
	}
	@Override protected void registerGoals() { this.goalSelector.addGoal(0, new FloatGoal(this)); this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 7, 1)); this.goalSelector.addGoal(3, new RandomLookAroundGoal(this)); }
	@Override protected InteractionResult mobInteract(Player who, InteractionHand hand) {
		if (who instanceof ServerPlayer p) { Quests.atLeast(p, "camp:*", 1); this.playSound(SoundEvents.VILLAGER_YES, .7f, 1.1f); switch (this.spec.id()) { case "town_smith" -> Menus.forge(p); case "town_trader" -> Menus.shop(p, false); case "town_tamer" -> Menus.shop(p, true); default -> Menus.scribe(p); } } return InteractionResult.SUCCESS;
	}
	@Override public boolean hurtServer(ServerLevel l, DamageSource s, float d) { return s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(l, s, d); }
	@Override public boolean canBeSeenAsEnemy() { return false; }
	@Override public boolean isPreventingPlayerRest(ServerLevel l, Player p) { return false; }
	@Override public boolean removeWhenFarAway(double d) { return false; }
	@Override public boolean isPushable() { return false; }
	@Override protected SoundEvent getAmbientSound() { return this.random.nextInt(3) == 0 ? SoundEvents.VILLAGER_AMBIENT : null; }
}
