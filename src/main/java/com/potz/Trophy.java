package com.potz;

import com.mojang.serialization.Codec;
import java.util.List;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Trofeo: peana con la figura en miniatura del jefe vencido. Un solo bloque; el jefe va en un componente. */
public final class Trophy extends BaseEntityBlock {
	public static final IntegerProperty TURN = BlockStateProperties.ROTATION_16;
	public static DataComponentType<String> BOSS; public static BlockEntityType<Entity> TYPE;
	private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 14, 14);

	public Trophy(BlockBehaviour.Properties p) { super(p); this.registerDefaultState(this.defaultBlockState().setValue(TURN, 0)); }
	@Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(TURN); }
	@Override public BlockState getStateForPlacement(BlockPlaceContext c) { return this.defaultBlockState().setValue(TURN, net.minecraft.util.Mth.floor((c.getRotation() + 180) * 16 / 360 + .5) & 15); }
	@Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
	@Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
	@Override public BlockEntity newBlockEntity(BlockPos pos, BlockState s) { return new Entity(pos, s); }
	@Override protected List<ItemStack> getDrops(BlockState s, LootParams.Builder b) { return List.of(of(b.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof Entity e ? e.boss : "")); }
	@Override protected ItemStack getCloneItemStack(LevelReader l, BlockPos pos, BlockState s, boolean data) { return of(l.getBlockEntity(pos) instanceof Entity e ? e.boss : ""); }

	static void components() { BOSS = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Potz.id("boss"), DataComponentType.<String>builder().persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8).build()); }
	static void entity(Block b) { TYPE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Potz.id("trophy"), FabricBlockEntityTypeBuilder.create(Entity::new, b).build()); }
	public static ItemStack of(String boss) { ItemStack s = new ItemStack(Content.item("trophy")); if (!boss.isEmpty()) { s.set(BOSS, boss); s.set(DataComponents.ITEM_NAME, Component.translatable("potz.trophy.of", Component.translatable("entity.potz." + boss))); } return s; }

	public static final class Entity extends BlockEntity {
		public String boss = ""; /** Solo cliente: la figura que se dibuja. */ public Object figure;
		public Entity(BlockPos pos, BlockState s) { super(TYPE, pos, s); }
		@Override protected void saveAdditional(ValueOutput o) { super.saveAdditional(o); o.putString("Boss", this.boss); }
		@Override protected void loadAdditional(ValueInput i) { super.loadAdditional(i); this.boss = i.getStringOr("Boss", ""); this.figure = null; }
		@Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
		@Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return this.saveCustomOnly(r); }
		@Override protected void applyImplicitComponents(DataComponentGetter c) { super.applyImplicitComponents(c); this.boss = c.getOrDefault(BOSS, ""); }
		@Override protected void collectImplicitComponents(DataComponentMap.Builder b) { super.collectImplicitComponents(b); b.set(BOSS, this.boss); }
	}
}
