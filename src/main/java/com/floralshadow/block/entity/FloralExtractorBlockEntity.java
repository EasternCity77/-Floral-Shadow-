package com.floralshadow.block.entity;

import com.floralshadow.block.FloralExtractorBlock;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.FlowerDustItem;
import com.floralshadow.menu.FloralExtractorMenu;
import com.floralshadow.registry.ModBlockEntities;
import com.floralshadow.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 萃花台方块实体：
 * - 槽 0：原版绑定花 ×1
 * - 槽 1：对应花尘 ×4
 * - 槽 2：输出专属发光灵花 ×1
 * - 耗时 80 tick（4 秒），同步进度与当前淬炼花种 ID 供客户端渲染五瓣动态盛开花朵进度条。
 */
public class FloralExtractorBlockEntity extends BlockEntity implements Container, MenuProvider {
	public static final int SLOT_FLOWER = 0;
	public static final int SLOT_DUST = 1;
	public static final int SLOT_OUTPUT = 2;
	public static final int REQUIRED_DUST = 4;
	public static final int MAX_PROGRESS = 80;

	private final NonNullList<ItemStack> items = NonNullList.withSize(3, ItemStack.EMPTY);
	private int progress = 0;
	private int activeCoreId = -1;

	private final ContainerData dataAccess = new ContainerData() {
		@Override
		public int get(int index) {
			return switch (index) {
				case 0 -> FloralExtractorBlockEntity.this.progress;
				case 1 -> MAX_PROGRESS;
				case 2 -> FloralExtractorBlockEntity.this.activeCoreId;
				default -> 0;
			};
		}

		@Override
		public void set(int index, int value) {
			switch (index) {
				case 0 -> FloralExtractorBlockEntity.this.progress = value;
				case 2 -> FloralExtractorBlockEntity.this.activeCoreId = value;
				default -> {}
			}
		}

		@Override
		public int getCount() {
			return 3;
		}
	};

	public FloralExtractorBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.FLORAL_EXTRACTOR, pos, state);
	}

	public static void clientTick(Level level, BlockPos pos, BlockState state, FloralExtractorBlockEntity be) {
		if (state.getValue(FloralExtractorBlock.WORKING)) {
			be.progress = Math.min(MAX_PROGRESS, be.progress + 1);
		} else {
			be.progress = 0;
		}
	}

	public int getProgress() {
		return this.progress;
	}

	public int getActiveCoreId() {
		return this.activeCoreId;
	}

	private void syncToClients() {
		if (this.level != null && !this.level.isClientSide()) {
			BlockState state = this.getBlockState();
			this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
		}
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, FloralExtractorBlockEntity be) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return;
		}

		FlowerCoreType matched = be.matchRecipe();
		if (matched != null) {
			be.activeCoreId = matched.id();
			be.progress++;

			// 工作中在台面飘散对应花色微光粒子
			if (be.progress % 6 == 0) {
				serverLevel.sendParticles(
						new DustParticleOptions(matched.glowColor(), 0.85F),
						pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
						2, 0.22, 0.08, 0.22, 0.01
				);
			}

			if (!state.getValue(FloralExtractorBlock.WORKING)) {
				serverLevel.setBlock(pos, state.setValue(FloralExtractorBlock.WORKING, true), 3);
				be.syncToClients();
			} else if (be.progress == 1 || be.progress % 10 == 0) {
				be.syncToClients();
			}

			if (be.progress >= MAX_PROGRESS) {
				be.completeCraft(serverLevel, pos, matched);
				be.progress = 0;
				be.syncToClients();
			}
			be.setChanged();
		} else {
			boolean changed = be.progress != 0 || be.activeCoreId != -1;
			be.progress = 0;
			be.activeCoreId = -1;
			if (state.getValue(FloralExtractorBlock.WORKING)) {
				serverLevel.setBlock(pos, state.setValue(FloralExtractorBlock.WORKING, false), 3);
			}
			if (changed) {
				be.setChanged();
				be.syncToClients();
			}
		}
	}

	private FlowerCoreType matchRecipe() {
		ItemStack flower = this.items.get(SLOT_FLOWER);
		ItemStack dust = this.items.get(SLOT_DUST);
		if (flower.isEmpty() || dust.isEmpty() || dust.getCount() < REQUIRED_DUST) {
			return null;
		}
		if (!(dust.getItem() instanceof FlowerDustItem dustItem)) {
			return null;
		}
		FlowerCoreType type = dustItem.getCoreType();
		if (!flower.is(type.vanillaFlower())) {
			return null;
		}

		ItemStack result = new ItemStack(ModItems.getSpiritFlower(type));
		ItemStack output = this.items.get(SLOT_OUTPUT);
		if (output.isEmpty()) {
			return type;
		}
		if (ItemStack.isSameItemSameComponents(output, result) && output.getCount() < output.getMaxStackSize()) {
			return type;
		}
		return null;
	}

	private void completeCraft(ServerLevel level, BlockPos pos, FlowerCoreType type) {
		this.items.get(SLOT_FLOWER).shrink(1);
		this.items.get(SLOT_DUST).shrink(REQUIRED_DUST);

		ItemStack out = this.items.get(SLOT_OUTPUT);
		if (out.isEmpty()) {
			this.items.set(SLOT_OUTPUT, new ItemStack(ModItems.getSpiritFlower(type)));
		} else {
			out.grow(1);
		}

		level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.9F, 1.35F);
		ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.primaryColorArgb());
		level.sendParticles(petal, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 12, 0.25, 0.15, 0.25, 0.04);
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (this.level != null) {
			Containers.dropContents(this.level, pos, this);
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, this.items);
		output.putInt("Progress", this.progress);
		output.putInt("ActiveCoreId", this.activeCoreId);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.items.clear();
		ContainerHelper.loadAllItems(input, this.items);
		this.progress = input.getIntOr("Progress", 0);
		this.activeCoreId = input.getIntOr("ActiveCoreId", -1);
	}

	@Override
	public Component getDisplayName() {
		return Component.translatable("container.floral_shadow.floral_extractor");
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
		return new FloralExtractorMenu(containerId, playerInv, this, this.dataAccess);
	}

	// ==================== Container 实现 ====================

	@Override
	public int getContainerSize() {
		return this.items.size();
	}

	@Override
	public boolean isEmpty() {
		for (ItemStack s : this.items) {
			if (!s.isEmpty()) return false;
		}
		return true;
	}

	@Override
	public ItemStack getItem(int slot) {
		return this.items.get(slot);
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return this.saveWithoutMetadata(registries);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		ItemStack removed = ContainerHelper.removeItem(this.items, slot, amount);
		if (!removed.isEmpty()) {
			this.setChanged();
			this.syncToClients();
		}
		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return ContainerHelper.takeItem(this.items, slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		this.items.set(slot, stack);
		stack.limitSize(this.getMaxStackSize(stack));
		this.setChanged();
		this.syncToClients();
	}

	@Override
	public boolean stillValid(Player player) {
		return Container.stillValidBlockEntity(this, player);
	}

	@Override
	public void clearContent() {
		this.items.clear();
		this.setChanged();
		this.syncToClients();
	}
}
