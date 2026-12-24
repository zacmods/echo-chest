package com.zacmods.echocoffer;

import java.util.Set;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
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
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.LootTableLoadEvent;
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

	public static final RegistryObject<BlockItem> ITEM = ITEMS.register("echo_coffer", () -> new BlockItem(
			BLOCK.get(),
			new Item.Properties().setId(ITEMS.key("echo_coffer")).useBlockDescriptionPrefix().rarity(Rarity.EPIC)));

	public static final RegistryObject<BlockEntityType<EchoCofferBlockEntity>> BLOCK_ENTITY = BLOCK_ENTITIES.register("echo_coffer",
			() -> new BlockEntityType<>(EchoCofferBlockEntity::new, Set.<Block>of(BLOCK.get())));

	public static final RegistryObject<MenuType<EchoCofferMenu>> MENU = MENUS.register("echo_coffer",
			() -> new MenuType<>(EchoCofferMenu::new, FeatureFlags.VANILLA_SET));

	/** Ancient City chests: one Echo Coffer against this much nothing, so about 1 chest in 25. */
	private static final int ANCIENT_CITY_EMPTY_WEIGHT = 24;

	public EchoCofferMod(FMLJavaModLoadingContext context) {
		var modBus = context.getModBusGroup();
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		BLOCK_ENTITIES.register(modBus);
		MENUS.register(modBus);

		BuildCreativeModeTabContentsEvent.BUS.addListener(EchoCofferMod::addToCreativeTab);
		LootTableLoadEvent.BUS.addListener(EchoCofferMod::addToLootTables);

		if (FMLEnvironment.dist == Dist.CLIENT) {
			EchoCofferClient.init(context);
		}

		LOGGER.info("Echo Coffer loaded");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
			event.accept(ITEM);
		}
	}

	/** Adds the Echo Coffer to Ancient City chests (rarely) and the Warden's drops (always). */
	private static void addToLootTables(LootTableLoadEvent event) {
		LootTable table = event.getTable();

		if (table == null) {
			return;
		}

		Identifier name = event.getName();

		if (name.equals(BuiltInLootTables.ANCIENT_CITY.identifier())) {
			table.addPool(LootPool.lootPool()
					.add(LootItem.lootTableItem(ITEM.get()))
					.add(EmptyLootItem.emptyItem().setWeight(ANCIENT_CITY_EMPTY_WEIGHT))
					.build());
		} else if (name.equals(wardenLootTable())) {
			table.addPool(LootPool.lootPool()
					.add(LootItem.lootTableItem(ITEM.get()))
					.build());
		}
	}

	/** Looked up by name: the Warden's entity type moved class in 26.2. */
	private static @Nullable Identifier wardenLootTable() {
		return BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("warden"))
				.getDefaultLootTable()
				.map(ResourceKey::identifier)
				.orElse(null);
	}
}
