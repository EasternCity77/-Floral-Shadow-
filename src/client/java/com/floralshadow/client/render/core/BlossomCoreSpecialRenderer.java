package com.floralshadow.client.render.core;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.BlossomCoreItem;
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
 * 五大花神核心 M3-B 重构版「镂空圣匣 × 完整高面数 3D 灵花」渲染器（4× 精密坐标系 · scale 0.25F）：
 * 1. 直接复用已验收的 256×256 灵花图集渲染高面数花冠本体与花蕊灵脉微光（100% 清晰无遮挡！）；
 * 2. 叠加 256×256 专属纤细镂空圣匣外框与符文宝石辉光；
 * 3. 幽兰魄独享单层极薄脉络半透明轻纱蝶翼（零穿插无雾感）；
 * 4. 实时联动充盈 / 枯萎(<20%) / 耗尽(0) 三态色彩与发光熄灭，以及逐阳烬昼夜调光！
 */
public final class BlossomCoreSpecialRenderer implements SpecialModelRenderer<CoreRenderState> {
	private static final float HIGH_RES_SCALE = 0.25F;

	private static final Map<FlowerCoreType, Identifier> FLOWER_TEXTURES = new EnumMap<>(FlowerCoreType.class);
	private static final Map<FlowerCoreType, Identifier> FLOWER_EMISSIVE = new EnumMap<>(FlowerCoreType.class);
	private static final Map<FlowerCoreType, Identifier> RELIQUARY_TEXTURES = new EnumMap<>(FlowerCoreType.class);
	private static final Map<FlowerCoreType, Identifier> RELIQUARY_EMISSIVE = new EnumMap<>(FlowerCoreType.class);

	static {
		FLOWER_TEXTURES.put(FlowerCoreType.REDTHORN, FloralShadowMod.id("textures/entity/flower/flower_crimson_rose.png"));
		FLOWER_TEXTURES.put(FlowerCoreType.SLUMBER, FloralShadowMod.id("textures/entity/flower/flower_slumber_poppy.png"));
		FLOWER_TEXTURES.put(FlowerCoreType.ORCHID, FloralShadowMod.id("textures/entity/flower/flower_spirit_orchid.png"));
		FLOWER_TEXTURES.put(FlowerCoreType.SUN_EMBER, FloralShadowMod.id("textures/entity/flower/flower_solar_sunflower.png"));
		FLOWER_TEXTURES.put(FlowerCoreType.WITHER_CURSE, FloralShadowMod.id("textures/entity/flower/flower_withered_rose.png"));

		FLOWER_EMISSIVE.put(FlowerCoreType.REDTHORN, FloralShadowMod.id("textures/entity/flower/flower_crimson_rose_emissive.png"));
		FLOWER_EMISSIVE.put(FlowerCoreType.SLUMBER, FloralShadowMod.id("textures/entity/flower/flower_slumber_poppy_emissive.png"));
		FLOWER_EMISSIVE.put(FlowerCoreType.ORCHID, FloralShadowMod.id("textures/entity/flower/flower_spirit_orchid_emissive.png"));
		FLOWER_EMISSIVE.put(FlowerCoreType.SUN_EMBER, FloralShadowMod.id("textures/entity/flower/flower_solar_sunflower_emissive.png"));
		FLOWER_EMISSIVE.put(FlowerCoreType.WITHER_CURSE, FloralShadowMod.id("textures/entity/flower/flower_withered_rose_emissive.png"));

		RELIQUARY_TEXTURES.put(FlowerCoreType.REDTHORN, FloralShadowMod.id("textures/entity/core/reliquary_redthorn.png"));
		RELIQUARY_TEXTURES.put(FlowerCoreType.SLUMBER, FloralShadowMod.id("textures/entity/core/reliquary_slumber.png"));
		RELIQUARY_TEXTURES.put(FlowerCoreType.ORCHID, FloralShadowMod.id("textures/entity/core/reliquary_orchid.png"));
		RELIQUARY_TEXTURES.put(FlowerCoreType.SUN_EMBER, FloralShadowMod.id("textures/entity/core/reliquary_sun_ember.png"));
		RELIQUARY_TEXTURES.put(FlowerCoreType.WITHER_CURSE, FloralShadowMod.id("textures/entity/core/reliquary_wither_curse.png"));

		RELIQUARY_EMISSIVE.put(FlowerCoreType.REDTHORN, FloralShadowMod.id("textures/entity/core/reliquary_redthorn_emissive.png"));
		RELIQUARY_EMISSIVE.put(FlowerCoreType.SLUMBER, FloralShadowMod.id("textures/entity/core/reliquary_slumber_emissive.png"));
		RELIQUARY_EMISSIVE.put(FlowerCoreType.ORCHID, FloralShadowMod.id("textures/entity/core/reliquary_orchid_emissive.png"));
		RELIQUARY_EMISSIVE.put(FlowerCoreType.SUN_EMBER, FloralShadowMod.id("textures/entity/core/reliquary_sun_ember_emissive.png"));
		RELIQUARY_EMISSIVE.put(FlowerCoreType.WITHER_CURSE, FloralShadowMod.id("textures/entity/core/reliquary_wither_curse_emissive.png"));
	}

	private final Map<FlowerCoreType, Model<CoreRenderState>> bloomModels = new EnumMap<>(FlowerCoreType.class);
	private final Map<FlowerCoreType, Model<CoreRenderState>> reliquaryModels = new EnumMap<>(FlowerCoreType.class);
	private final BlossomCoreModels.OrchidGossamerWingsModel orchidGossamerWings;

	public BlossomCoreSpecialRenderer() {
		this.bloomModels.put(FlowerCoreType.REDTHORN, new BlossomCoreModels.RedthornCoreBloomModel(
				BlossomCoreModels.RedthornCoreBloomModel.createLayerDefinition().bakeRoot()
		));
		this.reliquaryModels.put(FlowerCoreType.REDTHORN, new BlossomCoreModels.RedthornReliquaryModel(
				BlossomCoreModels.RedthornReliquaryModel.createLayerDefinition().bakeRoot()
		));

		this.bloomModels.put(FlowerCoreType.SLUMBER, new BlossomCoreModels.SlumberCoreBloomModel(
				BlossomCoreModels.SlumberCoreBloomModel.createLayerDefinition().bakeRoot()
		));
		this.reliquaryModels.put(FlowerCoreType.SLUMBER, new BlossomCoreModels.SlumberReliquaryModel(
				BlossomCoreModels.SlumberReliquaryModel.createLayerDefinition().bakeRoot()
		));

		this.bloomModels.put(FlowerCoreType.ORCHID, new BlossomCoreModels.OrchidCoreBloomModel(
				BlossomCoreModels.OrchidCoreBloomModel.createLayerDefinition().bakeRoot()
		));
		this.reliquaryModels.put(FlowerCoreType.ORCHID, new BlossomCoreModels.OrchidReliquaryModel(
				BlossomCoreModels.OrchidReliquaryModel.createLayerDefinition().bakeRoot()
		));
		this.orchidGossamerWings = new BlossomCoreModels.OrchidGossamerWingsModel(
				BlossomCoreModels.OrchidGossamerWingsModel.createLayerDefinition().bakeRoot()
		);

		this.bloomModels.put(FlowerCoreType.SUN_EMBER, new BlossomCoreModels.SunEmberCoreBloomModel(
				BlossomCoreModels.SunEmberCoreBloomModel.createLayerDefinition().bakeRoot()
		));
		this.reliquaryModels.put(FlowerCoreType.SUN_EMBER, new BlossomCoreModels.SunEmberReliquaryModel(
				BlossomCoreModels.SunEmberReliquaryModel.createLayerDefinition().bakeRoot()
		));

		this.bloomModels.put(FlowerCoreType.WITHER_CURSE, new BlossomCoreModels.WitherCurseCoreBloomModel(
				BlossomCoreModels.WitherCurseCoreBloomModel.createLayerDefinition().bakeRoot()
		));
		this.reliquaryModels.put(FlowerCoreType.WITHER_CURSE, new BlossomCoreModels.WitherCurseReliquaryModel(
				BlossomCoreModels.WitherCurseReliquaryModel.createLayerDefinition().bakeRoot()
		));
	}

	@Override
	public void submit(
			CoreRenderState state,
			PoseStack poseStack,
			SubmitNodeCollector collector,
			int packedLight,
			int packedOverlay,
			boolean hasFoil,
			int outlineColor
	) {
		CoreRenderState rs = state != null ? state : CoreRenderState.DEFAULT;
		FlowerCoreType type = rs.coreType() != null ? rs.coreType() : FlowerCoreType.REDTHORN;

		Model<CoreRenderState> bloom = this.bloomModels.get(type);
		Model<CoreRenderState> reliquary = this.reliquaryModels.get(type);
		Identifier flowerTex = FLOWER_TEXTURES.get(type);
		Identifier flowerEmit = FLOWER_EMISSIVE.get(type);
		Identifier relTex = RELIQUARY_TEXTURES.get(type);
		Identifier relEmit = RELIQUARY_EMISSIVE.get(type);

		poseStack.pushPose();
		poseStack.translate(0.5F, 0.5F, 0.5F);
		poseStack.scale(HIGH_RES_SCALE, HIGH_RES_SCALE, HIGH_RES_SCALE);

		int bodyTint = computeBodyTint(rs, type);
		float t = rs.animTimeSec();
		float pulse = rs.withered()
				? (0.42F + 0.36F * Mth.sin(t * 7.5F))
				: (0.86F + 0.14F * Mth.sin(t * 2.8F));
		float glowBase = computeGlowStrength(rs, type);

		// 1. 中心高面数 3D 灵花花冠本体（100% 清晰保真！）
		collector.submitModel(
				bloom, rs, poseStack,
				RenderTypes.entityCutout(flowerTex),
				packedLight, packedOverlay, bodyTint, null, outlineColor
		);
		if (rs.isActiveGlow()) {
			collector.submitModel(
					bloom, rs, poseStack,
					RenderTypes.entityTranslucentEmissive(flowerEmit),
					LightCoordsUtil.FULL_BRIGHT, packedOverlay, argb(glowBase * pulse, 0xFFFFFF), null, 0
			);
		}

		// 2. 外围开放式镂空神圣丝框 + 动态星环/日轮/符文碎晶
		collector.submitModel(
				reliquary, rs, poseStack,
				RenderTypes.entityCutout(relTex),
				packedLight, packedOverlay, bodyTint, null, outlineColor
		);
		if (rs.isActiveGlow()) {
			collector.submitModel(
					reliquary, rs, poseStack,
					RenderTypes.entityTranslucentEmissive(relEmit),
					LightCoordsUtil.FULL_BRIGHT, packedOverlay, argb(glowBase * 0.92F * pulse, 0xFFFFFF), null, 0
			);
		}

		// 3. 幽兰魄专属：单层极薄半透明脉络轻纱蝶翼（零交叉、零发糊！）
		if (type == FlowerCoreType.ORCHID && !rs.depleted()) {
			float wingA = rs.withered() ? 0.45F : 0.88F;
			collector.submitModel(
					this.orchidGossamerWings, rs, poseStack,
					RenderTypes.entityTranslucent(relTex),
					LightCoordsUtil.FULL_BRIGHT, packedOverlay, argb(wingA, 0xFFFFFF), null, 0
			);
			collector.submitModel(
					this.orchidGossamerWings, rs, poseStack,
					RenderTypes.entityTranslucentEmissive(relEmit),
					LightCoordsUtil.FULL_BRIGHT, packedOverlay, argb(wingA * 0.55F * pulse, 0xFFFFFF), null, 0
			);
		}

		poseStack.popPose();
	}

	private static int computeBodyTint(CoreRenderState rs, FlowerCoreType type) {
		if (rs.depleted()) {
			return 0xFF727078;
		}
		if (rs.withered()) {
			return 0xFFAAA0A8;
		}
		if (type == FlowerCoreType.SUN_EMBER && !rs.sunInDaylight()) {
			return 0xFFE6D0A2;
		}
		return 0xFFFFFFFF;
	}

	private static float computeGlowStrength(CoreRenderState rs, FlowerCoreType type) {
		if (rs.withered()) {
			return 0.28F;
		}
		if (type == FlowerCoreType.SUN_EMBER) {
			return rs.sunInDaylight() ? 0.92F : 0.42F;
		}
		if (type == FlowerCoreType.WITHER_CURSE) {
			return 0.92F;
		}
		return 0.78F;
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
		this.reliquaryModels.get(FlowerCoreType.SUN_EMBER).root().getExtentsForGui(ps, consumer);
	}

	@Override
	public CoreRenderState extractArgument(ItemStack stack) {
		FlowerCoreType type = stack.getItem() instanceof BlossomCoreItem core ? core.getCoreType() : FlowerCoreType.REDTHORN;
		boolean withered = BlossomCoreItem.isWithered(stack);
		boolean depleted = BlossomCoreItem.isDepleted(stack);
		float ratio = stack.getMaxDamage() > 0
				? (float) BlossomCoreItem.getRemainingDurability(stack) / stack.getMaxDamage()
				: 1.0F;
		float timeSec = (System.nanoTime() % 1_000_000_000_000L) / 1_000_000_000.0F;
		return new CoreRenderState(type, withered, depleted, true, ratio, timeSec, null);
	}
}
