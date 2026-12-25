package com.zacmods.echocoffer;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;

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

		BundleContents bundle = stack.get(DataComponents.BUNDLE_CONTENTS);

		if (bundle != null && !bundle.isEmpty()) {
			return true;
		}

		// Backpacks and the like from other mods that expose NeoForge's item handler.
		try {
			ResourceHandler<ItemResource> handler = stack.getCapability(Capabilities.Item.ITEM, ItemAccess.forStack(stack));

			if (handler != null) {
				for (int i = 0; i < handler.size(); i++) {
					if (!handler.getResource(i).isEmpty() && handler.getAmountAsLong(i) > 0) {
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
