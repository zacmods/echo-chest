package com.zacmods.echocoffer.client;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

import com.zacmods.echocoffer.EchoCofferMenu;
import com.zacmods.echocoffer.EchoCofferMod;

/**
 * Minecraft 26.4 and later: screens live in a client registry, under the same name as their menu type.
 */
public final class EchoCofferClient {
	private EchoCofferClient() {
	}

	public static void init(FMLJavaModLoadingContext context) {
		DeferredRegister<MenuScreens.ScreenConstructor<?, ?>> screens = DeferredRegister.create(ClientRegistries.MENU_SCREEN, EchoCofferMod.MOD_ID);
		screens.register("echo_coffer", () -> (MenuScreens.ScreenConstructor<EchoCofferMenu, EchoCofferScreen>) EchoCofferScreen::new);
		screens.register(context.getModBusGroup());
	}
}
