package com.floralshadow.client.render.flower;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.FallingBlossomBowItem;
import com.floralshadow.item.SpiritFlowerItem;
import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

/**
 * 五朵专属灵花自定义 26.3 3D 动态 ItemModel：
 * - GUI 保持清晰 2D 图标，手持/掉落物/展示框/萃花台自动走本高面数 3D 植物模型，
 *   并实时感知曜金阳葵的昼夜露天光照状态。
 */
public final class SpiritFlowerItemModel implements ItemModel {
	private final SpiritFlowerSpecialRenderer specialRenderer;
	private final ModelRenderProperties properties;
	private final Supplier<Vector3fc[]> extents;
	private final Matrix4fc localTransform;

	public SpiritFlowerItemModel(
			SpiritFlowerSpecialRenderer specialRenderer,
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
		FlowerCoreType type = stack.getItem() instanceof SpiritFlowerItem flower
				? flower.getCoreType()
				: FlowerCoreType.REDTHORN;

		boolean sunInDaylight = true;
		if (type == FlowerCoreType.SUN_EMBER && level != null && owner != null) {
			sunInDaylight = FallingBlossomBowItem.isInSunlight(level, BlockPos.containing(owner.position()));
		}

		float animTimeSec = (System.nanoTime() % 1_000_000_000_000L) / 1_000_000_000.0F;
		SpiritFlowerRenderState flowerState = new SpiritFlowerRenderState(
				type, sunInDaylight, animTimeSec, displayContext
		);

		layer.setExtents(this.extents);
		layer.setLocalTransform(this.localTransform);
		layer.setupSpecialModel(this.specialRenderer, flowerState);
		state.appendModelIdentityElement(flowerState);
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
			return new SpiritFlowerItemModel(new SpiritFlowerSpecialRenderer(), props, transformation);
		}
	}
}
