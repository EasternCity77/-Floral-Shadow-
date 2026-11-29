package com.floralshadow.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 逐阳烬「生境转化」10% 概率触发的临时圣光微粒光源方块：
 * - 亮度 15、无碰撞、可被替换、无掉落，30 秒（600 tick）后自动消散；
 * - 提供明媚照明与金色日冕光尘，不破坏地形建筑也不刷萤石。
 */
public class TemporarySunlightOrbBlock extends Block {
	public static final int LIFETIME_TICKS = 600; // 30 秒
	private static final DustParticleOptions SUN_GLOW = new DustParticleOptions(0xFFE27A, 1.0F);

	public TemporarySunlightOrbBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.INVISIBLE;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		super.onPlace(state, level, pos, oldState, movedByPiston);
		if (!level.isClientSide()) {
			level.scheduleTick(pos, this, LIFETIME_TICKS);
		}
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		level.removeBlock(pos, false);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		level.addParticle(
				SUN_GLOW,
				pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.35,
				pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 0.35,
				pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.35,
				0.0, 0.015, 0.0
		);
	}
}
