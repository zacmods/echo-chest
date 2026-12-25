package com.zacmods.echocoffer.client;

import net.minecraft.client.gui.screens.MenuScreens;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import com.zacmods.echocoffer.EchoCofferMod;

/** Links the Echo Coffer's menu to its screen. Only loaded on the client. */
public final class EchoCofferClient {
	private EchoCofferClient() {
	}

	public static void init(IEventBus modBus) {
		modBus.addListener(EchoCofferClient::onClientSetup);
	}

	public static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> MenuScreens.register(EchoCofferMod.MENU.get(), EchoCofferScreen::new));
	}
}
