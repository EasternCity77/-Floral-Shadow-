package com.floralshadow.client.render.core;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.BlossomCoreItem;
import com.floralshadow.item.FallingBlossomBowItem;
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
 * 五大花神核心自定义 26.3 3D 动态 ItemModel：
 * - GUI 走简洁清晰 2D 图标（在 items/*.json 中按 display_context 自动分流）；
 * - 手持 / 掉落物 / 展示框 / 祭坛悬浮全走本 3D 实时动态模型，实时感知核心耐久三态与逐阳烬昼夜光照！
 */
public final class BlossomCoreItemModel implements ItemModel {
	private final BlossomCoreSpecialRenderer specialRenderer;
	private final ModelRenderProperties properties;
	private final Supplier<Vector3fc[]> extents;
	private final Matrix4fc localTransform;

	public BlossomCoreItemModel(
			BlossomCoreSpecialRenderer specialRenderer,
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

		FlowerCoreType type = stack.getItem() instanceof BlossomCoreItem core
				? core.getCoreType()
				: FlowerCoreType.REDTHORN;
		boolean withered = BlossomCoreItem.isWithered(stack);
		boolean depleted = BlossomCoreItem.isDepleted(stack);
		float durRatio = stack.getMaxDamage() > 0
				? (float) BlossomCoreItem.getRemainingDurability(stack) / stack.getMaxDamage()
				: 1.0F;

		boolean sunInDaylight = true;
		if (type == FlowerCoreType.SUN_EMBER && level != null && owner != null) {
			sunInDaylight = FallingBlossomBowItem.isInSunlight(level, BlockPos.containing(owner.position()));
		}

		float animTimeSec = (System.nanoTime() % 1_000_000_000_000L) / 1_000_000_000.0F;
		CoreRenderState coreState = new CoreRenderState(
				type, withered, depleted, sunInDaylight, durRatio, animTimeSec, displayContext
		);

		layer.setExtents(this.extents);
		layer.setLocalTransform(this.localTransform);
		layer.setupSpecialModel(this.specialRenderer, coreState);
		state.appendModelIdentityElement(coreState);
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
			return new BlossomCoreItemModel(new BlossomCoreSpecialRenderer(), props, transformation);
		}
	}
}
