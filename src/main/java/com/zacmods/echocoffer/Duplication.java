package com.zacmods.echocoffer;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.neoforged.neoforge.common.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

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
		// Shulker boxes, and chests or barrels picked up with their contents, keep them in BlockEntityTag.
		if (hasItemList(BlockItem.getBlockEntityData(stack))) {
			return true;
		}

		// Bundles keep theirs directly in the item's own tag, and so do many backpacks from other mods.
		if (hasItemList(stack.getTag())) {
			return true;
		}

		// Backpacks and the like from other mods that expose NeoForge's item handler.
		try {
			IItemHandler handler = stack.getCapability(Capabilities.ITEM_HANDLER).resolve().orElse(null);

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

	private static boolean hasItemList(CompoundTag tag) {
		return tag != null && tag.contains("Items", Tag.TAG_LIST) && !tag.getList("Items", Tag.TAG_COMPOUND).isEmpty();
	}
}
