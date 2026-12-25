package com.zacmods.echocoffer.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import com.zacmods.echocoffer.EchoCofferMod;

/** Client-only setup: links the Echo Coffer's menu to its screen. Never loaded on a dedicated server. */
@Mod(value = EchoCofferMod.MOD_ID, dist = Dist.CLIENT)
public final class EchoCofferClient {
	public EchoCofferClient(IEventBus modBus) {
		modBus.addListener(EchoCofferClient::registerScreens);
	}

	private static void registerScreens(RegisterMenuScreensEvent event) {
		event.register(EchoCofferMod.MENU.get(), EchoCofferScreen::new);
	}
}
