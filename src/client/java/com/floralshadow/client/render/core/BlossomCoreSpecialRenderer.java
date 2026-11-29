package com.floralshadow.client.render.core;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.BlossomCoreItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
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
 * 五大花神核心 M3-B1 三层宝石封印渲染器：
 * 严格遵循「由内而外」绘制顺序，彻底避免半透明晶壳遮挡内部 3D 花朵：
 * 1. Layer 1 (entityCutout / entitySolidGlint)：专属金属底座/封印框 + 内部旋转微缩 3D 真花；
 * 2. Layer 2 (entityTranslucentEmissive)：花蕊、内瓣边缘、符文槽与宝石坠饰局部辉光；
 * 3. Layer 3 (entityTranslucent)：异形切面半透明水晶外壳 + 环绕星环/蝶翼/日冕/魂晶；
 * 4. Layer 4 (entityTranslucentEmissive)：切面棱边星光高光（枯萎态微弱闪烁，耗尽态完全熄灭）。
 */
public final class BlossomCoreSpecialRenderer implements SpecialModelRenderer<CoreRenderState> {
	private static final Identifier CRYSTAL_GLASS = FloralShadowMod.id("textures/entity/core/core_crystal_glass.png");
	private static final Identifier EMISSIVE_MASK = FloralShadowMod.id("textures/entity/core/core_emissive.png");
	private static final Map<FlowerCoreType, Identifier> CORE_TEXTURES = new EnumMap<>(FlowerCoreType.class);

	static {
		CORE_TEXTURES.put(FlowerCoreType.REDTHORN, FloralShadowMod.id("textures/entity/core/core_redthorn.png"));
		CORE_TEXTURES.put(FlowerCoreType.SLUMBER, FloralShadowMod.id("textures/entity/core/core_slumber.png"));
		CORE_TEXTURES.put(FlowerCoreType.ORCHID, FloralShadowMod.id("textures/entity/core/core_orchid.png"));
		CORE_TEXTURES.put(FlowerCoreType.SUN_EMBER, FloralShadowMod.id("textures/entity/core/core_sun_ember.png"));
		CORE_TEXTURES.put(FlowerCoreType.WITHER_CURSE, FloralShadowMod.id("textures/entity/core/core_wither_curse.png"));
	}

	private final Map<FlowerCoreType, Model<CoreRenderState>> solidModels = new EnumMap<>(FlowerCoreType.class);
	private final Map<FlowerCoreType, Model<CoreRenderState>> crystalModels = new EnumMap<>(FlowerCoreType.class);

	public BlossomCoreSpecialRenderer() {
		this.solidModels.put(FlowerCoreType.REDTHORN, new BlossomCoreModels.RedthornCoreSolidModel(
				BlossomCoreModels.RedthornCoreSolidModel.createLayerDefinition().bakeRoot()
		));
		this.crystalModels.put(FlowerCoreType.REDTHORN, new BlossomCoreModels.RedthornCoreCrystalModel(
				BlossomCoreModels.RedthornCoreCrystalModel.createLayerDefinition().bakeRoot()
		));

		this.solidModels.put(FlowerCoreType.SLUMBER, new BlossomCoreModels.SlumberCoreSolidModel(
				BlossomCoreModels.SlumberCoreSolidModel.createLayerDefinition().bakeRoot()
		));
		this.crystalModels.put(FlowerCoreType.SLUMBER, new BlossomCoreModels.SlumberCoreCrystalModel(
				BlossomCoreModels.SlumberCoreCrystalModel.createLayerDefinition().bakeRoot()
		));

		this.solidModels.put(FlowerCoreType.ORCHID, new BlossomCoreModels.OrchidCoreSolidModel(
				BlossomCoreModels.OrchidCoreSolidModel.createLayerDefinition().bakeRoot()
		));
		this.crystalModels.put(FlowerCoreType.ORCHID, new BlossomCoreModels.OrchidCoreCrystalModel(
				BlossomCoreModels.OrchidCoreCrystalModel.createLayerDefinition().bakeRoot()
		));

		this.solidModels.put(FlowerCoreType.SUN_EMBER, new BlossomCoreModels.SunEmberCoreSolidModel(
				BlossomCoreModels.SunEmberCoreSolidModel.createLayerDefinition().bakeRoot()
		));
		this.crystalModels.put(FlowerCoreType.SUN_EMBER, new BlossomCoreModels.SunEmberCoreCrystalModel(
				BlossomCoreModels.SunEmberCoreCrystalModel.createLayerDefinition().bakeRoot()
		));

		this.solidModels.put(FlowerCoreType.WITHER_CURSE, new BlossomCoreModels.WitherCurseCoreSolidModel(
				BlossomCoreModels.WitherCurseCoreSolidModel.createLayerDefinition().bakeRoot()
		));
		this.crystalModels.put(FlowerCoreType.WITHER_CURSE, new BlossomCoreModels.WitherCurseCoreCrystalModel(
				BlossomCoreModels.WitherCurseCoreCrystalModel.createLayerDefinition().bakeRoot()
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

		Model<CoreRenderState> solid = this.solidModels.get(type);
		Model<CoreRenderState> crystal = this.crystalModels.get(type);
		Identifier tex = CORE_TEXTURES.get(type);

		poseStack.pushPose();
		poseStack.translate(0.5F, 0.5F, 0.5F);
		poseStack.scale(1.02F, 1.02F, 1.02F);

		// 1. 实体金属底座 + 内部 3D 微缩花朵（由内而外最先提交！）
		RenderType baseType = hasFoil ? RenderTypes.entitySolidGlint(tex) : RenderTypes.entityCutout(tex);
		int solidTint = computeSolidTint(rs, type);
		collector.submitModel(solid, rs, poseStack, baseType, packedLight, packedOverlay, solidTint, null, outlineColor);

		float t = rs.animTimeSec();
		float pulse = rs.withered()
				? (0.45F + 0.35F * Mth.sin(t * 7.5F))
				: (0.88F + 0.12F * Mth.sin(t * 3.0F));

		// 2. 内部花蕊/符文槽局部自发光层
		if (rs.isActiveGlow()) {
			float emitAlpha = rs.withered() ? (0.24F * pulse) : (computeBaseGlowAlpha(rs, type) * pulse);
			int glowRgb = computeInnerGlowRgb(rs, type);
			collector.submitModel(
					solid, rs, poseStack,
					RenderTypes.entityTranslucentEmissive(EMISSIVE_MASK),
					LightCoordsUtil.FULL_BRIGHT, packedOverlay, argb(emitAlpha, glowRgb), null, 0
			);
		}

		// 3. 外层异形半透明切面水晶外壳 + 环绕星环/光翼/魂晶
		int crystalArgb = computeCrystalTint(rs, type);
		int crystalLight = rs.depleted() ? packedLight : LightCoordsUtil.FULL_BRIGHT;
		collector.submitModel(
				crystal, rs, poseStack,
				RenderTypes.entityTranslucent(CRYSTAL_GLASS),
				crystalLight, packedOverlay, crystalArgb, null, 0
		);

		// 4. 晶壳棱边高光与环绕能量自发光层（耗尽态彻底熄灭）
		if (rs.isActiveGlow()) {
			float rimAlpha = rs.withered() ? (0.12F * pulse) : (computeRimShimmerAlpha(rs, type) * pulse);
			int rimRgb = computeRimGlowRgb(rs, type);
			collector.submitModel(
					crystal, rs, poseStack,
					RenderTypes.entityTranslucentEmissive(CRYSTAL_GLASS),
					LightCoordsUtil.FULL_BRIGHT, packedOverlay, argb(rimAlpha, rimRgb), null, 0
			);
		}

		poseStack.popPose();
	}

	private static int computeSolidTint(CoreRenderState rs, FlowerCoreType type) {
		if (rs.depleted()) {
			return 0xFF727078;
		}
		if (rs.withered()) {
			return 0xFFACA2A8;
		}
		if (type == FlowerCoreType.SUN_EMBER && !rs.sunInDaylight()) {
			return 0xFFE6D0A2;
		}
		return 0xFFFFFFFF;
	}

	private static float computeBaseGlowAlpha(CoreRenderState rs, FlowerCoreType type) {
		if (type == FlowerCoreType.SUN_EMBER) {
			return rs.sunInDaylight() ? 0.88F : 0.42F;
		}
		return 0.72F;
	}

	private static int computeInnerGlowRgb(CoreRenderState rs, FlowerCoreType type) {
		return switch (type) {
			case REDTHORN -> 0xFF8AA8;
			case SLUMBER -> 0xF2CCFF;
			case ORCHID -> 0xB4FCFF;
			case SUN_EMBER -> rs.sunInDaylight() ? 0xFFF7BE : 0xD89E3E;
			case WITHER_CURSE -> 0x62F4FF;
		};
	}

	private static int computeCrystalTint(CoreRenderState rs, FlowerCoreType type) {
		if (rs.depleted()) {
			return argb(0.56F, 0x8E8E96);
		}
		float alpha = rs.withered() ? 0.60F : 0.80F;
		int rgb = switch (type) {
			case REDTHORN -> rs.withered() ? 0xA85868 : 0xFF486C;
			case SLUMBER -> rs.withered() ? 0x8C74A8 : 0xCC82FF;
			case ORCHID -> rs.withered() ? 0x709EA8 : 0x7CF4FF;
			case SUN_EMBER -> rs.withered() ? 0xA8884A : (rs.sunInDaylight() ? 0xFFE054 : 0xD89C3C);
			case WITHER_CURSE -> rs.withered() ? 0x6A587C : 0x8C42DC;
		};
		return argb(alpha, rgb);
	}

	private static float computeRimShimmerAlpha(CoreRenderState rs, FlowerCoreType type) {
		if (type == FlowerCoreType.SUN_EMBER) {
			return rs.sunInDaylight() ? 0.46F : 0.20F;
		}
		if (type == FlowerCoreType.WITHER_CURSE) {
			return 0.42F;
		}
		return 0.34F;
	}

	private static int computeRimGlowRgb(CoreRenderState rs, FlowerCoreType type) {
		return switch (type) {
			case REDTHORN -> 0xFFD4E0;
			case SLUMBER -> 0xF6E0FF;
			case ORCHID -> 0xE6FEFF;
			case SUN_EMBER -> rs.sunInDaylight() ? 0xFFFFE4 : 0xE8B458;
			case WITHER_CURSE -> 0x76F6FF;
		};
	}

	private static int argb(float alpha, int rgb) {
		int a = Mth.clamp((int) (alpha * 255.0F), 0, 255);
		return (a << 24) | (rgb & 0x00FFFFFF);
	}

	@Override
	public void getExtents(Consumer<Vector3fc> consumer) {
		PoseStack ps = new PoseStack();
		ps.translate(0.5F, 0.5F, 0.5F);
		ps.scale(1.02F, 1.02F, 1.02F);
		this.crystalModels.get(FlowerCoreType.SLUMBER).root().getExtentsForGui(ps, consumer);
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
