package com.zacmods.echocoffer.client;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import com.zacmods.echocoffer.EchoCofferMod;

/** Links the Echo Coffer's menu to its screen. Only loaded on the client. */
public final class EchoCofferClient {
	private EchoCofferClient() {
	}

	public static void init(IEventBus modBus) {
		modBus.addListener(EchoCofferClient::registerScreens);
	}

	private static void registerScreens(RegisterMenuScreensEvent event) {
		event.register(EchoCofferMod.MENU.get(), EchoCofferScreen::new);
	}
}
