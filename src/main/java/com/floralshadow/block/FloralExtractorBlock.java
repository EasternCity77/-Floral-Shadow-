package com.floralshadow.block;

import com.floralshadow.block.entity.FloralExtractorBlockEntity;
import com.floralshadow.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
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
 * 独立早期花艺方块「萃花台」：
 * 用于将 5 种绑定原版花 + 4 份对应花尘淬炼为 5 种发光「专属灵花」，
 * 自带花瓣逐瓣盛开进度动画 UI 与 3D 实时花艺萃取台渲染。
 */
public class FloralExtractorBlock extends BaseEntityBlock {
	public static final BooleanProperty WORKING = BooleanProperty.create("working");
	private static final VoxelShape SHAPE = Shapes.or(
			Block.box(1.0, 0.0, 1.0, 3.5, 10.0, 3.5),
			Block.box(12.5, 0.0, 1.0, 15.0, 10.0, 3.5),
			Block.box(1.0, 0.0, 12.5, 3.5, 10.0, 15.0),
			Block.box(12.5, 0.0, 12.5, 15.0, 10.0, 15.0),
			Block.box(1.5, 3.0, 1.5, 14.5, 4.5, 14.5),
			Block.box(0.0, 10.0, 0.0, 16.0, 12.8, 16.0),
			Block.box(6.5, 12.8, 4.0, 14.5, 14.8, 12.0)
	);

	public FloralExtractorBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(WORKING, false));
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(WORKING);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new FloralExtractorBlockEntity(pos, state);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof FloralExtractorBlockEntity extractor) {
			player.openMenu(extractor);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) {
			return createTickerHelper(type, ModBlockEntities.FLORAL_EXTRACTOR, FloralExtractorBlockEntity::clientTick);
		}
		return createTickerHelper(type, ModBlockEntities.FLORAL_EXTRACTOR, FloralExtractorBlockEntity::serverTick);
	}
}
