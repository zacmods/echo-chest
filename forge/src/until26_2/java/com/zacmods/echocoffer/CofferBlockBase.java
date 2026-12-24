package com.zacmods.echocoffer;

import com.mojang.serialization.MapCodec;

import net.minecraft.world.level.block.BaseEntityBlock;

/** Minecraft 26.1 and 26.2: every block declares a codec. (26.3 removed block codecs.) */
public abstract class CofferBlockBase extends BaseEntityBlock {
	private static final MapCodec<EchoCofferBlock> CODEC = simpleCodec(EchoCofferBlock::new);

	protected CofferBlockBase(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
}
