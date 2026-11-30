package com.floralshadow.client.render.relic;

import com.floralshadow.core.FlowerCoreType;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * 5 种花尘、5 种花神凝露与春息结晶的不可变 3D 动态渲染状态快照（适配 26.3 SubmitNodeCollector）。
 */
public record FloralRelicRenderState(
		RelicKind kind,
		FlowerCoreType coreType,
		boolean sunInDaylight,
		float animTimeSec,
		ItemDisplayContext displayContext
) {
	public enum RelicKind {
		DUST,
		DEW,
		SPRING_CRYSTAL
	}

	public static final FloralRelicRenderState DEFAULT = new FloralRelicRenderState(
			RelicKind.SPRING_CRYSTAL, FlowerCoreType.REDTHORN, true, 0.0F, ItemDisplayContext.FIXED
	);
}
