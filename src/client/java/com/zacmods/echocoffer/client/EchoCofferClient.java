package com.zacmods.echocoffer.client;

import net.minecraft.client.gui.screens.MenuScreens;

import net.fabricmc.api.ClientModInitializer;

import com.zacmods.echocoffer.EchoCofferMod;

public class EchoCofferClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MenuScreens.register(EchoCofferMod.MENU, EchoCofferScreen::new);
	}
}
