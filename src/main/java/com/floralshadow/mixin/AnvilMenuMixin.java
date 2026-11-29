package com.floralshadow.mixin;

import com.floralshadow.item.BlossomCoreItem;
import com.floralshadow.item.BlossomDewItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 铁砧修复核心 Mixin：
 * - 允许「花神核心 + 对应可堆叠凝露」批量修复；
 * - 每瓶凝露消耗 5 级经验恢复 50 点核心耐久，支持一次放入多瓶补满；
 * - 不累加核心的 REPAIR_COST（铁砧修复惩罚），杜绝核心修几次后“过于昂贵”的死锁。
 */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {
	@Shadow
	@Final
	private DataSlot cost;

	@Shadow
	private int repairItemCountCost;

	@Shadow
	private String itemName;

	protected AnvilMenuMixin(
			MenuType<?> menuType,
			int containerId,
			Inventory inventory,
			ContainerLevelAccess access,
			ItemCombinerMenuSlotDefinition slotDefinition
	) {
		super(menuType, containerId, inventory, access, slotDefinition);
	}

	@Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
	private void floralShadow$handleBlossomCoreRepair(CallbackInfo ci) {
		ItemStack left = this.inputSlots.getItem(0);
		ItemStack right = this.inputSlots.getItem(1);

		if (!(left.getItem() instanceof BlossomCoreItem coreItem)
				|| !(right.getItem() instanceof BlossomDewItem dewItem)) {
			return;
		}

		// 必须使用与核心同源的对应凝露
		if (coreItem.getCoreType() != dewItem.getCoreType()) {
			this.resultSlots.setItem(0, ItemStack.EMPTY);
			this.cost.set(0);
			this.repairItemCountCost = 0;
			ci.cancel();
			return;
		}

		int currentDamage = left.getDamageValue();
		int bottlesNeeded = currentDamage > 0
				? Math.min(right.getCount(), (int) Math.ceil((double) currentDamage / BlossomDewItem.REPAIR_PER_BOTTLE))
				: 0;

		// 检查是否同时改名
		boolean renamed = false;
		ItemStack result = left.copy();
		if (this.itemName != null && !StringUtil.isBlank(this.itemName)) {
			if (!this.itemName.equals(left.getHoverName().getString())) {
				renamed = true;
				result.set(DataComponents.CUSTOM_NAME, Component.literal(this.itemName));
			}
		} else if (left.has(DataComponents.CUSTOM_NAME)) {
			renamed = true;
			result.remove(DataComponents.CUSTOM_NAME);
		}

		if (bottlesNeeded <= 0 && !renamed) {
			this.resultSlots.setItem(0, ItemStack.EMPTY);
			this.cost.set(0);
			this.repairItemCountCost = 0;
			ci.cancel();
			return;
		}

		if (bottlesNeeded > 0) {
			int repairedDamage = Math.max(0, currentDamage - bottlesNeeded * BlossomDewItem.REPAIR_PER_BOTTLE);
			result.setDamageValue(repairedDamage);
		}

		// 明确不修改 DataComponents.REPAIR_COST，彻底免除铁砧递增惩罚
		int totalXpCost = bottlesNeeded * BlossomDewItem.XP_LEVELS_PER_BOTTLE + (renamed ? 1 : 0);
		this.repairItemCountCost = bottlesNeeded;
		this.cost.set(totalXpCost);
		this.resultSlots.setItem(0, result);
		this.broadcastChanges();
		ci.cancel();
	}
}
