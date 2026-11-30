package com.floralshadow.menu;

import com.floralshadow.block.entity.FloralExtractorBlockEntity;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.FlowerDustItem;
import com.floralshadow.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 萃花台容器菜单（176×196 繁花花房布局）：
 * - 槽 0 (34, 26)：原版绑定花
 * - 槽 1 (34, 56)：对应花尘 (×4)
 * - 槽 2 (132, 41)：专属发光灵花输出
 */
public class FloralExtractorMenu extends AbstractContainerMenu {
	private final Container container;
	private final ContainerData data;

	public FloralExtractorMenu(int containerId, Inventory playerInventory) {
		this(containerId, playerInventory, new SimpleContainer(3), new SimpleContainerData(3));
	}

	public FloralExtractorMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
		super(ModMenus.FLORAL_EXTRACTOR, containerId);
		checkContainerSize(container, 3);
		checkContainerDataCount(data, 3);
		this.container = container;
		this.data = data;

		// 槽 0：原版绑定花
		this.addSlot(new Slot(container, FloralExtractorBlockEntity.SLOT_FLOWER, 34, 26) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				for (FlowerCoreType t : FlowerCoreType.values()) {
					if (stack.is(t.vanillaFlower())) return true;
				}
				return false;
			}
		});

		// 槽 1：花尘
		this.addSlot(new Slot(container, FloralExtractorBlockEntity.SLOT_DUST, 34, 56) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.getItem() instanceof FlowerDustItem;
			}
		});

		// 槽 2：灵花输出（禁止玩家手动放入）
		this.addSlot(new Slot(container, FloralExtractorBlockEntity.SLOT_OUTPUT, 132, 41) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		});

		this.addStandardInventorySlots(playerInventory, 8, 114);
		this.addDataSlots(data);
	}

	public float getProgressRatio() {
		int p = this.data.get(0);
		int max = Math.max(1, this.data.get(1));
		return Math.min(1.0F, (float) p / max);
	}

	public boolean isWorking() {
		return this.data.get(0) > 0;
	}

	public FlowerCoreType getActiveCoreType() {
		int id = this.data.get(2);
		return id >= 0 && id < FlowerCoreType.values().length ? FlowerCoreType.BY_ID.apply(id) : null;
	}

	@Override
	public boolean stillValid(Player player) {
		return this.container.stillValid(player);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		ItemStack moved = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot != null && slot.hasItem()) {
			ItemStack stack = slot.getItem();
			moved = stack.copy();
			if (index < 3) {
				if (!this.moveItemStackTo(stack, 3, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else {
				if (stack.getItem() instanceof FlowerDustItem) {
					if (!this.moveItemStackTo(stack, 1, 2, false)) return ItemStack.EMPTY;
				} else if (isSupportedVanillaFlower(stack)) {
					if (!this.moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
				} else {
					return ItemStack.EMPTY;
				}
			}
			if (stack.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
		}
		return moved;
	}

	private static boolean isSupportedVanillaFlower(ItemStack stack) {
		for (FlowerCoreType t : FlowerCoreType.values()) {
			if (stack.is(t.vanillaFlower())) return true;
		}
		return false;
	}
}
