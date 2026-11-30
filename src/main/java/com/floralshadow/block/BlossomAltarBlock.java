package com.floralshadow.block;

import com.floralshadow.block.entity.BlossomAltarBlockEntity;
import com.floralshadow.registry.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 花神石台（花神祭坛核心方块）：
 * - 必须与周围同一水平面 8 格的「种有花的原版花盆」组成完整花神祭坛后方可开启仪式；
 * - 完整时飘落淡雅花瓣并打开祭坛 GUI；缺失时爆发红色错误粒子并在 ActionBar 提示缺口数量。
 */
public class BlossomAltarBlock extends BaseEntityBlock {
	public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
	private static final VoxelShape SHAPE = Shapes.or(
			Block.box(1.0, 0.0, 1.0, 15.0, 3.0, 15.0),
			Block.box(3.0, 3.0, 3.0, 13.0, 11.0, 13.0),
			Block.box(0.5, 11.0, 0.5, 15.5, 14.5, 15.5)
	);

	public BlossomAltarBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, false));
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(ACTIVE);
	}

	/**
	 * 校验以石台为中心、同一水平面 8 个方向是否均放置了「种有任意花朵的花盆」。
	 *
	 * @return 缺少的花盆数量（0 表示祭坛结构完整）
	 */
	public static int countMissingFlowerPots(Level level, BlockPos altarPos) {
		int missing = 0;
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dz == 0) continue;
				BlockState neighbor = level.getBlockState(altarPos.offset(dx, 0, dz));
				if (!(neighbor.getBlock() instanceof FlowerPotBlock pot) || pot.getPotted() == Blocks.AIR) {
					missing++;
				}
			}
		}
		return missing;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new BlossomAltarBlockEntity(pos, state);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
			int missing = countMissingFlowerPots(serverLevel, pos);
			if (missing > 0) {
				// 结构不完整：散发红色错误粒子 + ActionBar 明确提示
				serverLevel.sendParticles(
						new DustParticleOptions(0xE8283B, 1.25F),
						pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
						16, 0.55, 0.25, 0.55, 0.02
				);
				serverLevel.playSound(null, pos, SoundEvents.VILLAGER_NO, SoundSource.BLOCKS, 0.7F, 0.9F);
				player.sendOverlayMessage(
						Component.translatable("message.floral_shadow.altar_incomplete", missing)
								.withStyle(ChatFormatting.RED)
				);
				return InteractionResult.SUCCESS;
			}

			// 结构完整：石台周围飘落淡雅花瓣粒子，打开花神祭坛 GUI
			ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFFF2B6C8);
			serverLevel.sendParticles(
					petal,
					pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5,
					10, 0.65, 0.25, 0.65, 0.02
			);
			if (serverLevel.getBlockEntity(pos) instanceof BlossomAltarBlockEntity altar) {
				player.openMenu(altar);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) {
			return createTickerHelper(type, ModBlockEntities.BLOSSOM_ALTAR, BlossomAltarBlockEntity::clientTick);
		}
		return createTickerHelper(type, ModBlockEntities.BLOSSOM_ALTAR, BlossomAltarBlockEntity::serverTick);
	}
}
