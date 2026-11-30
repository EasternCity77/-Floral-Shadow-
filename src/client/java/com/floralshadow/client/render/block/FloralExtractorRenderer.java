package com.floralshadow.client.render.block;

import com.floralshadow.block.FloralExtractorBlock;
import com.floralshadow.block.entity.FloralExtractorBlockEntity;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.SpiritFlowerItem;
import com.floralshadow.registry.ModItems;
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
 * 温润花艺木桌「萃花台」实时 3D 渲染器（Minecraft 26.3 BlockEntityRenderer）：
 * 1. 左侧双玻璃凝露瓶内部渲染实时变色、脉动升腾的发光花露精华液（按当前淬炼花种实时变色！）；
 * 2. 中央偏右浅白石花皿上方实时展示待淬炼花朵 / 萃取完成的高面数 3D 专属灵花！
 * 3. 萃取进行中（4 秒）：花朵缓缓旋转抬升，一圈对应花色微缩花神光阵收缩聚能，末段原地绽放成发光 3D 灵花！
 */
public final class FloralExtractorRenderer implements BlockEntityRenderer<FloralExtractorBlockEntity, FloralExtractorRenderer.ExtractorRenderState> {
	// 中央偏右浅白石花皿精确中心（对齐 floral_extractor.json 中 x=6.8..14.4, z=4.2..11.8）
	private static final float DISH_X = 10.6F / 16.0F;
	private static final float DISH_Z = 8.0F / 16.0F;

	private final ItemModelResolver itemModelResolver;
	private final RitualVfxModels.ExtractorFlaskLiquidModel flaskLiquidModel;
	private final RitualVfxModels.SacredMagicCircleModel extractionRingModel;

	public FloralExtractorRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
		this.flaskLiquidModel = new RitualVfxModels.ExtractorFlaskLiquidModel(
				RitualVfxModels.ExtractorFlaskLiquidModel.createLayerDefinition().bakeRoot()
		);
		this.extractionRingModel = new RitualVfxModels.SacredMagicCircleModel(
				RitualVfxModels.SacredMagicCircleModel.createLayerDefinition().bakeRoot()
		);
	}

	@Override
	public ExtractorRenderState createRenderState() {
		return new ExtractorRenderState();
	}

	@Override
	public void extractRenderState(
			FloralExtractorBlockEntity be,
			ExtractorRenderState state,
			float partialTick,
			Vec3 cameraPos,
			ModelFeatureRenderer.CrumblingOverlay breakProgress
	) {
		BlockEntityRenderState.extractBase(be, state, breakProgress);
		state.working = be.getBlockState().getValue(FloralExtractorBlock.WORKING);
		state.activeCoreId = be.getActiveCoreId();
		state.smoothProgress = state.working
				? Mth.clamp((be.getProgress() + partialTick) / (float) FloralExtractorBlockEntity.MAX_PROGRESS, 0.0F, 1.0F)
				: 0.0F;
		state.animTimeSec = (System.nanoTime() % 1_000_000_000_000L) / 1_000_000_000.0F;

		int seed = (int) be.getBlockPos().asLong() + 31;
		ItemStack out = be.getItem(FloralExtractorBlockEntity.SLOT_OUTPUT);
		ItemStack inFlower = be.getItem(FloralExtractorBlockEntity.SLOT_FLOWER);

		ItemStack toShow = ItemStack.EMPTY;
		if (!out.isEmpty() && !state.working) {
			toShow = out;
		} else if (state.working && state.smoothProgress > 0.78F && state.activeCoreId >= 0) {
			// 萃取最后 22% 阶段：花皿上方的普通花原地华丽蜕变绽放为我们的高面数 3D 灵花！
			FlowerCoreType type = FlowerCoreType.BY_ID.apply(state.activeCoreId);
			toShow = new ItemStack(ModItems.getSpiritFlower(type));
		} else if (!inFlower.isEmpty()) {
			toShow = inFlower;
		} else if (!out.isEmpty()) {
			toShow = out;
		}

		state.hasDisplayItem = !toShow.isEmpty();
		state.isSpiritFlower = !toShow.isEmpty() && toShow.getItem() instanceof SpiritFlowerItem;
		state.displayItem.clear();
		if (state.hasDisplayItem) {
			this.itemModelResolver.updateForTopItem(
					state.displayItem, toShow, ItemDisplayContext.FIXED, be.getLevel(), null, seed
			);
		}
	}

	@Override
	public void submit(
			ExtractorRenderState state,
			PoseStack poseStack,
			SubmitNodeCollector collector,
			CameraRenderState cameraRenderState
	) {
		float t = state.animTimeSec;
		float p = state.smoothProgress;
		int essenceRgb = resolveEssenceColor(state);

		// 1. 左侧两只玻璃凝露瓶内部动态精华液（常驻清露微光，萃取时变色脉动升腾！）
		RitualVfxModels.VfxState liquidState = new RitualVfxModels.VfxState(0.0F, 1.0F, p, t, state.working);
		int liquidLight = state.working ? LightCoordsUtil.FULL_BRIGHT : state.lightCoords;
		float liquidAlpha = state.working ? 0.88F : 0.48F;
		collector.submitModel(
				this.flaskLiquidModel, liquidState, poseStack,
				RenderTypes.entityTranslucent(RitualVfxModels.RITUAL_VFX_TEX),
				liquidLight, OverlayTexture.NO_OVERLAY, argb(liquidAlpha, essenceRgb), null, 0
		);
		if (state.working) {
			float pulse = 0.55F + 0.35F * Mth.sin(t * 5.2F);
			collector.submitModel(
					this.flaskLiquidModel, liquidState, poseStack,
					RenderTypes.entityTranslucentEmissive(RitualVfxModels.RITUAL_VFX_TEX),
					LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, argb(0.55F * pulse, essenceRgb), null, 0
			);
		}

		// 2. 萃取进行中：浅白石花皿上方展开微缩花色魔法萃取光环！
		if (state.working) {
			float ease = p * p * (3.0F - 2.0F * p);
			poseStack.pushPose();
			poseStack.translate(DISH_X, 0.91F + ease * 0.22F, DISH_Z);
			RitualVfxModels.VfxState ringState = new RitualVfxModels.VfxState(
					t * (1.4F + ease * 2.0F), Mth.lerp(ease, 0.082F, 0.048F), ease, t, true
			);
			collector.submitModel(
					this.extractionRingModel, ringState, poseStack,
					RenderTypes.entityTranslucentEmissive(RitualVfxModels.RITUAL_VFX_TEX),
					LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, argb(0.55F + ease * 0.38F, essenceRgb), null, 0
			);
			poseStack.popPose();
		}

		// 3. 中央偏右浅白石花皿上方展示真实花朵 / 高面数 3D 专属灵花！
		if (state.hasDisplayItem) {
			float lift = state.working ? (0.14F * p) : 0.0F;
			float bob = Mth.sin(t * 2.4F) * 0.032F;
			float spinSpeed = state.working ? (65.0F + p * 145.0F) : 28.0F;

			poseStack.pushPose();
			poseStack.translate(DISH_X, (state.isSpiritFlower ? 1.18F : 1.06F) + lift + bob, DISH_Z);
			poseStack.rotateDegrees(Axis.YP, t * spinSpeed);
			float sc = state.isSpiritFlower ? 0.62F : 0.44F;
			poseStack.scale(sc, sc, sc);
			int itemLight = (state.working || state.isSpiritFlower) ? LightCoordsUtil.FULL_BRIGHT : state.lightCoords;
			state.displayItem.submit(poseStack, collector, itemLight, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
	}

	private static int resolveEssenceColor(ExtractorRenderState state) {
		if (state.working && state.activeCoreId >= 0) {
			FlowerCoreType core = FlowerCoreType.BY_ID.apply(state.activeCoreId);
			return core == FlowerCoreType.WITHER_CURSE ? 0x56F2FF : core.glowColor();
		}
		return 0x90EEFF; // 待机时的清透晨露水色
	}

	private static int argb(float alpha, int rgb) {
		int a = Mth.clamp((int) (alpha * 255.0F), 0, 255);
		return (a << 24) | (rgb & 0x00FFFFFF);
	}

	public static final class ExtractorRenderState extends BlockEntityRenderState {
		public boolean working;
		public int activeCoreId = -1;
		public float smoothProgress;
		public float animTimeSec;
		public boolean hasDisplayItem;
		public boolean isSpiritFlower;
		public final ItemStackRenderState displayItem = new ItemStackRenderState();
	}
}
