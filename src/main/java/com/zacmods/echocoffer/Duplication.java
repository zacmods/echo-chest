package com.zacmods.echocoffer;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;

/**
 * What the duplicator will and won't copy.
 *
 * <p>Anything goes (enchanted gear, whole stacks, the dragon egg) except:
 * <ul>
 *   <li>echo shards, which are its fuel (copying them would mean endless fuel),</li>
 *   <li>the duplicator itself (endless duplicators),</li>
 *   <li>anything that holds other items: filled shulker boxes, bundles and other containers,
 *       so shards or duplicators can't be smuggled in, and</li>
 *   <li>anything in the {@code zacs_echo_coffer:cannot_duplicate} item tag, which server owners
 *       can add to with a data pack.</li>
 * </ul>
 * Empty shulker boxes and bundles are fine.
 */
public final class Duplication {
	public static final TagKey<Item> CANNOT_DUPLICATE = TagKey.create(Registries.ITEM, EchoCofferMod.id("cannot_duplicate"));

	private Duplication() {
	}

	public static boolean isFuel(ItemStack stack) {
		return stack.is(Items.ECHO_SHARD);
	}

	public static boolean canDuplicate(ItemStack stack) {
		if (stack.isEmpty() || isFuel(stack) || stack.is(EchoCofferMod.ITEM.get()) || stack.is(CANNOT_DUPLICATE)) {
			return false;
		}

		return !holdsItems(stack);
	}

	/** True if the item has other items inside it (shulker box, bundle, a chest picked up with its contents...). */
	public static boolean holdsItems(ItemStack stack) {
		ItemContainerContents contents = stack.get(DataComponents.CONTAINER);

		if (contents != null) {
			NonNullList<ItemStack> inside = NonNullList.withSize(256, ItemStack.EMPTY);
			contents.copyInto(inside);

			for (ItemStack item : inside) {
				if (!item.isEmpty()) {
					return true;
				}
			}
		}

		// Bundles, plus backpacks and the like from other mods that use Fabric's item storage.
		try {
			Storage<ItemVariant> storage = ItemStorage.ITEM.find(stack, ContainerItemContext.withConstant(stack));

			if (storage != null) {
				for (StorageView<ItemVariant> view : storage.nonEmptyViews()) {
					if (view.getAmount() > 0) {
						return true;
					}
				}
			}
		} catch (RuntimeException e) {
			// If another mod's storage misbehaves, be safe and refuse it.
			return true;
		}

		// Backpacks and the like from other mods that expose Forge's item handler.
		try {
			IItemHandler handler = stack.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null);

			if (handler != null) {
				for (int slot = 0; slot < handler.getSlots(); slot++) {
					if (!handler.getStackInSlot(slot).isEmpty()) {
						return true;
					}
				}
			}
		} catch (RuntimeException e) {
			// If another mod's item handler misbehaves, be safe and refuse it.
			return true;
		}

		return false;
	}
}
