package com.floralshadow.menu;

import com.floralshadow.item.BlossomPouchItem;
import com.floralshadow.item.FlowerDustItem;
import com.floralshadow.registry.ModMenus;
import net.minecraft.core.NonNullList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 缀花囊 3×3（9 格）容器菜单：
 * - 9 格仅允许放入花尘（FlowerDustItem）；
 * - 打开期间严格锁定缀花囊自身所在槽位，杜绝丢弃/热键交换引发的物品复制漏洞。
 */
public class BlossomPouchMenu extends AbstractContainerMenu {
	private final Inventory playerInventory;
	private final int lockedSlotIndex;
	private final SimpleContainer pouchContainer;

	public BlossomPouchMenu(int containerId, Inventory playerInventory, int lockedSlotIndex) {
		super(ModMenus.BLOSSOM_POUCH, containerId);
		this.playerInventory = playerInventory;
		this.lockedSlotIndex = lockedSlotIndex;
		this.pouchContainer = new SimpleContainer(BlossomPouchItem.SLOT_COUNT) {
			@Override
			public void setChanged() {
				super.setChanged();
				saveToPouchStack();
			}
		};

		// 从当前缀花囊读取 9 格数据
		ItemStack pouch = getPouchStack();
		if (pouch.getItem() instanceof BlossomPouchItem) {
			NonNullList<ItemStack> items = BlossomPouchItem.getContents(pouch);
			for (int i = 0; i < BlossomPouchItem.SLOT_COUNT; i++) {
				this.pouchContainer.setItem(i, items.get(i));
			}
		}

		// 3×3 花尘槽（嵌于亚麻束口香囊中央：起始 x=62, y=28）
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 3; col++) {
				this.addSlot(new Slot(this.pouchContainer, col + row * 3, 62 + col * 18, 28 + row * 18) {
					@Override
					public boolean mayPlace(ItemStack stack) {
						return stack.getItem() instanceof FlowerDustItem;
					}
				});
			}
		}

		// 玩家主背包 (9..35)
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				int invSlot = col + row * 9 + 9;
				this.addSlot(createPlayerSlot(playerInventory, invSlot, 8 + col * 18, 114 + row * 18));
			}
		}

		// 玩家快捷栏 (0..8)
		for (int col = 0; col < 9; col++) {
			this.addSlot(createPlayerSlot(playerInventory, col, 8 + col * 18, 172));
		}
	}

	public int getLockedSlotIndex() {
		return this.lockedSlotIndex;
	}

	public SimpleContainer getPouchContainer() {
		return this.pouchContainer;
	}

	private Slot createPlayerSlot(Inventory inv, int invSlot, int x, int y) {
		boolean locked = (invSlot == this.lockedSlotIndex);
		return new Slot(inv, invSlot, x, y) {
			@Override
			public boolean mayPickup(Player player) {
				return !locked;
			}

			@Override
			public boolean mayPlace(ItemStack stack) {
				return !locked;
			}
		};
	}

	private ItemStack getPouchStack() {
		if (this.lockedSlotIndex == BlossomPouchItem.OFFHAND_SLOT_MARKER) {
			return this.playerInventory.player.getOffhandItem();
		}
		if (this.lockedSlotIndex >= 0 && this.lockedSlotIndex < this.playerInventory.getContainerSize()) {
			return this.playerInventory.getItem(this.lockedSlotIndex);
		}
		return ItemStack.EMPTY;
	}

	private void saveToPouchStack() {
		ItemStack pouch = getPouchStack();
		if (!(pouch.getItem() instanceof BlossomPouchItem)) {
			return;
		}
		NonNullList<ItemStack> items = NonNullList.withSize(BlossomPouchItem.SLOT_COUNT, ItemStack.EMPTY);
		for (int i = 0; i < BlossomPouchItem.SLOT_COUNT; i++) {
			items.set(i, this.pouchContainer.getItem(i).copy());
		}
		BlossomPouchItem.setContents(pouch, items);
	}

	@Override
	public void clicked(int slotId, int button, ContainerInput input, Player player) {
		// 禁止使用数字键将锁定槽位的缀花囊换走，或直接按 Q 扔出
		if (input == ContainerInput.SWAP && (button == this.lockedSlotIndex || this.lockedSlotIndex == BlossomPouchItem.OFFHAND_SLOT_MARKER && button == 40)) {
			return;
		}
		if (slotId >= 0 && slotId < this.slots.size()) {
			Slot slot = this.slots.get(slotId);
			if (slot.container == this.playerInventory && slot.getContainerSlot() == this.lockedSlotIndex) {
				return;
			}
		}
		super.clicked(slotId, button, input, player);
	}

	@Override
	public boolean stillValid(Player player) {
		return getPouchStack().getItem() instanceof BlossomPouchItem;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		ItemStack moved = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot != null && slot.hasItem()) {
			ItemStack stack = slot.getItem();
			if (slot.container == this.playerInventory && slot.getContainerSlot() == this.lockedSlotIndex) {
				return ItemStack.EMPTY;
			}
			moved = stack.copy();
			if (index < BlossomPouchItem.SLOT_COUNT) {
				if (!this.moveItemStackTo(stack, BlossomPouchItem.SLOT_COUNT, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else {
				if (!(stack.getItem() instanceof FlowerDustItem)) {
					return ItemStack.EMPTY;
				}
				if (!this.moveItemStackTo(stack, 0, BlossomPouchItem.SLOT_COUNT, false)) {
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
		saveToPouchStack();
	}
}
