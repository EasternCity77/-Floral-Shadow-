package com.floralshadow.block.entity;

import com.floralshadow.block.BlossomAltarBlock;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.FlowerDustItem;
import com.floralshadow.item.SpiritFlowerItem;
import com.floralshadow.item.SpringBreathCrystalItem;
import com.floralshadow.menu.BlossomAltarMenu;
import com.floralshadow.registry.ModBlockEntities;
import com.floralshadow.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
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
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 花神石台方块实体（多方块仪式引擎）：
 * 支持以下 3 大类仪式（3 个输入槽不限摆放顺序，操作极其顺手）：
 * 1. 春息结晶：任意花尘 ×8 + 金锭 ×1 + 玻璃瓶 ×1（严格限定在「繁花森林」或「向日葵平原」群系，淡绿光效）
 * 2. 落芳弓：原版普通弓 ×1 + 春息结晶 ×1（无群系限制，彩虹光效）
 * 3. 五大花神核心：春息结晶 ×1 + 对应专属灵花 ×1 + 专属催化物 ×1（无群系限制，对应花神主色光效）
 *    - 红棘心：红石块 | 眠花种：发酵蛛眼 | 幽兰魄：金苹果 | 逐阳烬：烈焰棒 | 枯荣咒：灵魂沙
 */
public class BlossomAltarBlockEntity extends BlockEntity implements Container, MenuProvider {
	public static final int SLOT_OUTPUT = 3;
	public static final int MAX_PROGRESS = 60; // 3 秒仪式演出

	// 仪式模式 ID（供客户端 GUI 显示名称与光效配色）
	public static final int RITUAL_NONE = 0;
	public static final int RITUAL_SPRING_CRYSTAL = 1;
	public static final int RITUAL_FALLING_BOW = 2;
	public static final int RITUAL_CORE_BASE = 10; // 10 + core.id()

	private final NonNullList<ItemStack> items = NonNullList.withSize(4, ItemStack.EMPTY);
	private int progress = 0;
	private int currentRitualId = RITUAL_NONE;
	private int statusCode = 0; // 0=空闲, 1=仪式进行中, 2=缺少群系条件(繁花森林/向日葵平原), 3=祭坛8花盆不完整

	private final ContainerData dataAccess = new ContainerData() {
		@Override
		public int get(int index) {
			return switch (index) {
				case 0 -> BlossomAltarBlockEntity.this.progress;
				case 1 -> MAX_PROGRESS;
				case 2 -> BlossomAltarBlockEntity.this.currentRitualId;
				case 3 -> BlossomAltarBlockEntity.this.statusCode;
				default -> 0;
			};
		}

		@Override
		public void set(int index, int value) {
			switch (index) {
				case 0 -> BlossomAltarBlockEntity.this.progress = value;
				case 2 -> BlossomAltarBlockEntity.this.currentRitualId = value;
				case 3 -> BlossomAltarBlockEntity.this.statusCode = value;
				default -> {}
			}
		}

		@Override
		public int getCount() {
			return 4;
		}
	};

	public BlossomAltarBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.BLOSSOM_ALTAR, pos, state);
	}

	public static Item catalystFor(FlowerCoreType type) {
		return switch (type) {
			case REDTHORN -> Items.REDSTONE_BLOCK;
			case SLUMBER -> Items.FERMENTED_SPIDER_EYE;
			case ORCHID -> Items.GOLDEN_APPLE;
			case SUN_EMBER -> Items.BLAZE_ROD;
			case WITHER_CURSE -> Items.SOUL_SAND;
		};
	}

	public static boolean isSpringCrystalBiome(Level level, BlockPos pos) {
		Holder<Biome> biome = level.getBiome(pos);
		return biome.is(Biomes.FLOWER_FOREST) || biome.is(Biomes.SUNFLOWER_PLAINS);
	}

	public static void clientTick(Level level, BlockPos pos, BlockState state, BlossomAltarBlockEntity be) {
		if (state.getValue(BlossomAltarBlock.ACTIVE)) {
			be.progress = Math.min(MAX_PROGRESS, be.progress + 1);
		} else {
			be.progress = 0;
		}
	}

	public int getProgress() {
		return this.progress;
	}

	public int getCurrentRitualId() {
		return this.currentRitualId;
	}

	private void syncToClients() {
		if (this.level != null && !this.level.isClientSide()) {
			BlockState state = this.getBlockState();
			this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
		}
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, BlossomAltarBlockEntity be) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return;
		}

		RitualMatch match = be.findMatchingRitual();
		if (match == null) {
			be.resetIdle(serverLevel, pos, state, 0);
			return;
		}

		be.currentRitualId = match.ritualId;

		// 校验周围 8 盆花完整度
		if (BlossomAltarBlock.countMissingFlowerPots(serverLevel, pos) > 0) {
			be.resetIdle(serverLevel, pos, state, 3);
			return;
		}

		// 春息结晶额外校验群系（繁花森林 / 向日葵平原）
		if (match.requiresSpringBiome && !isSpringCrystalBiome(serverLevel, pos)) {
			be.resetIdle(serverLevel, pos, state, 2);
			return;
		}

		// 检查输出槽可容纳成品
		ItemStack output = be.items.get(SLOT_OUTPUT);
		if (!output.isEmpty()) {
			if (!ItemStack.isSameItemSameComponents(output, match.result)
					|| output.getCount() + match.result.getCount() > output.getMaxStackSize()) {
				be.resetIdle(serverLevel, pos, state, 0);
				return;
			}
		}

		// 满足全部条件：推进祭坛仪式与光效演出！
		be.statusCode = 1;
		be.progress++;
		if (!state.getValue(BlossomAltarBlock.ACTIVE)) {
			serverLevel.setBlock(pos, state.setValue(BlossomAltarBlock.ACTIVE, true), 3);
		}

		if (be.progress % 3 == 0) {
			spawnRitualChannelingParticles(serverLevel, pos, match, be.progress);
		}
		if (be.progress == 1) {
			serverLevel.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.75F, 1.25F);
			be.syncToClients();
		} else if (be.progress % 10 == 0) {
			be.syncToClients();
		}

		if (be.progress >= MAX_PROGRESS) {
			be.finishRitual(serverLevel, pos, match);
			be.progress = 0;
			be.syncToClients();
		}
		be.setChanged();
	}

	private void resetIdle(ServerLevel level, BlockPos pos, BlockState state, int nextStatus) {
		boolean dirty = this.progress != 0 || this.statusCode != nextStatus;
		this.progress = 0;
		this.statusCode = nextStatus;
		if (nextStatus == 0) {
			this.currentRitualId = RITUAL_NONE;
		}
		if (state.getValue(BlossomAltarBlock.ACTIVE)) {
			level.setBlock(pos, state.setValue(BlossomAltarBlock.ACTIVE, false), 3);
		}
		if (dirty) {
			this.setChanged();
			this.syncToClients();
		}
	}

	private void finishRitual(ServerLevel level, BlockPos pos, RitualMatch match) {
		// 按槽位消耗对应数量材料
		for (int i = 0; i < 3; i++) {
			if (match.consumeCounts[i] > 0) {
				this.items.get(i).shrink(match.consumeCounts[i]);
			}
		}

		ItemStack out = this.items.get(SLOT_OUTPUT);
		if (out.isEmpty()) {
			this.items.set(SLOT_OUTPUT, match.result.copy());
		} else {
			out.grow(match.result.getCount());
		}

		// 完成瞬间：彩色花瓣盛大爆裂 + 神圣和弦音效！
		level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1.0F, 1.2F);
		level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.3F, 1.1F);

		double cx = pos.getX() + 0.5;
		double cy = pos.getY() + 1.15;
		double cz = pos.getZ() + 0.5;
		for (FlowerCoreType t : FlowerCoreType.values()) {
			ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, t.primaryColorArgb());
			level.sendParticles(petal, cx, cy, cz, 8, 0.55, 0.35, 0.55, 0.08);
		}
		level.sendParticles(ParticleTypes.END_ROD, cx, cy, cz, 18, 0.45, 0.45, 0.45, 0.07);
	}

	/**
	 * 仪式过程粒子演出：周围 8 盆花闪烁飘出花瓣向中心石台汇聚，石台发出对应产物专属光柱。
	 */
	private static void spawnRitualChannelingParticles(ServerLevel level, BlockPos altarPos, RitualMatch match, int tick) {
		double cx = altarPos.getX() + 0.5;
		double cy = altarPos.getY() + 1.15;
		double cz = altarPos.getZ() + 0.5;

		int beamColor;
		if (match.ritualId == RITUAL_SPRING_CRYSTAL) {
			beamColor = SpringBreathCrystalItem.CRYSTAL_COLOR; // 淡绿光
		} else if (match.ritualId == RITUAL_FALLING_BOW) {
			float hue = (tick % 36) / 36.0F;
			beamColor = Mth.hsvToRgb(hue, 0.85F, 1.0F); // 彩虹流光
		} else {
			FlowerCoreType core = FlowerCoreType.BY_ID.apply(match.ritualId - RITUAL_CORE_BASE);
			beamColor = core.glowColor(); // 对应花神主色光
		}

		// 8 盆花依次闪烁并飘散花瓣粒子
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dz == 0) continue;
				if ((dx + dz + tick) % 2 == 0) {
					double px = altarPos.getX() + dx + 0.5;
					double py = altarPos.getY() + 0.55;
					double pz = altarPos.getZ() + dz + 0.5;
					level.sendParticles(
							new DustParticleOptions(beamColor, 0.9F),
							px, py, pz,
							1, 0.1, 0.1, 0.1, 0.02
					);
				}
			}
		}

		// 石台中心光柱强光汇聚
		level.sendParticles(
				new DustParticleOptions(beamColor, 1.35F),
				cx, cy + (tick / (double) MAX_PROGRESS) * 0.4, cz,
				5, 0.18, 0.22, 0.18, 0.02
		);
		level.sendParticles(
				ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFF000000 | beamColor),
				cx, cy, cz,
				2, 0.45, 0.25, 0.45, 0.03
		);
	}

	/**
	 * 无序匹配 3 个输入槽（槽 0/1/2）是否符合祭坛仪式配方。
	 */
	private RitualMatch findMatchingRitual() {
		// 1. 落芳弓：原版普通弓 ×1 + 春息结晶 ×1（第 3 槽需为空）
		int bowSlot = findSlot(s -> s.is(Items.BOW), 1, -1, -1);
		int crystalSlot = findSlot(s -> s.is(ModItems.SPRING_BREATH_CRYSTAL), 1, bowSlot, -1);
		if (bowSlot >= 0 && crystalSlot >= 0) {
			int thirdSlot = 3 - bowSlot - crystalSlot;
			if (this.items.get(thirdSlot).isEmpty()) {
				int[] costs = new int[3];
				costs[bowSlot] = 1;
				costs[crystalSlot] = 1;
				return new RitualMatch(RITUAL_FALLING_BOW, new ItemStack(ModItems.FALLING_BLOSSOM_BOW), costs, false);
			}
		}

		// 2. 五大花神核心：春息结晶 ×1 + 专属灵花 ×1 + 对应催化物 ×1
		int coreCrystalSlot = findSlot(s -> s.is(ModItems.SPRING_BREATH_CRYSTAL), 1, -1, -1);
		int spiritSlot = findSlot(s -> s.getItem() instanceof SpiritFlowerItem, 1, coreCrystalSlot, -1);
		if (coreCrystalSlot >= 0 && spiritSlot >= 0) {
			FlowerCoreType type = ((SpiritFlowerItem) this.items.get(spiritSlot).getItem()).getCoreType();
			Item catalyst = catalystFor(type);
			int catSlot = findSlot(s -> s.is(catalyst), 1, coreCrystalSlot, spiritSlot);
			if (catSlot >= 0) {
				int[] costs = new int[3];
				costs[coreCrystalSlot] = 1;
				costs[spiritSlot] = 1;
				costs[catSlot] = 1;
				return new RitualMatch(RITUAL_CORE_BASE + type.id(), new ItemStack(ModItems.getCore(type)), costs, false);
			}
		}

		// 3. 春息结晶：任意花尘 ×8 + 金锭 ×1 + 玻璃瓶 ×1（严格要求群系）
		int dustSlot = findSlot(s -> s.getItem() instanceof FlowerDustItem, 8, -1, -1);
		int goldSlot = findSlot(s -> s.is(Items.GOLD_INGOT), 1, dustSlot, -1);
		int bottleSlot = findSlot(s -> s.is(Items.GLASS_BOTTLE), 1, dustSlot, goldSlot);
		if (dustSlot >= 0 && goldSlot >= 0 && bottleSlot >= 0) {
			int[] costs = new int[3];
			costs[dustSlot] = 8;
			costs[goldSlot] = 1;
			costs[bottleSlot] = 1;
			return new RitualMatch(RITUAL_SPRING_CRYSTAL, new ItemStack(ModItems.SPRING_BREATH_CRYSTAL), costs, true);
		}

		return null;
	}

	private int findSlot(java.util.function.Predicate<ItemStack> predicate, int minCount, int skipA, int skipB) {
		for (int i = 0; i < 3; i++) {
			if (i == skipA || i == skipB) continue;
			ItemStack s = this.items.get(i);
			if (!s.isEmpty() && s.getCount() >= minCount && predicate.test(s)) {
				return i;
			}
		}
		return -1;
	}

	private record RitualMatch(int ritualId, ItemStack result, int[] consumeCounts, boolean requiresSpringBiome) {}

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
		output.putInt("RitualId", this.currentRitualId);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.items.clear();
		ContainerHelper.loadAllItems(input, this.items);
		this.progress = input.getIntOr("Progress", 0);
		this.currentRitualId = input.getIntOr("RitualId", RITUAL_NONE);
	}

	@Override
	public Component getDisplayName() {
		return Component.translatable("container.floral_shadow.blossom_altar");
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
		return new BlossomAltarMenu(containerId, playerInv, this, this.dataAccess);
	}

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
