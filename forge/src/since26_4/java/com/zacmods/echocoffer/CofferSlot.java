package com.zacmods.echocoffer;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;

/** Minecraft 26.4 and later: every slot belongs to a section; the coffer's own slots are its container. */
public class CofferSlot extends Slot {
	public CofferSlot(Container container, int slot, int x, int y) {
		super(container, slot, x, y, Slot.Section.CONTAINER);
	}
}
