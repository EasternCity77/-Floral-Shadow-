package com.floralshadow.client.render.bow;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.FallingBlossomBowItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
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
 * 落芳弓 M3-A2 全五核五形三层混合材质 3D 动态渲染器：
 * - Layer 1 (entityCutout / entitySolidGlint)：5 段饱满倒角流线反曲弓干 + 6 套全换肤 + 5 套核心专属外挂雕塑与 3D 旋转盛放主花；
 * - Layer 2 (entityTranslucent)：眠花双 ±28° 土星星环 / 幽兰两对轻纱冰蓝光翼 / 逐阳白金日冕光轮 / 枯荣弓梢公转魂晶与符文石；
 * - Layer 3 (entityTranslucentEmissive + FULL_BRIGHT)：花蕊、瓣缘、木纹符文、发光细弦、核心晶体与满蓄箭镞局部辉光（逐阳烬感知昼夜动态调光！）。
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
	private final BlossomCoreFlowerModels.SlumberFlowerModel slumberFlowerModel;
	private final BlossomCoreFlowerModels.SlumberStarRingsModel slumberRingsModel;
	private final BlossomCoreFlowerModels.OrchidFlowerModel orchidFlowerModel;
	private final BlossomCoreFlowerModels.OrchidTranslucentWingsModel orchidWingsModel;
	private final BlossomCoreFlowerModels.SunEmberFlowerModel sunEmberFlowerModel;
	private final BlossomCoreFlowerModels.SunEmberCoronaGlowModel sunCoronaGlowModel;
	private final BlossomCoreFlowerModels.WitherCurseFlowerModel witherFlowerModel;
	private final BlossomCoreFlowerModels.WitherTranslucentAuraModel witherAuraModel;

	public FallingBlossomBowSpecialRenderer() {
		this.bowModel = new FallingBlossomBowModel(FallingBlossomBowModel.createLayerDefinition().bakeRoot());

		this.redthornRoseModel = new BlossomCoreFlowerModels.RedthornRoseModel(
				BlossomCoreFlowerModels.RedthornRoseModel.createLayerDefinition().bakeRoot()
		);
		this.slumberFlowerModel = new BlossomCoreFlowerModels.SlumberFlowerModel(
				BlossomCoreFlowerModels.SlumberFlowerModel.createLayerDefinition().bakeRoot()
		);
		this.slumberRingsModel = new BlossomCoreFlowerModels.SlumberStarRingsModel(
				BlossomCoreFlowerModels.SlumberStarRingsModel.createLayerDefinition().bakeRoot()
		);
		this.orchidFlowerModel = new BlossomCoreFlowerModels.OrchidFlowerModel(
				BlossomCoreFlowerModels.OrchidFlowerModel.createLayerDefinition().bakeRoot()
		);
		this.orchidWingsModel = new BlossomCoreFlowerModels.OrchidTranslucentWingsModel(
				BlossomCoreFlowerModels.OrchidTranslucentWingsModel.createLayerDefinition().bakeRoot()
		);
		this.sunEmberFlowerModel = new BlossomCoreFlowerModels.SunEmberFlowerModel(
				BlossomCoreFlowerModels.SunEmberFlowerModel.createLayerDefinition().bakeRoot()
		);
		this.sunCoronaGlowModel = new BlossomCoreFlowerModels.SunEmberCoronaGlowModel(
				BlossomCoreFlowerModels.SunEmberCoronaGlowModel.createLayerDefinition().bakeRoot()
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

		// 枯萎态褪灰；逐阳烬夜晚态微微沉淀成暖古铜色泽
		int bodyTint = 0xFFFFFFFF;
		if (renderState.withered()) {
			bodyTint = 0xFFA2989C;
		} else if (visualCore == FlowerCoreType.SUN_EMBER && !renderState.sunInDaylight()) {
			bodyTint = 0xFFDCC8A2;
		}

		// Layer 1：5 段饱满流线反曲弓干 + 核心专属外挂骨骼
		collector.submitModel(this.bowModel, renderState, poseStack, baseType, packedLight, packedOverlay, bodyTint, null, outlineColor);

		float pull = renderState.drawing() ? renderState.pullProgress() : 0.0F;
		float pulse = 0.90F + 0.10F * Mth.sin(renderState.animTimeSec() * (renderState.isFullCharge() ? 8.5F : 3.2F));
		boolean shouldEmit = renderState.activeCore() != null && !renderState.withered();
		int emissiveArgb = 0;

		if (shouldEmit) {
			float baseGlow = (renderState.activeCore() == FlowerCoreType.SUN_EMBER && !renderState.sunInDaylight()) ? 0.25F : 0.46F;
			float alpha = Mth.clamp((baseGlow + pull * 0.52F) * pulse, 0.0F, 1.0F);
			int glowRgb = switch (renderState.activeCore()) {
				case WITHER_CURSE -> 0x62F4FF;
				case SUN_EMBER -> renderState.sunInDaylight() ? 0xFFF5B8 : 0xC89238;
				default -> renderState.activeCore().glowColor();
			};
			emissiveArgb = argb(alpha, glowRgb);

			// 弓身/弓弦/箭镞局部自发光层
			collector.submitModel(
					this.bowModel, renderState, poseStack,
					RenderTypes.entityTranslucentEmissive(EMISSIVE_MASK),
					LightCoordsUtil.FULL_BRIGHT, packedOverlay, emissiveArgb, null, 0
			);
		}

		if (visualCore != null) {
			switch (visualCore) {
				case REDTHORN -> submitEntityAndEmissive(
						collector, this.redthornRoseModel, renderState, poseStack, baseType, packedLight, packedOverlay, bodyTint, outlineColor, shouldEmit, emissiveArgb
				);
				case SLUMBER -> {
					submitEntityAndEmissive(
							collector, this.slumberFlowerModel, renderState, poseStack, baseType, packedLight, packedOverlay, bodyTint, outlineColor, shouldEmit, emissiveArgb
					);
					if (shouldEmit) {
						// 双倾斜自转半透明梦幻土星星环！
						submitTranslucentPair(
								collector, this.slumberRingsModel, renderState, poseStack, packedOverlay,
								argb(Mth.clamp(0.60F + pull * 0.28F, 0.0F, 1.0F), 0xE6B4FF),
								argb(Mth.clamp((0.42F + pull * 0.45F) * pulse, 0.0F, 1.0F), 0xFFF2D6)
						);
					}
				}
				case ORCHID -> {
					submitEntityAndEmissive(
							collector, this.orchidFlowerModel, renderState, poseStack, baseType, packedLight, packedOverlay, bodyTint, outlineColor, shouldEmit, emissiveArgb
					);
					if (shouldEmit) {
						// 两对半透明发光 3D 蝴蝶兰轻纱光翼！
						submitTranslucentPair(
								collector, this.orchidWingsModel, renderState, poseStack, packedOverlay,
								argb(Mth.clamp(0.58F + pull * 0.30F, 0.0F, 1.0F), 0x7CEEFF),
								argb(Mth.clamp((0.38F + pull * 0.48F) * pulse, 0.0F, 1.0F), 0xE6FDFF)
						);
					}
				}
				case SUN_EMBER -> {
					submitEntityAndEmissive(
							collector, this.sunEmberFlowerModel, renderState, poseStack, baseType, packedLight, packedOverlay, bodyTint, outlineColor, shouldEmit, emissiveArgb
					);
					if (shouldEmit) {
						// 炽白太阳日核 + 白天露天/满蓄光轮！
						boolean day = renderState.sunInDaylight();
						submitTranslucentPair(
								collector, this.sunCoronaGlowModel, renderState, poseStack, packedOverlay,
								argb(Mth.clamp((day ? 0.72F : 0.36F) + pull * 0.26F, 0.0F, 1.0F), day ? 0xFFF2A4 : 0xD49838),
								argb(Mth.clamp(((day ? 0.58F : 0.22F) + pull * 0.42F) * pulse, 0.0F, 1.0F), day ? 0xFFFFEA : 0xE8B458)
						);
					}
				}
				case WITHER_CURSE -> {
					submitEntityAndEmissive(
							collector, this.witherFlowerModel, renderState, poseStack, baseType, packedLight, packedOverlay, bodyTint, outlineColor, shouldEmit, emissiveArgb
					);
					if (shouldEmit) {
						// 弓梢悬空公转灵魂青魂晶 + 禁术菱框 4 符文石！
						submitTranslucentPair(
								collector, this.witherAuraModel, renderState, poseStack, packedOverlay,
								argb(Mth.clamp(0.76F + pull * 0.22F, 0.0F, 1.0F), 0x58F2FF),
								argb(Mth.clamp((0.55F + pull * 0.45F) * pulse, 0.0F, 1.0F), 0xA8FFFF)
						);
					}
				}
			}
		}

		poseStack.popPose();
	}

	private static void submitEntityAndEmissive(
			SubmitNodeCollector collector,
			Model<BowRenderState> model,
			BowRenderState state,
			PoseStack poseStack,
			RenderType baseType,
			int packedLight,
			int packedOverlay,
			int bodyTint,
			int outlineColor,
			boolean shouldEmit,
			int emissiveArgb
	) {
		collector.submitModel(model, state, poseStack, baseType, packedLight, packedOverlay, bodyTint, null, outlineColor);
		if (shouldEmit) {
			collector.submitModel(
					model, state, poseStack,
					RenderTypes.entityTranslucentEmissive(EMISSIVE_MASK),
					LightCoordsUtil.FULL_BRIGHT, packedOverlay, emissiveArgb, null, 0
			);
		}
	}

	private static void submitTranslucentPair(
			SubmitNodeCollector collector,
			Model<BowRenderState> model,
			BowRenderState state,
			PoseStack poseStack,
			int packedOverlay,
			int crystalArgb,
			int glowArgb
	) {
		collector.submitModel(
				model, state, poseStack,
				RenderTypes.entityTranslucent(TRANSLUCENT_TEX),
				LightCoordsUtil.FULL_BRIGHT, packedOverlay, crystalArgb, null, 0
		);
		collector.submitModel(
				model, state, poseStack,
				RenderTypes.entityTranslucentEmissive(TRANSLUCENT_TEX),
				LightCoordsUtil.FULL_BRIGHT, packedOverlay, glowArgb, null, 0
		);
	}

	private static int argb(float alpha, int rgb) {
		int a = Mth.clamp((int) (alpha * 255.0F), 0, 255);
		return (a << 24) | (rgb & 0x00FFFFFF);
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
		return new BowRenderState(active, socketed, withered, depleted, false, 0.0F, true, timeSec, null);
	}
}
