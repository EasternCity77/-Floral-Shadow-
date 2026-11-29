package com.floralshadow.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 枯荣咒专属「死亡之花（临时凋零玫瑰）」：
 * - 不可破坏、无掉落物（彻底杜绝无限刷凋零玫瑰漏洞）；
 * - 仅在目标脚下为空气/杂草时生成，5 秒（100 tick）后通过计划刻自动化烟消散；
 * - 踩踏其上的生物会持续受到凋零 I 诅咒。
 */
public class TemporaryWitherRoseBlock extends Block {
	private static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 10.0, 11.0);
	public static final int LIFETIME_TICKS = 100; // 5 秒

	public TemporaryWitherRoseBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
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
		level.sendParticles(
				ParticleTypes.SMOKE,
				pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5,
				8, 0.2, 0.15, 0.2, 0.02
		);
	}

	@Override
	protected void entityInside(
			BlockState state,
			Level level,
			BlockPos pos,
			Entity entity,
			InsideBlockEffectApplier effectApplier,
			boolean isPrecise
	) {
		if (!level.isClientSide() && entity instanceof LivingEntity living) {
			living.addEffect(new MobEffectInstance(MobEffects.WITHER, 40, 0));
		}
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(2) == 0) {
			level.addParticle(
					ParticleTypes.SMOKE,
					pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.35,
					pos.getY() + 0.45,
					pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.35,
					0.0, 0.02, 0.0
			);
		}
	}
}
