package com.floralshadow.client.mixin;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleGroup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Queue;

/**
 * 暴露 Minecraft 26.3 ParticleGroup 内部的活跃粒子队列。
 */
@Mixin(ParticleGroup.class)
public interface ParticleGroupAccessor {
	@Accessor("particles")
	Queue<Particle> floralShadow$getGroupParticles();
}
