package com.floralshadow.client.render.bow;

import com.floralshadow.core.FlowerCoreType;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * 落芳弓 3D 实时渲染状态快照（每帧由 ItemModel 提取并传递给 SpecialModelRenderer）：
 * 完整封装核心类型、枯萎/耗尽状态、144Hz 丝滑连续拉弓进度（0.0..1.0）、逐阳烬实时昼夜光合态、连续动画时钟与手持场景。
 */
public record BowRenderState(
		FlowerCoreType activeCore,
		FlowerCoreType socketedCore,
		boolean withered,
		boolean depleted,
		boolean drawing,
		float pullProgress,
		boolean sunInDaylight,
		float animTimeSec,
		ItemDisplayContext displayContext
) {
	public static final BowRenderState DEFAULT = new BowRenderState(
			null, null, false, false, false, 0.0F, true, 0.0F, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
	);

	public boolean isFullCharge() {
		return drawing && pullProgress >= 0.995F;
	}
}
