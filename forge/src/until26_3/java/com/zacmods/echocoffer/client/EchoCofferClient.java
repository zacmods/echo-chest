package com.zacmods.echocoffer.client;

import net.minecraft.client.gui.screens.MenuScreens;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import com.zacmods.echocoffer.EchoCofferMod;

/** Minecraft 26.1 to 26.3: screens are linked to their menu type during client setup. */
public final class EchoCofferClient {
	private EchoCofferClient() {
	}

	public static void init(FMLJavaModLoadingContext context) {
		FMLClientSetupEvent.getBus(context.getModBusGroup()).addListener(EchoCofferClient::onClientSetup);
	}

	private static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> MenuScreens.register(EchoCofferMod.MENU.get(), EchoCofferScreen::new));
	}
}
