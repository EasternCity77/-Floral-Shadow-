package com.floralshadow.menu;

import com.floralshadow.block.entity.BlossomAltarBlockEntity;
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
 * 花神祭坛容器菜单（176×196 白玉花神庭布局）：
 * - 3 个无序仪式输入槽 (18, 48), (42, 27), (66, 48)
 * - 1 个仪式输出槽 (138, 38)
 */
public class BlossomAltarMenu extends AbstractContainerMenu {
	private final Container container;
	private final ContainerData data;

	public BlossomAltarMenu(int containerId, Inventory playerInventory) {
		this(containerId, playerInventory, new SimpleContainer(4), new SimpleContainerData(4));
	}

	public BlossomAltarMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
		super(ModMenus.BLOSSOM_ALTAR, containerId);
		checkContainerSize(container, 4);
		checkContainerDataCount(data, 4);
		this.container = container;
		this.data = data;

		// 3 个花冠阵列输入槽（任意摆放顺序皆可识别）
		this.addSlot(new Slot(container, 0, 18, 48));
		this.addSlot(new Slot(container, 1, 42, 27));
		this.addSlot(new Slot(container, 2, 66, 48));

		// 输出槽
		this.addSlot(new Slot(container, BlossomAltarBlockEntity.SLOT_OUTPUT, 138, 38) {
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

	public int getRitualId() {
		return this.data.get(2);
	}

	public int getStatusCode() {
		return this.data.get(3);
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
			if (index < 4) {
				if (!this.moveItemStackTo(stack, 4, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else {
				if (!this.moveItemStackTo(stack, 0, 3, false)) {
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
}
