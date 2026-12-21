package com.zacmods.echocoffer;

import org.jspecify.annotations.Nullable;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The Echo Coffer's screen: two echo shard slots (one shard each), the item slot, and the player's inventory.
 * Closing it is what starts the copy (see {@link EchoCofferBlockEntity#onMenuClosed}).
 */
public class EchoCofferMenu extends AbstractContainerMenu {
	public static final int SHARD_A_X = 35;
	public static final int SHARD_B_X = 53;
	public static final int ITEM_X = 116;
	public static final int SLOT_Y = 35;

	private static final int PLAYER_START = EchoCofferBlockEntity.SLOT_COUNT;
	private static final int PLAYER_END = PLAYER_START + 36;

	private final Container container;
	private final @Nullable EchoCofferBlockEntity box;

	/** Client side. */
	public EchoCofferMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(EchoCofferBlockEntity.SLOT_COUNT), null);
	}

	/** Server side. */
	public EchoCofferMenu(int containerId, Inventory inventory, EchoCofferBlockEntity box) {
		this(containerId, inventory, box, box);
	}

	private EchoCofferMenu(int containerId, Inventory inventory, Container container, @Nullable EchoCofferBlockEntity box) {
		super(EchoCofferMod.MENU.get(), containerId);
		this.container = container;
		this.box = box;

		addSlot(new ShardSlot(container, EchoCofferBlockEntity.SHARD_SLOT_A, SHARD_A_X, SLOT_Y));
		addSlot(new ShardSlot(container, EchoCofferBlockEntity.SHARD_SLOT_B, SHARD_B_X, SLOT_Y));
		addSlot(new TargetSlot(container, EchoCofferBlockEntity.ITEM_SLOT, ITEM_X, SLOT_Y));
		addStandardInventorySlots(inventory, 8, 84);
	}

	public boolean isFor(EchoCofferBlockEntity other) {
		return box == other;
	}

	@Override
	public void removed(Player player) {
		super.removed(player);

		if (box != null && player instanceof ServerPlayer serverPlayer) {
			box.onMenuClosed(serverPlayer);
		}
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = slots.get(index);

		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}

		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();

		if (index < PLAYER_START) {
			if (!moveItemStackTo(stack, PLAYER_START, PLAYER_END, true)) {
				return ItemStack.EMPTY;
			}
		} else if (Duplication.isFuel(stack)) {
			if (!moveItemStackTo(stack, EchoCofferBlockEntity.SHARD_SLOT_A, EchoCofferBlockEntity.SHARD_SLOT_B + 1, false)) {
				return ItemStack.EMPTY;
			}
		} else if (!Duplication.canDuplicate(stack)
				|| !moveItemStackTo(stack, EchoCofferBlockEntity.ITEM_SLOT, EchoCofferBlockEntity.ITEM_SLOT + 1, false)) {
			return ItemStack.EMPTY;
		}

		if (stack.isEmpty()) {
			slot.set(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}

		return original;
	}

	@Override
	public boolean stillValid(Player player) {
		return container.stillValid(player);
	}

	/** One echo shard. */
	public static final class ShardSlot extends Slot {
		ShardSlot(Container container, int slot, int x, int y) {
			super(container, slot, x, y, Slot.Section.CONTAINER);
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return Duplication.isFuel(stack);
		}

		@Override
		public int getMaxStackSize() {
			return 1;
		}
	}

	/** Anything the coffer is willing to copy. */
	public static final class TargetSlot extends Slot {
		TargetSlot(Container container, int slot, int x, int y) {
			super(container, slot, x, y, Slot.Section.CONTAINER);
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return Duplication.canDuplicate(stack);
		}
	}
}
