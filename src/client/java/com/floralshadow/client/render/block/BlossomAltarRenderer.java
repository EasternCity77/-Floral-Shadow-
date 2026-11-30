package com.floralshadow.client.render.block;

import com.floralshadow.block.BlossomAltarBlock;
import com.floralshadow.block.entity.BlossomAltarBlockEntity;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.BlossomCoreItem;
import com.floralshadow.item.FallingBlossomBowItem;
import com.floralshadow.item.SpringBreathCrystalItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * 白玉鎏金「花神石台」实时 3D 仪式渲染器（Minecraft 26.3 BlockEntityRenderer）：
 * 1. 成品展示态：输出槽里的落芳弓 / 花神核心 / 春息结晶直接以真实 3D 模型悬浮于石台上方缓慢旋转呼吸！
 * 2. 仪式聚能态（3 秒）：3 个投入材料升空公转收缩融汇，同时展开双层逆旋立体花神魔法光阵 + 绽放莲华光冠，
 *    按当前配方实时切换配色（春息翠绿 / 落芳弓七彩流光 / 五大核心专属花神主色）！
 * 3. 待机备料态：放入输入槽但未激活仪式时，素材低空轻浮于莲池上方，所见即所得。
 */
public final class BlossomAltarRenderer implements BlockEntityRenderer<BlossomAltarBlockEntity, BlossomAltarRenderer.AltarRenderState> {
	private final ItemModelResolver itemModelResolver;
	private final RitualVfxModels.SacredMagicCircleModel magicCircleModel;
	private final RitualVfxModels.LotusLightCrownModel lotusCrownModel;

	public BlossomAltarRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
		this.magicCircleModel = new RitualVfxModels.SacredMagicCircleModel(
				RitualVfxModels.SacredMagicCircleModel.createLayerDefinition().bakeRoot()
		);
		this.lotusCrownModel = new RitualVfxModels.LotusLightCrownModel(
				RitualVfxModels.LotusLightCrownModel.createLayerDefinition().bakeRoot()
		);
	}

	@Override
	public AltarRenderState createRenderState() {
		return new AltarRenderState();
	}

	@Override
	public void extractRenderState(
			BlossomAltarBlockEntity be,
			AltarRenderState state,
			float partialTick,
			Vec3 cameraPos,
			ModelFeatureRenderer.CrumblingOverlay breakProgress
	) {
		BlockEntityRenderState.extractBase(be, state, breakProgress);
		state.active = be.getBlockState().getValue(BlossomAltarBlock.ACTIVE);
		state.ritualId = be.getCurrentRitualId();
		state.smoothProgress = state.active
				? Mth.clamp((be.getProgress() + partialTick) / (float) BlossomAltarBlockEntity.MAX_PROGRESS, 0.0F, 1.0F)
				: 0.0F;
		state.animTimeSec = (System.nanoTime() % 1_000_000_000_000L) / 1_000_000_000.0F;

		int baseSeed = (int) be.getBlockPos().asLong();

		ItemStack outStack = be.getItem(BlossomAltarBlockEntity.SLOT_OUTPUT);
		state.hasOutput = !outStack.isEmpty();
		state.outputIsHeroRelic = !outStack.isEmpty()
				&& (outStack.getItem() instanceof FallingBlossomBowItem || outStack.getItem() instanceof BlossomCoreItem);
		state.outputItem.clear();
		if (state.hasOutput) {
			this.itemModelResolver.updateForTopItem(
					state.outputItem, outStack, ItemDisplayContext.FIXED, be.getLevel(), null, baseSeed + 99
			);
		}

		state.inputCount = 0;
		for (int i = 0; i < 3; i++) {
			state.inputItems[i].clear();
			ItemStack in = be.getItem(i);
			if (!in.isEmpty()) {
				this.itemModelResolver.updateForTopItem(
						state.inputItems[state.inputCount], in, ItemDisplayContext.FIXED, be.getLevel(), null, baseSeed + i
				);
				state.inputCount++;
			}
		}
	}

	@Override
	public void submit(
			AltarRenderState state,
			PoseStack poseStack,
			SubmitNodeCollector collector,
			CameraRenderState cameraRenderState
	) {
		float t = state.animTimeSec;

		// 1. 仪式进行中：双层逆旋花神法阵 + 升腾莲华光冠 + 3 素材盘旋聚拢！
		if (state.active) {
			float p = state.smoothProgress;
			float ease = p * p * (3.0F - 2.0F * p);
			int ritualRgb = resolveRitualColor(state.ritualId, t);
			float alphaBoost = 0.55F + ease * 0.40F;

			// 底层主魔法阵（贴近莲池上方缓慢正转）
			poseStack.pushPose();
			poseStack.translate(0.5F, 0.94F, 0.5F);
			RitualVfxModels.VfxState baseCircle = new RitualVfxModels.VfxState(
					t * (0.85F + ease * 1.4F), 0.145F + ease * 0.045F, ease, t, true
			);
			collector.submitModel(
					this.magicCircleModel, baseCircle, poseStack,
					RenderTypes.entityTranslucentEmissive(RitualVfxModels.RITUAL_VFX_TEX),
					LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, argb(alphaBoost, ritualRgb), null, 0
			);
			poseStack.popPose();

			// 顶层升腾收缩共鸣环（随进度抬升并加速逆旋！）
			poseStack.pushPose();
			poseStack.translate(0.5F, 1.02F + ease * 0.68F, 0.5F);
			RitualVfxModels.VfxState upperCircle = new RitualVfxModels.VfxState(
					-t * (1.25F + ease * 2.2F), Mth.lerp(ease, 0.165F, 0.085F), ease, t, true
			);
			collector.submitModel(
					this.magicCircleModel, upperCircle, poseStack,
					RenderTypes.entityTranslucentEmissive(RitualVfxModels.RITUAL_VFX_TEX),
					LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, argb(0.45F + ease * 0.45F, 0xFFFFFF), null, 0
			);
			poseStack.popPose();

			// 绽放 8 瓣白玉莲华光冠
			poseStack.pushPose();
			poseStack.translate(0.5F, 0.94F + ease * 0.14F, 0.5F);
			RitualVfxModels.VfxState crownState = new RitualVfxModels.VfxState(
					t * 0.55F, 0.24F + ease * 0.06F, ease, t, true
			);
			collector.submitModel(
					this.lotusCrownModel, crownState, poseStack,
					RenderTypes.entityTranslucentEmissive(RitualVfxModels.RITUAL_VFX_TEX),
					LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, argb(0.38F + ease * 0.36F, ritualRgb), null, 0
			);
			poseStack.popPose();

			// 3 个投入素材公转抬升收缩融汇！
			if (state.inputCount > 0) {
				float orbitR = Mth.lerp(ease, 0.36F, 0.04F);
				float liftY = 1.18F + ease * 0.48F;
				float spinDeg = t * (90.0F + ease * 260.0F);
				for (int i = 0; i < state.inputCount; i++) {
					float angRad = (float) (Math.toRadians(spinDeg) + Math.PI * 2.0 * i / state.inputCount);
					float ix = 0.5F + Mth.cos(angRad) * orbitR;
					float iz = 0.5F + Mth.sin(angRad) * orbitR;
					float iy = liftY + Mth.sin(t * 4.0F + i * 2.1F) * 0.05F;
					poseStack.pushPose();
					poseStack.translate(ix, iy, iz);
					poseStack.rotateDegrees(Axis.YP, -spinDeg * 1.4F + i * 60.0F);
					float sc = Mth.lerp(ease, 0.42F, 0.24F);
					poseStack.scale(sc, sc, sc);
					state.inputItems[i].submit(poseStack, collector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
					poseStack.popPose();
				}
			}
		}

		// 2. 输出成品展示态：真实 3D 落芳弓 / 3D 花神核心 / 春息结晶悬浮旋转展示！
		if (state.hasOutput) {
			float bob = Mth.sin(t * 2.2F) * 0.06F;
			// 莲池上方一圈柔和温暖的礼赞光环
			poseStack.pushPose();
			poseStack.translate(0.5F, 0.93F, 0.5F);
			RitualVfxModels.VfxState showcaseRing = new RitualVfxModels.VfxState(t * 0.42F, 0.12F, 0.5F, t, false);
			collector.submitModel(
					this.magicCircleModel, showcaseRing, poseStack,
					RenderTypes.entityTranslucentEmissive(RitualVfxModels.RITUAL_VFX_TEX),
					LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, argb(0.40F, 0xFFF2B6), null, 0
			);
			poseStack.popPose();

			poseStack.pushPose();
			poseStack.translate(0.5F, 1.48F + bob, 0.5F);
			poseStack.rotateDegrees(Axis.YP, t * 44.0F);
			float sc = state.outputIsHeroRelic ? 0.78F : 0.62F;
			poseStack.scale(sc, sc, sc);
			state.outputItem.submit(poseStack, collector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		} else if (!state.active && state.inputCount > 0) {
			// 3. 待机备料态：输入素材优雅低浮在石台上方
			float orbitR = state.inputCount == 1 ? 0.0F : 0.24F;
			for (int i = 0; i < state.inputCount; i++) {
				float ang = (float) (t * 0.45F + Math.PI * 2.0 * i / state.inputCount);
				float ix = 0.5F + Mth.cos(ang) * orbitR;
				float iz = 0.5F + Mth.sin(ang) * orbitR;
				float iy = 1.16F + Mth.sin(t * 2.4F + i * 2.0F) * 0.035F;
				poseStack.pushPose();
				poseStack.translate(ix, iy, iz);
				poseStack.rotateDegrees(Axis.YP, t * 35.0F + i * 120.0F);
				poseStack.scale(0.38F, 0.38F, 0.38F);
				state.inputItems[i].submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
				poseStack.popPose();
			}
		}
	}

	private static int resolveRitualColor(int ritualId, float animTimeSec) {
		if (ritualId == BlossomAltarBlockEntity.RITUAL_SPRING_CRYSTAL) {
			return SpringBreathCrystalItem.CRYSTAL_COLOR;
		}
		if (ritualId == BlossomAltarBlockEntity.RITUAL_FALLING_BOW) {
			return Mth.hsvToRgb((animTimeSec * 0.30F) % 1.0F, 0.72F, 1.0F);
		}
		if (ritualId >= BlossomAltarBlockEntity.RITUAL_CORE_BASE) {
			FlowerCoreType core = FlowerCoreType.BY_ID.apply(ritualId - BlossomAltarBlockEntity.RITUAL_CORE_BASE);
			return core.glowColor();
		}
		return 0xA8FFD4;
	}

	private static int argb(float alpha, int rgb) {
		int a = Mth.clamp((int) (alpha * 255.0F), 0, 255);
		return (a << 24) | (rgb & 0x00FFFFFF);
	}

	public static final class AltarRenderState extends BlockEntityRenderState {
		public boolean active;
		public int ritualId;
		public float smoothProgress;
		public float animTimeSec;
		public boolean hasOutput;
		public boolean outputIsHeroRelic;
		public final ItemStackRenderState outputItem = new ItemStackRenderState();
		public int inputCount;
		public final ItemStackRenderState[] inputItems = {
				new ItemStackRenderState(),
				new ItemStackRenderState(),
				new ItemStackRenderState()
		};
	}
}
