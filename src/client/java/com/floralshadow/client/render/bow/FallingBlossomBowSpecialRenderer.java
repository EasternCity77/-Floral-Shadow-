package com.floralshadow.client.render.bow;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.FallingBlossomBowItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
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
 * 落芳弓 M3-A1 三层混合材质 3D 动态渲染器：
 * - Layer 1 (entityCutout / entitySolidGlint)：5 段棱角流线反曲弓主干 + 核心专属异形外挂 + 专属 3D 旋转盛放主花；
 * - Layer 2 (entityTranslucent)：半透明水晶/灵魂青魂晶/光环材质层（如枯荣咒弓梢悬空公转魂晶与禁术菱框符文石）；
 * - Layer 3 (entityTranslucentEmissive + FULL_BRIGHT)：花蕊、瓣缘、木纹符文、发光细弦、魂晶与满蓄箭镞局部辉光！
 */
public final class FallingBlossomBowSpecialRenderer implements SpecialModelRenderer<BowRenderState> {
	private static final Identifier EMPTY_SKIN = FloralShadowMod.id("textures/entity/bow/bow_v2_empty.png");
	private static final Identifier EMISSIVE_MASK = FloralShadowMod.id("textures/entity/bow/bow_v2_emissive.png");
	private static final Identifier TRANSLUCENT_TEX = FloralShadowMod.id("textures/entity/bow/bow_v2_translucent.png");
	private static final Map<FlowerCoreType, Identifier> CORE_SKINS = new EnumMap<>(FlowerCoreType.class);

	static {
		CORE_SKINS.put(FlowerCoreType.REDTHORN, FloralShadowMod.id("textures/entity/bow/bow_v2_redthorn.png"));
		CORE_SKINS.put(FlowerCoreType.SLUMBER, FloralShadowMod.id("textures/entity/bow/bow_v2_slumber.png"));
		CORE_SKINS.put(FlowerCoreType.ORCHID, FloralShadowMod.id("textures/entity/bow/bow_v2_orchid.png"));
		CORE_SKINS.put(FlowerCoreType.SUN_EMBER, FloralShadowMod.id("textures/entity/bow/bow_v2_sun_ember.png"));
		CORE_SKINS.put(FlowerCoreType.WITHER_CURSE, FloralShadowMod.id("textures/entity/bow/bow_v2_wither_curse.png"));
	}

	private final FallingBlossomBowModel bowModel;
	private final BlossomCoreFlowerModels.RedthornRoseModel redthornRoseModel;
	private final BlossomCoreFlowerModels.WitherCurseFlowerModel witherFlowerModel;
	private final BlossomCoreFlowerModels.WitherTranslucentAuraModel witherAuraModel;

	public FallingBlossomBowSpecialRenderer() {
		this.bowModel = new FallingBlossomBowModel(FallingBlossomBowModel.createLayerDefinition().bakeRoot());
		this.redthornRoseModel = new BlossomCoreFlowerModels.RedthornRoseModel(
				BlossomCoreFlowerModels.RedthornRoseModel.createLayerDefinition().bakeRoot()
		);
		this.witherFlowerModel = new BlossomCoreFlowerModels.WitherCurseFlowerModel(
				BlossomCoreFlowerModels.WitherCurseFlowerModel.createLayerDefinition().bakeRoot()
		);
		this.witherAuraModel = new BlossomCoreFlowerModels.WitherTranslucentAuraModel(
				BlossomCoreFlowerModels.WitherTranslucentAuraModel.createLayerDefinition().bakeRoot()
		);
	}

	@Override
	public void submit(
			BowRenderState state,
			PoseStack poseStack,
			SubmitNodeCollector collector,
			int packedLight,
			int packedOverlay,
			boolean hasFoil,
			int outlineColor
	) {
		BowRenderState renderState = state != null ? state : BowRenderState.DEFAULT;

		poseStack.pushPose();
		poseStack.translate(0.5F, 0.5F, 0.5F);
		poseStack.rotateDegrees(Axis.ZP, -45.0F);
		poseStack.scale(0.96F, 0.96F, 0.96F);

		FlowerCoreType visualCore = renderState.depleted() ? null : renderState.socketedCore();
		Identifier skinTex = visualCore != null ? CORE_SKINS.getOrDefault(visualCore, EMPTY_SKIN) : EMPTY_SKIN;
		RenderType baseType = hasFoil ? RenderTypes.entitySolidGlint(skinTex) : RenderTypes.entityCutout(skinTex);
		int bodyTint = renderState.withered() ? 0xFFA2989C : 0xFFFFFFFF;

		// ==================== Layer 1：精雕 5 段流线反曲弓主干 + 核心专属外挂骨骼 ====================
		collector.submitModel(
				this.bowModel,
				renderState,
				poseStack,
				baseType,
				packedLight,
				packedOverlay,
				bodyTint,
				null,
				outlineColor
		);

		// ==================== 核心专属 3D 旋转盛放主花 + 半透明水晶能量层 ====================
		float pull = renderState.drawing() ? renderState.pullProgress() : 0.0F;
		float pulse = 0.90F + 0.10F * Mth.sin(renderState.animTimeSec() * (renderState.isFullCharge() ? 8.5F : 3.2F));
		int emissiveArgb = 0;
		boolean shouldEmit = renderState.activeCore() != null && !renderState.withered();
		if (shouldEmit) {
			float alpha = Mth.clamp((0.46F + pull * 0.52F) * pulse, 0.0F, 1.0F);
			int glowRgb = renderState.activeCore() == FlowerCoreType.WITHER_CURSE
					? 0x62F4FF
					: renderState.activeCore().glowColor();
			emissiveArgb = ((int) (alpha * 255.0F) << 24) | (glowRgb & 0x00FFFFFF);
		}

		// Layer 3a：弓身/弦/箭镞局部自发光遮罩
		if (shouldEmit) {
			collector.submitModel(
					this.bowModel,
					renderState,
					poseStack,
					RenderTypes.entityTranslucentEmissive(EMISSIVE_MASK),
					LightCoordsUtil.FULL_BRIGHT,
					packedOverlay,
					emissiveArgb,
					null,
					0
			);
		}

		// 🌹 红棘心专属：双层 10 瓣 3D 旋转盛放立体玫瑰（实体层 + 花蕊瓣缘自发光层！）
		if (visualCore == FlowerCoreType.REDTHORN) {
			collector.submitModel(
					this.redthornRoseModel,
					renderState,
					poseStack,
					baseType,
					packedLight,
					packedOverlay,
					bodyTint,
					null,
					outlineColor
			);
			if (shouldEmit) {
				collector.submitModel(
						this.redthornRoseModel,
						renderState,
						poseStack,
						RenderTypes.entityTranslucentEmissive(EMISSIVE_MASK),
						LightCoordsUtil.FULL_BRIGHT,
						packedOverlay,
						emissiveArgb,
						null,
						0
				);
			}
		}

		// 🥀 枯荣咒专属：暗黑锯齿凋零玫瑰 & 逆旋 45° 禁术菱框 + 半透明公转电光灵魂青魂晶！
		if (visualCore == FlowerCoreType.WITHER_CURSE) {
			collector.submitModel(
					this.witherFlowerModel,
					renderState,
					poseStack,
					baseType,
					packedLight,
					packedOverlay,
					bodyTint,
					null,
					outlineColor
			);
			if (shouldEmit) {
				collector.submitModel(
						this.witherFlowerModel,
						renderState,
						poseStack,
						RenderTypes.entityTranslucentEmissive(EMISSIVE_MASK),
						LightCoordsUtil.FULL_BRIGHT,
						packedOverlay,
						emissiveArgb,
						null,
						0
				);

				// 驱动 2 枚半透明电光青魂晶绕当前实时弯折后的弓梢精准公转！
				int soulCrystalTint = ((int) (Mth.clamp(0.76F + pull * 0.22F, 0.0F, 1.0F) * 255.0F) << 24) | 0x58F2FF;
				// Layer 2：半透明水晶外壳层
				collector.submitModel(
						this.witherAuraModel,
						renderState,
						poseStack,
						RenderTypes.entityTranslucent(TRANSLUCENT_TEX),
						LightCoordsUtil.FULL_BRIGHT,
						packedOverlay,
						soulCrystalTint,
						null,
						0
				);
				// Layer 3b：魂晶与 4 符文石炽亮电光灵魂青辉光核
				int soulGlowTint = ((int) (Mth.clamp((0.55F + pull * 0.45F) * pulse, 0.0F, 1.0F) * 255.0F) << 24) | 0xA8FFFF;
				collector.submitModel(
						this.witherAuraModel,
						renderState,
						poseStack,
						RenderTypes.entityTranslucentEmissive(TRANSLUCENT_TEX),
						LightCoordsUtil.FULL_BRIGHT,
						packedOverlay,
						soulGlowTint,
						null,
						0
				);
			}
		}

		poseStack.popPose();
	}

	@Override
	public void getExtents(Consumer<Vector3fc> consumer) {
		PoseStack ps = new PoseStack();
		ps.translate(0.5F, 0.5F, 0.5F);
		ps.rotateDegrees(Axis.ZP, -45.0F);
		ps.scale(0.96F, 0.96F, 0.96F);
		this.bowModel.root().getExtentsForGui(ps, consumer);
	}

	@Override
	public BowRenderState extractArgument(ItemStack stack) {
		FlowerCoreType active = FallingBlossomBowItem.getActiveCoreType(stack);
		FlowerCoreType socketed = FallingBlossomBowItem.getSocketedCoreType(stack);
		boolean withered = FallingBlossomBowItem.isCoreWithered(stack);
		boolean depleted = FallingBlossomBowItem.isCoreDepleted(stack);
		float timeSec = (System.nanoTime() % 1_000_000_000_000L) / 1_000_000_000.0F;
		return new BowRenderState(active, socketed, withered, depleted, false, 0.0F, timeSec, null);
	}
}
