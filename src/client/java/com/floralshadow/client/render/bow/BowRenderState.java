package com.floralshadow.client.render.bow;

import com.floralshadow.core.FlowerCoreType;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * 落芳弓 3D 实时渲染状态快照（每帧由 ItemModel 提取并传递给 SpecialModelRenderer）：
 * 完整封装核心类型、枯萎/耗尽状态、144Hz 丝滑连续拉弓进度（0.0..1.0）、连续动画时钟与手持展示场景。
 * 同时为 M3.2 五大核心专属 3D 旋转绽放主花预留全部状态驱动数据。
 */
public record BowRenderState(
		FlowerCoreType activeCore,
		FlowerCoreType socketedCore,
		boolean withered,
		boolean depleted,
		boolean drawing,
		float pullProgress,
		float animTimeSec,
		ItemDisplayContext displayContext
) {
	public static final BowRenderState DEFAULT = new BowRenderState(
			null, null, false, false, false, 0.0F, 0.0F, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
	);

	public boolean isFullCharge() {
		return drawing && pullProgress >= 0.995F;
	}
}
