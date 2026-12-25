package com.zacmods.echocoffer.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import com.zacmods.echocoffer.EchoCofferMenu;
import com.zacmods.echocoffer.EchoCofferMod;

/**
 * Two echo shard slots on the left, the item slot on the right, a sculk arrow between them.
 * Empty shard slots show a faded echo shard so it's clear what goes there.
 */
public class EchoCofferScreen extends AbstractContainerScreen<EchoCofferMenu> {
	private static final ResourceLocation TEXTURE = EchoCofferMod.id("textures/gui/container/echo_coffer.png");
	private static final int GHOST_TINT = 0xA08B8B8B;
	private static final ItemStack SHARD_ICON = new ItemStack(Items.ECHO_SHARD);

	public EchoCofferScreen(EchoCofferMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
		imageWidth = 176;
		imageHeight = 166;
		inventoryLabelY = imageHeight - 94;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		renderTooltip(graphics, mouseX, mouseY);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		super.renderLabels(graphics, mouseX, mouseY);

		Component hint = Component.translatable("gui.zacs_echo_coffer.hint");

		// Translations can be longer; fall back to a short hint rather than spill past the edges.
		if (font.width(hint) > imageWidth - 12) {
			hint = Component.translatable("gui.zacs_echo_coffer.hint_short");
		}

		graphics.drawString(font, hint, (imageWidth - font.width(hint)) / 2, 60, 0xFF4A6B70, false);
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		graphics.blit(RenderType::guiTextured, TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);

		// Faded echo shard in each empty shard slot.
		for (Slot slot : menu.slots) {
			if (slot instanceof EchoCofferMenu.ShardSlot && !slot.hasItem()) {
				int x = leftPos + slot.x;
				int y = topPos + slot.y;
				graphics.renderItem(SHARD_ICON, x, y);
				// Items are drawn at depth 150, so lift the tint above the item.
				graphics.pose().pushPose();
				graphics.pose().translate(0.0F, 0.0F, 200.0F);
				graphics.fill(x, y, x + 16, y + 16, GHOST_TINT);
				graphics.pose().popPose();
			}
		}
	}
}
