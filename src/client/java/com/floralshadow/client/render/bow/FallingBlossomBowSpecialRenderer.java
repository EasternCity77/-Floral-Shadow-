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
 * 落芳弓 3D 实时动态渲染器（M3.1）：
 * - 支持全部 6 套核心全换肤贴图（空弓原木 / 红棘黑檀 / 眠花星木 / 幽兰冰木 / 逐阳鎏金 / 枯荣黑曜）；
 * - 支持枯萎态降饱和褪色与附魔流光；
 * - 激活核心时叠加专属自发光遮罩层（弓臂符文线、弓梢花苞、发光弓弦、核心宝石、满蓄箭镞随拉弓进度丝滑增亮！）。
 */
public final class FallingBlossomBowSpecialRenderer implements SpecialModelRenderer<BowRenderState> {
	private static final Identifier EMPTY_SKIN = FloralShadowMod.id("textures/entity/bow/bow_empty.png");
	private static final Identifier EMISSIVE_MASK = FloralShadowMod.id("textures/entity/bow/bow_emissive.png");
	private static final Map<FlowerCoreType, Identifier> CORE_SKINS = new EnumMap<>(FlowerCoreType.class);

	static {
		CORE_SKINS.put(FlowerCoreType.REDTHORN, FloralShadowMod.id("textures/entity/bow/bow_redthorn.png"));
		CORE_SKINS.put(FlowerCoreType.SLUMBER, FloralShadowMod.id("textures/entity/bow/bow_slumber.png"));
		CORE_SKINS.put(FlowerCoreType.ORCHID, FloralShadowMod.id("textures/entity/bow/bow_orchid.png"));
		CORE_SKINS.put(FlowerCoreType.SUN_EMBER, FloralShadowMod.id("textures/entity/bow/bow_sun_ember.png"));
		CORE_SKINS.put(FlowerCoreType.WITHER_CURSE, FloralShadowMod.id("textures/entity/bow/bow_wither_curse.png"));
	}

	private final FallingBlossomBowModel bowModel;

	public FallingBlossomBowSpecialRenderer() {
		this.bowModel = new FallingBlossomBowModel(FallingBlossomBowModel.createLayerDefinition().bakeRoot());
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
		// 将局部对称竖直反曲弓模型精准置于物品中心 (0.5, 0.5, 0.5) 并旋转 -45° 对齐原版弓平面！
		poseStack.translate(0.5F, 0.5F, 0.5F);
		poseStack.rotateDegrees(Axis.ZP, -45.0F);
		// 27.6 体素弓体 × 0.95 刚好精准落在「原版弓 1.15 倍精致手感」黄金比例
		poseStack.scale(0.95F, 0.95F, 0.95F);

		FlowerCoreType visualCore = renderState.depleted() ? null : renderState.socketedCore();
		Identifier skinTex = visualCore != null ? CORE_SKINS.getOrDefault(visualCore, EMPTY_SKIN) : EMPTY_SKIN;

		// 1. 主体 3D 体素换肤渲染（枯萎态柔和降暗褪灰，附魔态自动走流光渲染层）
		RenderType baseType = hasFoil ? RenderTypes.entitySolidGlint(skinTex) : RenderTypes.entityCutout(skinTex);
		int bodyTint = renderState.withered() ? 0xFFA49A9E : 0xFFFFFFFF;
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

		// 2. 自发光能量遮罩层（镶嵌未枯萎核心时点亮：弓弦、弓梢花苞、木纹符文线、宝石与满蓄箭尖！）
		if (renderState.activeCore() != null && !renderState.withered()) {
			float pull = renderState.drawing() ? renderState.pullProgress() : 0.0F;
			float pulse = 0.90F + 0.10F * Mth.sin(renderState.animTimeSec() * (renderState.isFullCharge() ? 8.0F : 3.0F));
			float alpha = Mth.clamp((0.46F + pull * 0.52F) * pulse, 0.0F, 1.0F);
			int glowRgb = renderState.activeCore() == FlowerCoreType.WITHER_CURSE
					? 0x68F2FA // 枯荣咒自发光走标志性电光灵魂青！
					: renderState.activeCore().glowColor();
			int emissiveArgb = ((int) (alpha * 255.0F) << 24) | (glowRgb & 0x00FFFFFF);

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

		poseStack.popPose();
	}

	@Override
	public void getExtents(Consumer<Vector3fc> consumer) {
		PoseStack ps = new PoseStack();
		ps.translate(0.5F, 0.5F, 0.5F);
		ps.rotateDegrees(Axis.ZP, -45.0F);
		ps.scale(0.95F, 0.95F, 0.95F);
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
