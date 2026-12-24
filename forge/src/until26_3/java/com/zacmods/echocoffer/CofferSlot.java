package com.zacmods.echocoffer;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;

/** Minecraft 26.1 to 26.3: a plain slot. (26.4 added slot sections.) */
public class CofferSlot extends Slot {
	public CofferSlot(Container container, int slot, int x, int y) {
		super(container, slot, x, y);
	}
}
