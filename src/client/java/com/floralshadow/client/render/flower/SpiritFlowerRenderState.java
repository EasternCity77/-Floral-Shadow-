package com.floralshadow.client.render.flower;

import com.floralshadow.core.FlowerCoreType;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * 五朵专属灵花 3D 实时渲染状态快照（不可变 Record，供 26.3 延迟 SubmitNodeCollector 使用）。
 */
public record SpiritFlowerRenderState(
		FlowerCoreType coreType,
		boolean sunInDaylight,
		float animTimeSec,
		ItemDisplayContext displayContext
) {
	public static final SpiritFlowerRenderState DEFAULT = new SpiritFlowerRenderState(
			FlowerCoreType.REDTHORN, true, 0.0F, ItemDisplayContext.GROUND
	);
}
