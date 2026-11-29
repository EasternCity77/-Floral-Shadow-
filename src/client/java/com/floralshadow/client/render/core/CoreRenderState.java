package com.floralshadow.client.render.core;

import com.floralshadow.core.FlowerCoreType;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * 五大花神核心 3D 实时渲染状态快照（不可变 Record，完美契合 26.3 延迟 SubmitNodeCollector）：
 * 同步核心种类、充盈/枯萎/耗尽三态、逐阳烬昼夜光照感知与连续 144Hz 动画时钟。
 */
public record CoreRenderState(
		FlowerCoreType coreType,
		boolean withered,
		boolean depleted,
		boolean sunInDaylight,
		float durabilityRatio,
		float animTimeSec,
		ItemDisplayContext displayContext
) {
	public static final CoreRenderState DEFAULT = new CoreRenderState(
			FlowerCoreType.REDTHORN, false, false, true, 1.0F, 0.0F, ItemDisplayContext.GROUND
	);

	public boolean isActiveGlow() {
		return !this.depleted;
	}
}
