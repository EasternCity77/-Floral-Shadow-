package com.floralshadow.client.mixin;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
import java.util.Queue;

/**
 * 暴露 Minecraft 26.3 ParticleEngine 的活跃粒子分组与待加入队列，
 * 用于实现跨射击轮次的全局箭气视锥清屏力场与离弦卷风物理。
 */
@Mixin(ParticleEngine.class)
public interface ParticleEngineAccessor {
	@Accessor("particles")
	Map<ParticleRenderType, ParticleGroup<?>> floralShadow$getParticles();

	@Accessor("particlesToAdd")
	Queue<Particle> floralShadow$getParticlesToAdd();
}
