package com.floralshadow.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 幽兰魄「赏金标记」状态效果（持续 30 秒，Boss 免疫）：
 * 带有该标记的目标死亡时额外掉落 1~2 朵随机原版花朵。
 */
public class BountyMarkMobEffect extends MobEffect {
	public BountyMarkMobEffect() {
		super(MobEffectCategory.HARMFUL, 0x4FC3F7);
	}
}
