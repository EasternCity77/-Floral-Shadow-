package com.floralshadow.item;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.menu.BlossomPouchMenu;
import com.floralshadow.registry.ModDataComponents;
import com.floralshadow.util.TooltipHelper;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 缀花囊：3×3（9 格）专属花尘弹药容器。
 * - 右键打开藤蔓主题 GUI 存取花尘；
 * - 只要位于玩家背包中（快捷栏优先），落芳弓射击时会自动从中扣除对应颜色的花尘；
 * - 袋身刺绣颜色根据囊内花尘的主导种类动态渐变（多色均衡混合时呈现流光彩色）。
 */
public class BlossomPouchItem extends Item {
	public static final int SLOT_COUNT = 9;
	public static final int OFFHAND_SLOT_MARKER = 40;

	public BlossomPouchItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			int lockedSlot = (hand == InteractionHand.MAIN_HAND)
					? player.getInventory().getSelectedSlot()
					: OFFHAND_SLOT_MARKER;

			serverPlayer.openMenu(new ExtendedMenuProvider<Integer>() {
				@Override
				public Integer getScreenOpeningData(ServerPlayer sp) {
					return lockedSlot;
				}

				@Override
				public Component getDisplayName() {
					return Component.translatable("container.floral_shadow.blossom_pouch");
				}

				@Override
				public AbstractContainerMenu createMenu(int syncId, Inventory playerInv, Player p) {
					return new BlossomPouchMenu(syncId, playerInv, lockedSlot);
				}
			});
		} else if (level.isClientSide()) {
			player.playSound(SoundEvents.BUNDLE_DROP_CONTENTS, 0.6F, 1.15F);
		}
		return InteractionResult.SUCCESS;
	}

	public static NonNullList<ItemStack> getContents(ItemStack pouch) {
		NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
		ItemContainerContents contents = pouch.get(ModDataComponents.POUCH_CONTENTS);
		if (contents != null) {
			contents.copyInto(items);
		}
		return items;
	}

	public static void setContents(ItemStack pouch, NonNullList<ItemStack> items) {
		pouch.set(ModDataComponents.POUCH_CONTENTS, ItemContainerContents.fromItems(items));
	}

	/**
	 * 统计玩家所有缀花囊内指定类型花尘总数。
	 */
	public static int countFlowerDust(Player player, FlowerCoreType targetType) {
		int total = 0;
		Inventory inv = player.getInventory();
		// 扫描快捷栏 + 背包 + 副手
		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack stack = inv.getItem(i);
			if (stack.getItem() instanceof BlossomPouchItem) {
				for (ItemStack dust : getContents(stack)) {
					if (dust.getItem() instanceof FlowerDustItem dustItem && dustItem.getCoreType() == targetType) {
						total += dust.getCount();
					}
				}
			}
		}
		return total;
	}

	public static boolean hasFlowerDust(Player player, FlowerCoreType targetType, int required) {
		return countFlowerDust(player, targetType) >= required;
	}

	/**
	 * 按「快捷栏 (0..8) → 副手 → 背包 (9..35)」优先顺序，从玩家背包中的缀花囊扣除指定数量的花尘。
	 *
	 * @return 是否成功足量扣除
	 */
	public static boolean consumeFlowerDust(Player player, FlowerCoreType targetType, int amount) {
		if (amount <= 0) {
			return true;
		}
		if (!hasFlowerDust(player, targetType, amount)) {
			return false;
		}

		Inventory inv = player.getInventory();
		int remaining = amount;

		// 1. 快捷栏优先 (0..8)
		for (int slot = 0; slot < 9 && remaining > 0; slot++) {
			remaining = consumeFromPouchStack(inv.getItem(slot), targetType, remaining);
		}
		// 2. 副手
		if (remaining > 0) {
			remaining = consumeFromPouchStack(player.getOffhandItem(), targetType, remaining);
		}
		// 3. 主背包 (9..35)
		for (int slot = 9; slot < 36 && remaining > 0; slot++) {
			remaining = consumeFromPouchStack(inv.getItem(slot), targetType, remaining);
		}

		return remaining == 0;
	}

	private static int consumeFromPouchStack(ItemStack pouch, FlowerCoreType targetType, int remaining) {
		if (!(pouch.getItem() instanceof BlossomPouchItem) || remaining <= 0) {
			return remaining;
		}
		NonNullList<ItemStack> items = getContents(pouch);
		boolean modified = false;
		for (int i = 0; i < items.size() && remaining > 0; i++) {
			ItemStack slotStack = items.get(i);
			if (slotStack.getItem() instanceof FlowerDustItem dustItem && dustItem.getCoreType() == targetType) {
				int take = Math.min(remaining, slotStack.getCount());
				slotStack.shrink(take);
				if (slotStack.isEmpty()) {
					items.set(i, ItemStack.EMPTY);
				}
				remaining -= take;
				modified = true;
			}
		}
		if (modified) {
			setContents(pouch, items);
		}
		return remaining;
	}

	/**
	 * 计算缀花囊刺绣颜色状态（供客户端 ItemTintSource 使用）：
	 * - 空囊：返回空（使用默认淡金刺绣色）
	 * - 单一或主导颜色（占比 >= 65%）：返回该核心类型
	 * - 多种均衡混合：返回 MIXED 标记，由客户端渲染流光彩虹渐变
	 */
	public static EmbroideryColorState analyzeEmbroideryState(ItemStack pouch) {
		EnumMap<FlowerCoreType, Integer> counts = new EnumMap<>(FlowerCoreType.class);
		int total = 0;
		for (ItemStack stack : getContents(pouch)) {
			if (stack.getItem() instanceof FlowerDustItem dustItem) {
				counts.merge(dustItem.getCoreType(), stack.getCount(), Integer::sum);
				total += stack.getCount();
			}
		}
		if (total == 0) {
			return EmbroideryColorState.ofEmpty();
		}
		if (counts.size() == 1) {
			return EmbroideryColorState.ofSingle(counts.keySet().iterator().next());
		}

		FlowerCoreType dominant = null;
		int maxCount = 0;
		for (Map.Entry<FlowerCoreType, Integer> entry : counts.entrySet()) {
			if (entry.getValue() > maxCount) {
				maxCount = entry.getValue();
				dominant = entry.getKey();
			}
		}
		if (dominant != null && (float) maxCount / total >= 0.65F) {
			return EmbroideryColorState.ofSingle(dominant);
		}
		return EmbroideryColorState.ofMixed();
	}

	public record EmbroideryColorState(boolean empty, boolean mixed, FlowerCoreType dominantType) {
		public static EmbroideryColorState ofEmpty() {
			return new EmbroideryColorState(true, false, null);
		}

		public static EmbroideryColorState ofSingle(FlowerCoreType type) {
			return new EmbroideryColorState(false, false, type);
		}

		public static EmbroideryColorState ofMixed() {
			return new EmbroideryColorState(false, true, null);
		}
	}

	@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			TooltipDisplay tooltipDisplay,
			Consumer<Component> tooltipAdder,
			TooltipFlag flag
	) {
		EnumMap<FlowerCoreType, Integer> counts = new EnumMap<>(FlowerCoreType.class);
		int total = 0;
		for (ItemStack slot : getContents(stack)) {
			if (slot.getItem() instanceof FlowerDustItem dustItem) {
				counts.merge(dustItem.getCoreType(), slot.getCount(), Integer::sum);
				total += slot.getCount();
			}
		}
		if (total == 0) {
			TooltipHelper.addWrapped(tooltipAdder, Component.translatable("tooltip.floral_shadow.pouch_empty").withStyle(ChatFormatting.GRAY));
		} else {
			tooltipAdder.accept(Component.translatable("tooltip.floral_shadow.pouch_total", total).withStyle(ChatFormatting.YELLOW));
			for (Map.Entry<FlowerCoreType, Integer> entry : counts.entrySet()) {
				FlowerCoreType type = entry.getKey();
				tooltipAdder.accept(
						Component.literal("  • ")
								.append(Component.translatable(type.translationKeyPrefix() + ".dust_short"))
								.append(Component.literal(" ×" + entry.getValue()))
								.withColor(type.primaryColor())
				);
			}
		}
		TooltipHelper.addWrapped(tooltipAdder, Component.translatable("tooltip.floral_shadow.pouch_hint").withStyle(ChatFormatting.DARK_GRAY));
	}
}
