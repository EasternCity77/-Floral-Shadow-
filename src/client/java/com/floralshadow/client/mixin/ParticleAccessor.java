package com.floralshadow.client.mixin;

import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 客户端粒子状态访问器：用于读取蓄力期间实时粒子的坐标与速度，
 * 在满蓄瞬间对其施加真实径向气旋冲量，将眼前遮挡视线的花瓣与花雾物理吹散！
 */
@Mixin(Particle.class)
public interface ParticleAccessor {
	@Accessor("x")
	double floralShadow$getX();

	@Accessor("y")
	double floralShadow$getY();

	@Accessor("z")
	double floralShadow$getZ();

	@Accessor("xd")
	double floralShadow$getXd();

	@Accessor("yd")
	double floralShadow$getYd();

	@Accessor("zd")
	double floralShadow$getZd();

	@Accessor("age")
	int floralShadow$getAge();

	@Accessor("age")
	void floralShadow$setAge(int age);
}
