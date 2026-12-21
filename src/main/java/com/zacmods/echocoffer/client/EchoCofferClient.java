package com.zacmods.echocoffer.client;

import net.minecraft.client.gui.screens.MenuScreens;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import com.zacmods.echocoffer.EchoCofferMenu;
import com.zacmods.echocoffer.EchoCofferMod;

/** Client-only setup: links the Echo Coffer's menu to its screen. Never loaded on a dedicated server. */
@Mod(value = EchoCofferMod.MOD_ID, dist = Dist.CLIENT)
public class EchoCofferClient {
	private static final DependentDeferredRegister.MenuScreen MENU_SCREENS = DependentDeferredRegister.createMenuScreens(EchoCofferMod.MOD_ID);

	public static final DeferredHolder<MenuScreens.ScreenConstructor<?, ?>, MenuScreens.ScreenConstructor<EchoCofferMenu, EchoCofferScreen>> SCREEN =
			MENU_SCREENS.registerScreen(EchoCofferMod.MENU, EchoCofferScreen::new);

	public EchoCofferClient(IEventBus modBus) {
		MENU_SCREENS.register(modBus);
	}
}
