package com.zacmods.echocoffer;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.zacmods.echocoffer.client.EchoCofferClient;

/**
 * The Echo Coffer. Put two echo shards and an item in, close it, and after a short
 * sculk animation the item and an exact copy of it pop out.
 *
 * <p>Found rarely in Ancient City chests, and every Warden drops one.
 */
@Mod(EchoCofferMod.MOD_ID)
public final class EchoCofferMod {
	public static final String MOD_ID = "zacs_echo_coffer";
	public static final Logger LOGGER = LogUtils.getLogger();

	private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
	private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
	private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
	private static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, MOD_ID);

	public static final DeferredBlock<EchoCofferBlock> BLOCK = BLOCKS.register("echo_coffer", () -> new EchoCofferBlock(
			BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_TILES)
					.strength(6.0F, 1200.0F)
					.lightLevel(state -> state.getValue(EchoCofferBlock.LIT) ? 12 : 3)));

	public static final DeferredItem<BlockItem> ITEM = ITEMS.register("echo_coffer",
			name -> new BlockItem(BLOCK.get(), new Item.Properties().rarity(Rarity.EPIC)));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EchoCofferBlockEntity>> BLOCK_ENTITY = BLOCK_ENTITY_TYPES.register("echo_coffer",
			() -> BlockEntityType.Builder.of(EchoCofferBlockEntity::new, BLOCK.get()).build(null));

	public static final DeferredHolder<MenuType<?>, MenuType<EchoCofferMenu>> MENU = MENU_TYPES.register("echo_coffer",
			() -> new MenuType<>(EchoCofferMenu::new, FeatureFlags.VANILLA_SET));

	/** Extra pool added to Ancient City chests: a small chance of an Echo Coffer. */
	private static final ResourceKey<LootTable> ANCIENT_CITY_EXTRA = ResourceKey.create(Registries.LOOT_TABLE, id("inject/ancient_city"));
	/** Extra pool added to the Warden: always one Echo Coffer. */
	private static final ResourceKey<LootTable> WARDEN_EXTRA = ResourceKey.create(Registries.LOOT_TABLE, id("inject/warden"));

	public EchoCofferMod(IEventBus modBus) {
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		BLOCK_ENTITY_TYPES.register(modBus);
		MENU_TYPES.register(modBus);

		modBus.addListener(EchoCofferMod::addToCreativeTab);
		NeoForge.EVENT_BUS.addListener(EchoCofferMod::addToLootTables);

		if (FMLEnvironment.dist == Dist.CLIENT) {
			EchoCofferClient.init(modBus);
		}

		LOGGER.info("Echo Coffer loaded");
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}

	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
			event.accept(ITEM);
		}
	}

	/**
	 * The chances live in the mod's own loot tables (data/zacs_echo_coffer/loot_tables/inject),
	 * so a data pack can change them without touching the code.
	 */
	private static void addToLootTables(LootTableLoadEvent event) {
		ResourceLocation name = event.getName();

		if (BuiltInLootTables.ANCIENT_CITY.location().equals(name)) {
			event.getTable().addPool(LootPool.lootPool()
					.name(MOD_ID + ":ancient_city")
					.add(NestedLootTable.lootTableReference(ANCIENT_CITY_EXTRA))
					.build());
		} else if (EntityType.WARDEN.getDefaultLootTable().location().equals(name)) {
			event.getTable().addPool(LootPool.lootPool()
					.name(MOD_ID + ":warden")
					.add(NestedLootTable.lootTableReference(WARDEN_EXTRA))
					.build());
		}
	}
}
