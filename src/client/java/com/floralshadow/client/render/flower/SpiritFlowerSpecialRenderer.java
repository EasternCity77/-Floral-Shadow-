package com.floralshadow.client.render.flower;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.SpiritFlowerItem;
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
 * 五朵专属灵花高面数 3D 动态渲染器（4× 精密植物坐标系 + 256×256 Alpha 异形花瓣 + 精准局部自发光）：
 * - 主动摒弃会把精致花瓣糊成紫雾的原版附魔反光膜（entitySolidGlint），
 *   改由两层高保真管线呈现：
 *   1. Layer 1 (entityCutout)：256×256 手绘 Alpha 异形曲面花瓣、锯齿/羽裂/兰剑叶片与茎干；
 *   2. Layer 2 (entityTranslucentEmissive + FULL_BRIGHT)：花蕊、脉络、瓣缘与悬浮灵光花粉的温柔呼吸辉光！
 */
public final class SpiritFlowerSpecialRenderer implements SpecialModelRenderer<SpiritFlowerRenderState> {
	private static final float HIGH_RES_MODEL_SCALE = 0.25F;

	private static final Map<FlowerCoreType, Identifier> BASE_TEXTURES = new EnumMap<>(FlowerCoreType.class);
	private static final Map<FlowerCoreType, Identifier> EMISSIVE_TEXTURES = new EnumMap<>(FlowerCoreType.class);

	static {
		BASE_TEXTURES.put(FlowerCoreType.REDTHORN, FloralShadowMod.id("textures/entity/flower/flower_crimson_rose.png"));
		BASE_TEXTURES.put(FlowerCoreType.SLUMBER, FloralShadowMod.id("textures/entity/flower/flower_slumber_poppy.png"));
		BASE_TEXTURES.put(FlowerCoreType.ORCHID, FloralShadowMod.id("textures/entity/flower/flower_spirit_orchid.png"));
		BASE_TEXTURES.put(FlowerCoreType.SUN_EMBER, FloralShadowMod.id("textures/entity/flower/flower_solar_sunflower.png"));
		BASE_TEXTURES.put(FlowerCoreType.WITHER_CURSE, FloralShadowMod.id("textures/entity/flower/flower_withered_rose.png"));

		EMISSIVE_TEXTURES.put(FlowerCoreType.REDTHORN, FloralShadowMod.id("textures/entity/flower/flower_crimson_rose_emissive.png"));
		EMISSIVE_TEXTURES.put(FlowerCoreType.SLUMBER, FloralShadowMod.id("textures/entity/flower/flower_slumber_poppy_emissive.png"));
		EMISSIVE_TEXTURES.put(FlowerCoreType.ORCHID, FloralShadowMod.id("textures/entity/flower/flower_spirit_orchid_emissive.png"));
		EMISSIVE_TEXTURES.put(FlowerCoreType.SUN_EMBER, FloralShadowMod.id("textures/entity/flower/flower_solar_sunflower_emissive.png"));
		EMISSIVE_TEXTURES.put(FlowerCoreType.WITHER_CURSE, FloralShadowMod.id("textures/entity/flower/flower_withered_rose_emissive.png"));
	}

	private final Map<FlowerCoreType, Model<SpiritFlowerRenderState>> flowerModels = new EnumMap<>(FlowerCoreType.class);

	public SpiritFlowerSpecialRenderer() {
		this.flowerModels.put(FlowerCoreType.REDTHORN, new SpiritFlowerModels.CrimsonRoseModel(
				SpiritFlowerModels.CrimsonRoseModel.createLayerDefinition().bakeRoot()
		));
		this.flowerModels.put(FlowerCoreType.SLUMBER, new SpiritFlowerModels.SlumberPoppyModel(
				SpiritFlowerModels.SlumberPoppyModel.createLayerDefinition().bakeRoot()
		));
		this.flowerModels.put(FlowerCoreType.ORCHID, new SpiritFlowerModels.SpiritOrchidModel(
				SpiritFlowerModels.SpiritOrchidModel.createLayerDefinition().bakeRoot()
		));
		this.flowerModels.put(FlowerCoreType.SUN_EMBER, new SpiritFlowerModels.SolarSunflowerModel(
				SpiritFlowerModels.SolarSunflowerModel.createLayerDefinition().bakeRoot()
		));
		this.flowerModels.put(FlowerCoreType.WITHER_CURSE, new SpiritFlowerModels.WitheredRoseModel(
				SpiritFlowerModels.WitheredRoseModel.createLayerDefinition().bakeRoot()
		));
	}

	@Override
	public void submit(
			SpiritFlowerRenderState state,
			PoseStack poseStack,
			SubmitNodeCollector collector,
			int packedLight,
			int packedOverlay,
			boolean hasFoil,
			int outlineColor
	) {
		SpiritFlowerRenderState rs = state != null ? state : SpiritFlowerRenderState.DEFAULT;
		FlowerCoreType type = rs.coreType() != null ? rs.coreType() : FlowerCoreType.REDTHORN;

		Model<SpiritFlowerRenderState> model = this.flowerModels.get(type);
		Identifier baseTex = BASE_TEXTURES.get(type);
		Identifier emitTex = EMISSIVE_TEXTURES.get(type);

		poseStack.pushPose();
		poseStack.translate(0.5F, 0.5F, 0.5F);
		poseStack.scale(HIGH_RES_MODEL_SCALE, HIGH_RES_MODEL_SCALE, HIGH_RES_MODEL_SCALE);

		// Layer 1：高面数 256×256 Alpha 异形曲面花朵本体（纯净保真，绝不被紫膜糊掉！）
		int bodyTint = (type == FlowerCoreType.SUN_EMBER && !rs.sunInDaylight()) ? 0xFFEAD4A8 : 0xFFFFFFFF;
		collector.submitModel(
				model, rs, poseStack,
				RenderTypes.entityCutout(baseTex),
				packedLight, packedOverlay, bodyTint, null, outlineColor
		);

		// Layer 2：花蕊、灵脉、瓣缘与悬浮花粉微粒的温柔局部自发光呼吸层
		float pulse = 0.82F + 0.18F * Mth.sin(rs.animTimeSec() * 2.8F);
		float glowStrength = (type == FlowerCoreType.SUN_EMBER)
				? (rs.sunInDaylight() ? 0.88F : 0.40F)
				: (type == FlowerCoreType.WITHER_CURSE ? 0.90F : 0.72F);
		int emitArgb = argb(glowStrength * pulse, 0xFFFFFF);

		collector.submitModel(
				model, rs, poseStack,
				RenderTypes.entityTranslucentEmissive(emitTex),
				LightCoordsUtil.FULL_BRIGHT, packedOverlay, emitArgb, null, 0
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
		ps.scale(HIGH_RES_MODEL_SCALE, HIGH_RES_MODEL_SCALE, HIGH_RES_MODEL_SCALE);
		this.flowerModels.get(FlowerCoreType.REDTHORN).root().getExtentsForGui(ps, consumer);
	}

	@Override
	public SpiritFlowerRenderState extractArgument(ItemStack stack) {
		FlowerCoreType type = stack.getItem() instanceof SpiritFlowerItem flower ? flower.getCoreType() : FlowerCoreType.REDTHORN;
		float timeSec = (System.nanoTime() % 1_000_000_000_000L) / 1_000_000_000.0F;
		return new SpiritFlowerRenderState(type, true, timeSec, null);
	}
}
