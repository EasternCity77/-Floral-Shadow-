package com.floralshadow.menu;

import com.floralshadow.item.BlossomCoreItem;
import com.floralshadow.item.FallingBlossomBowItem;
import com.floralshadow.registry.ModMenus;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 落芳弓核心插槽 GUI（1 格核心槽，按 G 键打开）：
 * - 仅允许镶嵌花神核心（BlossomCoreItem）；
 * - 严格锁定主手落芳弓槽位，防止丢弃/换位复制漏洞；
 * - 取出或替换核心时按设计规则自动重置红棘心的暴击击杀成长计数。
 */
public class BowCoreMenu extends AbstractContainerMenu {
	private final Inventory playerInventory;
	private final int lockedHotbarSlot;
	private final SimpleContainer coreContainer;
	private ItemStack lastSyncedCore = ItemStack.EMPTY;

	public BowCoreMenu(int containerId, Inventory playerInventory, int lockedHotbarSlot) {
		super(ModMenus.BOW_CORE, containerId);
		this.playerInventory = playerInventory;
		this.lockedHotbarSlot = lockedHotbarSlot;
		this.coreContainer = new SimpleContainer(1) {
			@Override
			public int getMaxStackSize() {
				return 1;
			}

			@Override
			public void setChanged() {
				super.setChanged();
				syncCoreToBow();
			}
		};

		// 读取落芳弓当前镶嵌的核心
		ItemStack bow = getBowStack();
		if (bow.getItem() instanceof FallingBlossomBowItem) {
			ItemStack existing = FallingBlossomBowItem.getCoreStack(bow);
			this.lastSyncedCore = existing.copy();
			this.coreContainer.setItem(0, existing);
		}

		// 中央唯一的核心插槽（嵌于横向落芳弓中央灵心花座：x=80, y=39）
		this.addSlot(new Slot(this.coreContainer, 0, 80, 39) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.getItem() instanceof BlossomCoreItem;
			}

			@Override
			public int getMaxStackSize() {
				return 1;
			}

			@Override
			public void onTake(Player player, ItemStack takenStack) {
				// 取出/切换核心时重置红棘心暴击计数
				BlossomCoreItem.resetKills(takenStack);
				super.onTake(player, takenStack);
			}
		});

		// 玩家主背包 (9..35)
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				int invSlot = col + row * 9 + 9;
				this.addSlot(new Slot(playerInventory, invSlot, 8 + col * 18, 114 + row * 18));
			}
		}

		// 玩家快捷栏 (0..8)，锁定当前手持落芳弓所在格
		for (int col = 0; col < 9; col++) {
			boolean locked = (col == this.lockedHotbarSlot);
			this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 172) {
				@Override
				public boolean mayPickup(Player player) {
					return !locked;
				}

				@Override
				public boolean mayPlace(ItemStack stack) {
					return !locked;
				}
			});
		}
	}

	public int getLockedHotbarSlot() {
		return this.lockedHotbarSlot;
	}

	public ItemStack getSocketedCoreStack() {
		return this.coreContainer.getItem(0);
	}

	public ItemStack getBowStack() {
		if (this.lockedHotbarSlot >= 0 && this.lockedHotbarSlot < 9) {
			return this.playerInventory.getItem(this.lockedHotbarSlot);
		}
		return ItemStack.EMPTY;
	}

	private void syncCoreToBow() {
		ItemStack bow = getBowStack();
		if (!(bow.getItem() instanceof FallingBlossomBowItem)) {
			return;
		}
		ItemStack current = this.coreContainer.getItem(0);
		// 若核心发生更换（从非空变为不同物品），确保新放入的核心击杀计数从 0 起步
		if (!ItemStack.isSameItemSameComponents(this.lastSyncedCore, current)) {
			if (!current.isEmpty() && !ItemStack.isSameItem(this.lastSyncedCore, current)) {
				BlossomCoreItem.resetKills(current);
			}
			this.lastSyncedCore = current.copy();
		}
		FallingBlossomBowItem.setCoreStack(bow, current);
	}

	@Override
	public void clicked(int slotId, int button, ContainerInput input, Player player) {
		// 禁止通过热键或点击操作锁定中的落芳弓槽位
		if (input == ContainerInput.SWAP && button == this.lockedHotbarSlot) {
			return;
		}
		if (slotId >= 0 && slotId < this.slots.size()) {
			Slot slot = this.slots.get(slotId);
			if (slot.container == this.playerInventory && slot.getContainerSlot() == this.lockedHotbarSlot) {
				return;
			}
		}
		super.clicked(slotId, button, input, player);
	}

	@Override
	public boolean stillValid(Player player) {
		return player.getInventory().getSelectedSlot() == this.lockedHotbarSlot
				&& getBowStack().getItem() instanceof FallingBlossomBowItem;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		ItemStack moved = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot != null && slot.hasItem()) {
			ItemStack stack = slot.getItem();
			if (slot.container == this.playerInventory && slot.getContainerSlot() == this.lockedHotbarSlot) {
				return ItemStack.EMPTY;
			}
			moved = stack.copy();
			if (index == 0) {
				// Shift-点击取出核心时重置红棘心暴击计数
				BlossomCoreItem.resetKills(stack);
				if (!this.moveItemStackTo(stack, 1, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else {
				if (!(stack.getItem() instanceof BlossomCoreItem)) {
					return ItemStack.EMPTY;
				}
				if (!this.moveItemStackTo(stack, 0, 1, false)) {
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

	@Override
	public void removed(Player player) {
		super.removed(player);
		syncCoreToBow();
	}
}
