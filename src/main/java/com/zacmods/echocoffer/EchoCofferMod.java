package com.zacmods.echocoffer;

import java.util.Set;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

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

	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
	private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MOD_ID);
	private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, MOD_ID);

	public static final RegistryObject<EchoCofferBlock> BLOCK = BLOCKS.register("echo_coffer", () -> new EchoCofferBlock(
			BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_TILES)
					.strength(6.0F, 1200.0F)
					.lightLevel(state -> state.getValue(EchoCofferBlock.LIT) ? 12 : 3)
					.setId(BLOCKS.key("echo_coffer"))));

	public static final RegistryObject<BlockItem> ITEM = ITEMS.register("echo_coffer",
			() -> new BlockItem(BLOCK.get(), new Item.Properties().setId(ITEMS.key("echo_coffer")).useBlockDescriptionPrefix().rarity(Rarity.EPIC)));

	public static final RegistryObject<BlockEntityType<EchoCofferBlockEntity>> BLOCK_ENTITY = BLOCK_ENTITIES.register("echo_coffer",
			() -> new BlockEntityType<>(EchoCofferBlockEntity::new, Set.<Block>of(BLOCK.get())));

	public static final RegistryObject<MenuType<EchoCofferMenu>> MENU = MENUS.register("echo_coffer",
			() -> new MenuType<>(EchoCofferMenu::new, FeatureFlags.VANILLA_SET));

	/** Extra pool added to Ancient City chests: a small chance of an Echo Coffer. */
	private static final ResourceKey<LootTable> ANCIENT_CITY_EXTRA = ResourceKey.create(Registries.LOOT_TABLE, id("inject/ancient_city"));
	/** Extra pool added to the Warden: always one Echo Coffer. */
	private static final ResourceKey<LootTable> WARDEN_EXTRA = ResourceKey.create(Registries.LOOT_TABLE, id("inject/warden"));

	public EchoCofferMod(FMLJavaModLoadingContext context) {
		IEventBus modBus = context.getModEventBus();
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		BLOCK_ENTITIES.register(modBus);
		MENUS.register(modBus);

		modBus.addListener(EchoCofferMod::addToCreativeTab);
		MinecraftForge.EVENT_BUS.addListener(EchoCofferMod::addToLootTables);

		if (FMLEnvironment.dist == Dist.CLIENT) {
			EchoCofferClient.init(modBus);
		}

		LOGGER.info("Echo Coffer loaded");
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
			event.accept(ITEM);
		}
	}

	/**
	 * The chances live in the mod's own loot tables (data/zacs_echo_coffer/loot_table/inject),
	 * so a data pack can change them without touching the code.
	 */
	private static void addToLootTables(LootTableLoadEvent event) {
		ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, event.getName());

		if (BuiltInLootTables.ANCIENT_CITY.equals(key)) {
			event.getTable().addPool(LootPool.lootPool()
					.add(NestedLootTable.lootTableReference(ANCIENT_CITY_EXTRA))
					.build());
		} else if (key.equals(EntityType.WARDEN.getDefaultLootTable().orElse(null))) {
			event.getTable().addPool(LootPool.lootPool()
					.add(NestedLootTable.lootTableReference(WARDEN_EXTRA))
					.build());
		}
	}
}
