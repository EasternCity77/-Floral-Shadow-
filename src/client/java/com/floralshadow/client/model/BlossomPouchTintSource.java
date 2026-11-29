package com.floralshadow.client.model;

import com.floralshadow.item.BlossomPouchItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * 缀花囊刺绣动态染色源（floral_shadow:pouch_embroidery）：
 * - 空囊：柔和淡金色；
 * - 单一主导花尘：呈现对应花尘色彩；
 * - 多种花尘均衡混合：柔和流光彩虹渐变色。
 */
public record BlossomPouchTintSource() implements ItemTintSource {
	public static final MapCodec<BlossomPouchTintSource> MAP_CODEC = MapCodec.unit(new BlossomPouchTintSource());
	private static final int EMPTY_EMBROIDERY_COLOR = 0xFFE8D39E;

	@Override
	public int calculate(ItemStack stack, ClientLevel level, LivingEntity entity) {
		BlossomPouchItem.EmbroideryColorState state = BlossomPouchItem.analyzeEmbroideryState(stack);
		if (state.empty()) {
			return EMPTY_EMBROIDERY_COLOR;
		}
		if (state.mixed()) {
			float hue = ((System.currentTimeMillis() % 4500L) / 4500.0F);
			return Mth.hsvToArgb(hue, 0.72F, 0.96F, 255);
		}
		return state.dominantType() != null ? state.dominantType().primaryColorArgb() : EMPTY_EMBROIDERY_COLOR;
	}

	@Override
	public MapCodec<? extends ItemTintSource> type() {
		return MAP_CODEC;
	}
}
