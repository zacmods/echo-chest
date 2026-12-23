package com.zacmods.echocoffer.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import com.zacmods.echocoffer.EchoCofferMenu;
import com.zacmods.echocoffer.EchoCofferMod;

/**
 * Two echo shard slots on the left, the item slot on the right, a sculk arrow between them.
 * Empty shard slots show a faded echo shard so it's clear what goes there.
 *
 * <p>Minecraft 26.1 to 26.3: drawing methods still take the mouse position and partial tick.
 */
public class EchoCofferScreen extends AbstractContainerScreen<EchoCofferMenu> {
	private static final Identifier TEXTURE = EchoCofferMod.id("textures/gui/container/echo_coffer.png");
	private static final int GHOST_TINT = 0xA08B8B8B;
	private static final ItemStack SHARD_ICON = new ItemStack(Items.ECHO_SHARD);

	public EchoCofferScreen(EchoCofferMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 166);
		inventoryLabelY = imageHeight - 94;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);

		Component hint = Component.translatable("gui.zacs_echo_coffer.hint");

		// Translations can be longer; fall back to a short hint rather than spill past the edges.
		if (font.width(hint) > imageWidth - 12) {
			hint = Component.translatable("gui.zacs_echo_coffer.hint_short");
		}

		graphics.text(font, hint, leftPos + (imageWidth - font.width(hint)) / 2, topPos + 60, 0xFF4A6B70, false);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);

		// Faded echo shard in each empty shard slot.
		for (Slot slot : menu.slots) {
			if (slot instanceof EchoCofferMenu.ShardSlot && !slot.hasItem()) {
				int x = leftPos + slot.x;
				int y = topPos + slot.y;
				graphics.item(SHARD_ICON, x, y);
				graphics.fill(x, y, x + 16, y + 16, GHOST_TINT);
			}
		}
	}
}
