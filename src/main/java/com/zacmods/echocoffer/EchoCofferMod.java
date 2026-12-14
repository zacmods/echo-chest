package com.zacmods.echocoffer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;

/**
 * The Echo Coffer. Put two echo shards and an item in, close it, and after a short
 * sculk animation the item and an exact copy of it pop out.
 *
 * <p>Found rarely in Ancient City chests, and every Warden drops one.
 */
public class EchoCofferMod implements ModInitializer {
	public static final String MOD_ID = "zacs_echo_coffer";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final ResourceKey<Block> BLOCK_KEY = ResourceKey.create(Registries.BLOCK, id("echo_coffer"));
	public static final Block BLOCK = Registry.register(
			BuiltInRegistries.BLOCK,
			BLOCK_KEY,
			new EchoCofferBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_TILES)
					.strength(6.0F, 1200.0F)
					.lightLevel(state -> state.getValue(EchoCofferBlock.LIT) ? 12 : 3)
					.setId(BLOCK_KEY))
	);

	public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("echo_coffer"));
	public static final Item ITEM = Registry.register(
			BuiltInRegistries.ITEM,
			ITEM_KEY,
			new BlockItem(BLOCK, new Item.Properties().setId(ITEM_KEY).useBlockDescriptionPrefix().rarity(Rarity.EPIC))
	);

	public static final BlockEntityType<EchoCofferBlockEntity> BLOCK_ENTITY = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			id("echo_coffer"),
			FabricBlockEntityTypeBuilder.create(EchoCofferBlockEntity::new, BLOCK).build()
	);

	public static final MenuType<EchoCofferMenu> MENU = Registry.register(
			BuiltInRegistries.MENU,
			id("echo_coffer"),
			new MenuType<>(EchoCofferMenu::new, FeatureFlags.VANILLA_SET)
	);

	/** Extra pool added to Ancient City chests: a small chance of an Echo Coffer. */
	private static final ResourceKey<LootTable> ANCIENT_CITY_EXTRA = ResourceKey.create(Registries.LOOT_TABLE, id("inject/ancient_city"));
	/** Extra pool added to the Warden: always one Echo Coffer. */
	private static final ResourceKey<LootTable> WARDEN_EXTRA = ResourceKey.create(Registries.LOOT_TABLE, id("inject/warden"));

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(output -> output.accept(ITEM));

		// The chances live in the mod's own loot tables (data/zacs_echo_coffer/loot_table/inject),
		// so a data pack can change them without touching the code.
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (!source.isBuiltin()) {
				return;
			}

			if (BuiltInLootTables.ANCIENT_CITY.equals(key)) {
				tableBuilder.withPool(LootPool.lootPool()
						.add(NestedLootTable.lootTableReference(registries.getOrThrow(ANCIENT_CITY_EXTRA))));
			} else if (key.equals(EntityTypes.WARDEN.getDefaultLootTable().orElse(null))) {
				tableBuilder.withPool(LootPool.lootPool()
						.add(NestedLootTable.lootTableReference(registries.getOrThrow(WARDEN_EXTRA))));
			}
		});

		LOGGER.info("Echo Coffer loaded");
	}
}
