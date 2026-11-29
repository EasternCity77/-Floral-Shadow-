package com.floralshadow.client.render.bow;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.FallingBlossomBowItem;
import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

/**
 * 落芳弓自定义 26.3 ItemModel：
 * 相比静态 SpecialModelWrapper，能够实时读取 ItemOwner.asLivingEntity() 与客户端帧插值 partialTick，
 * 驱动 144Hz 连续丝滑拉弓动画（并精准匹配逐阳烬白天 15 tick / 夜晚 25 tick 的动态满蓄节奏！）与连续自转时钟。
 */
public final class FallingBlossomBowItemModel implements ItemModel {
	private final FallingBlossomBowSpecialRenderer specialRenderer;
	private final ModelRenderProperties properties;
	private final Supplier<Vector3fc[]> extents;
	private final Matrix4fc localTransform;

	public FallingBlossomBowItemModel(
			FallingBlossomBowSpecialRenderer specialRenderer,
			ModelRenderProperties properties,
			Matrix4fc localTransform
	) {
		this.specialRenderer = specialRenderer;
		this.properties = properties;
		this.localTransform = localTransform;
		this.extents = Suppliers.memoize(() -> {
			Set<Vector3fc> set = new HashSet<>();
			specialRenderer.getExtents(set::add);
			return set.toArray(new Vector3fc[0]);
		});
	}

	@Override
	public void update(
			ItemStackRenderState state,
			ItemStack stack,
			ItemModelResolver resolver,
			ItemDisplayContext displayContext,
			ClientLevel level,
			ItemOwner owner,
			int seed
	) {
		state.appendModelIdentityElement(this);
		state.setAnimated();

		ItemStackRenderState.LayerRenderState layer = state.newLayer();
		if (stack.hasFoil()) {
			layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
			state.appendModelIdentityElement(ItemStackRenderState.FoilType.STANDARD);
		}

		FlowerCoreType activeCore = FallingBlossomBowItem.getActiveCoreType(stack);
		FlowerCoreType socketedCore = FallingBlossomBowItem.getSocketedCoreType(stack);
		boolean withered = FallingBlossomBowItem.isCoreWithered(stack);
		boolean depleted = FallingBlossomBowItem.isCoreDepleted(stack);

		boolean drawing = false;
		float pullProgress = 0.0F;
		LivingEntity living = owner != null ? owner.asLivingEntity() : null;
		if (living != null && living.isUsingItem() && living.getUseItem() == stack) {
			drawing = true;
			float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
			int usedTicks = stack.getUseDuration(living) - living.getUseItemRemainingTicks();
			int requiredTicks = level != null
					? FallingBlossomBowItem.getRequiredChargeTicks(level, living, stack)
					: FallingBlossomBowItem.BASE_CHARGE_TICKS;
			float smoothTicks = Math.max(0.0F, usedTicks + partialTick);
			pullProgress = Mth.clamp(smoothTicks / Math.max(1, requiredTicks), 0.0F, 1.0F);
		}

		boolean sunInDaylight = true;
		if (activeCore == FlowerCoreType.SUN_EMBER && level != null && owner != null) {
			sunInDaylight = FallingBlossomBowItem.isInSunlight(level, BlockPos.containing(owner.position()));
		}

		float animTimeSec = (System.nanoTime() % 1_000_000_000_000L) / 1_000_000_000.0F;
		BowRenderState bowState = new BowRenderState(
				activeCore, socketedCore, withered, depleted, drawing, pullProgress, sunInDaylight, animTimeSec, displayContext
		);

		layer.setExtents(this.extents);
		layer.setLocalTransform(this.localTransform);
		layer.setupSpecialModel(this.specialRenderer, bowState);
		state.appendModelIdentityElement(bowState);
		this.properties.applyToLayer(layer, displayContext);
	}

	public record Unbaked(Identifier base) implements ItemModel.Unbaked {
		public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
				instance.group(
						Identifier.CODEC.fieldOf("base").forGetter(Unbaked::base)
				).apply(instance, Unbaked::new)
		);

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public void resolveDependencies(ResolvableModel.Resolver resolver) {
			resolver.markDependency(this.base);
		}

		@Override
		public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
			ModelBaker baker = context.blockModelBaker();
			ResolvedModel resolved = baker.getModel(this.base);
			TextureSlots slots = resolved.getTopTextureSlots();
			ModelRenderProperties props = ModelRenderProperties.fromResolvedModel(baker, resolved, slots);
			return new FallingBlossomBowItemModel(new FallingBlossomBowSpecialRenderer(), props, transformation);
		}
	}
}
