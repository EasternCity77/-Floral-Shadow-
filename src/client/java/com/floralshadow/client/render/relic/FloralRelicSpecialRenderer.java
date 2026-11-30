package com.floralshadow.client.render.relic;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.BlossomDewItem;
import com.floralshadow.item.FlowerDustItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3fc;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 5 种花尘、5 种花神凝露与春息结晶的 4× 高精 3D 动态 SpecialModelRenderer：
 * - Layer 1 (entityCutout)：256×256 精雕立体花艺器皿、叶片托盘、蝶翼与棱面晶柱（无糊雾紫膜）；
 * - Layer 2 (entityTranslucentEmissive + FULL_BRIGHT)：花尘星砂、凝露晶芯、魂火双环与春息生机的温柔呼吸辉光！
 */
public final class FloralRelicSpecialRenderer implements SpecialModelRenderer<FloralRelicRenderState> {
	private static final float HIGH_RES_SCALE = 0.25F;

	private static final Identifier DUSTS_TEX = FloralShadowMod.id("textures/entity/relic/relic_dusts.png");
	private static final Identifier DUSTS_EMIT = FloralShadowMod.id("textures/entity/relic/relic_dusts_emissive.png");
	private static final Identifier DEWS_TEX = FloralShadowMod.id("textures/entity/relic/relic_dews.png");
	private static final Identifier DEWS_EMIT = FloralShadowMod.id("textures/entity/relic/relic_dews_emissive.png");
	private static final Identifier CRYSTAL_TEX = FloralShadowMod.id("textures/entity/relic/relic_spring_crystal.png");
	private static final Identifier CRYSTAL_EMIT = FloralShadowMod.id("textures/entity/relic/relic_spring_crystal_emissive.png");

	private final Map<FlowerCoreType, FloralRelicModels.FlowerDustModel> dustModels = new EnumMap<>(FlowerCoreType.class);
	private final Map<FlowerCoreType, FloralRelicModels.BlossomDewModel> dewModels = new EnumMap<>(FlowerCoreType.class);
	private final FloralRelicModels.SpringCrystalModel crystalModel;

	public FloralRelicSpecialRenderer() {
		for (FlowerCoreType type : FlowerCoreType.values()) {
			this.dustModels.put(type, new FloralRelicModels.FlowerDustModel(
					FloralRelicModels.FlowerDustModel.createLayerDefinition(type).bakeRoot()
			));
			this.dewModels.put(type, new FloralRelicModels.BlossomDewModel(
					FloralRelicModels.BlossomDewModel.createLayerDefinition(type).bakeRoot(), type
			));
		}
		this.crystalModel = new FloralRelicModels.SpringCrystalModel(
				FloralRelicModels.SpringCrystalModel.createLayerDefinition().bakeRoot()
		);
	}

	@Override
	public void submit(
			FloralRelicRenderState state,
			PoseStack poseStack,
			SubmitNodeCollector collector,
			int packedLight,
			int packedOverlay,
			boolean hasFoil,
			int outlineColor
	) {
		FloralRelicRenderState rs = state != null ? state : FloralRelicRenderState.DEFAULT;
		FlowerCoreType type = rs.coreType() != null ? rs.coreType() : FlowerCoreType.REDTHORN;

		Model<FloralRelicRenderState> model;
		Identifier baseTex;
		Identifier emitTex;
		switch (rs.kind()) {
			case DUST -> {
				model = this.dustModels.get(type);
				baseTex = DUSTS_TEX;
				emitTex = DUSTS_EMIT;
			}
			case DEW -> {
				model = this.dewModels.get(type);
				baseTex = DEWS_TEX;
				emitTex = DEWS_EMIT;
			}
			default -> {
				model = this.crystalModel;
				baseTex = CRYSTAL_TEX;
				emitTex = CRYSTAL_EMIT;
			}
		}

		poseStack.pushPose();
		poseStack.translate(0.5F, 0.5F, 0.5F);
		poseStack.scale(HIGH_RES_SCALE, HIGH_RES_SCALE, HIGH_RES_SCALE);

		int bodyTint = (rs.kind() != FloralRelicRenderState.RelicKind.SPRING_CRYSTAL
				&& type == FlowerCoreType.SUN_EMBER && !rs.sunInDaylight()) ? 0xFFE8D0A4 : 0xFFFFFFFF;

		collector.submitModel(
				model, rs, poseStack,
				RenderTypes.entityCutout(baseTex),
				packedLight, packedOverlay, bodyTint, null, outlineColor
		);

		float pulse = 0.80F + 0.20F * Mth.sin(rs.animTimeSec() * 3.0F);
		float glowStrength = (rs.kind() == FloralRelicRenderState.RelicKind.SPRING_CRYSTAL)
				? 0.85F
				: (type == FlowerCoreType.SUN_EMBER
					? (rs.sunInDaylight() ? 0.92F : 0.42F)
					: (type == FlowerCoreType.WITHER_CURSE ? 0.90F : 0.76F));

		collector.submitModel(
				model, rs, poseStack,
				RenderTypes.entityTranslucentEmissive(emitTex),
				LightCoordsUtil.FULL_BRIGHT, packedOverlay, argb(glowStrength * pulse, 0xFFFFFF), null, 0
		);

		poseStack.popPose();
	}

	private static int argb(float alpha, int rgb) {
		int a = Mth.clamp((int) (alpha * 255.0F), 0, 255);
		return (a << 24) | (rgb & 0x00FFFFFF);
	}

	@Override
	public void getExtents(Consumer<Vector3fc> consumer) {
		PoseStack ps = new PoseStack();
		ps.translate(0.5F, 0.5F, 0.5F);
		ps.scale(HIGH_RES_SCALE, HIGH_RES_SCALE, HIGH_RES_SCALE);
		this.crystalModel.root().getExtentsForGui(ps, consumer);
	}

	@Override
	public FloralRelicRenderState extractArgument(ItemStack stack) {
		float timeSec = (System.nanoTime() % 1_000_000_000_000L) / 1_000_000_000.0F;
		if (stack.getItem() instanceof FlowerDustItem dust) {
			return new FloralRelicRenderState(FloralRelicRenderState.RelicKind.DUST, dust.getCoreType(), true, timeSec, null);
		}
		if (stack.getItem() instanceof BlossomDewItem dew) {
			return new FloralRelicRenderState(FloralRelicRenderState.RelicKind.DEW, dew.getCoreType(), true, timeSec, null);
		}
		return new FloralRelicRenderState(FloralRelicRenderState.RelicKind.SPRING_CRYSTAL, FlowerCoreType.REDTHORN, true, timeSec, null);
	}
}
