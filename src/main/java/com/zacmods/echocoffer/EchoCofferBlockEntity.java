package com.zacmods.echocoffer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Three slots: two that take one echo shard each, and the item to copy.
 *
 * <p>When the last player looking inside closes the box, and both shard slots are filled and it
 * holds an item it accepts, it uses up both shards and starts working. The item stays in its slot during the
 * animation (so breaking the box then just spills the original). At the end, the item and an exact
 * copy fly out of the top in opposite directions.
 *
 * <p>Hoppers can't reach the slots: everything goes in and out by hand.
 */
public class EchoCofferBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
	/** Two slots that each hold one echo shard, then the item slot. */
	public static final int SHARD_SLOT_A = 0;
	public static final int SHARD_SLOT_B = 1;
	public static final int ITEM_SLOT = 2;
	public static final int SLOT_COUNT = 3;

	/** Ticks between animation steps, and how many steps (4 x 15 = 3 seconds). */
	private static final int STEP_TICKS = 4;
	private static final int STEPS = 15;

	private static final int[] NO_SLOTS = new int[0];

	private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
	/** 0 when idle, otherwise the animation step it's on. */
	private int step;

	public EchoCofferBlockEntity(BlockPos pos, BlockState state) {
		super(EchoCofferMod.BLOCK_ENTITY.get(), pos, state);
	}

	public boolean isWorking() {
		return step > 0;
	}

	// ---------------------------------------------------------------- duplicating

	/** Called on the server when a player closes this box's screen. */
	public void onMenuClosed(ServerPlayer closer) {
		if (!(level instanceof ServerLevel serverLevel) || isWorking() || isRemoved()) {
			return;
		}

		// Wait until everyone looking inside has closed it.
		for (Player other : serverLevel.players()) {
			if (other != closer && other.containerMenu instanceof EchoCofferMenu menu && menu.isFor(this)) {
				return;
			}
		}

		ItemStack target = items.get(ITEM_SLOT);

		if (target.isEmpty()) {
			return;
		}

		if (!Duplication.canDuplicate(target)) {
			closer.displayClientMessage(Component.translatable("message.zacs_echo_coffer.refused"), true);
			return;
		}

		if (!Duplication.isFuel(items.get(SHARD_SLOT_A)) || !Duplication.isFuel(items.get(SHARD_SLOT_B))) {
			closer.displayClientMessage(Component.translatable("message.zacs_echo_coffer.needs_shards"), true);
			return;
		}

		items.set(SHARD_SLOT_A, ItemStack.EMPTY);
		items.set(SHARD_SLOT_B, ItemStack.EMPTY);
		step = 1;
		setChanged();

		BlockPos pos = getBlockPos();
		serverLevel.setBlock(pos, getBlockState().setValue(EchoCofferBlock.LIT, true), 3);
		serverLevel.playSound(null, pos, SoundEvents.SCULK_CATALYST_BLOOM, SoundSource.BLOCKS, 1.5F, 0.8F);
		serverLevel.scheduleTick(pos, getBlockState().getBlock(), STEP_TICKS);
	}

	/** One step of the animation, from the block's scheduled tick. */
	public void workTick(ServerLevel level, BlockPos pos, BlockState state) {
		if (!isWorking()) {
			return;
		}

		double x = pos.getX() + 0.5;
		double y = pos.getY() + 1.05;
		double z = pos.getZ() + 0.5;

		// Souls rise faster as it builds up.
		level.sendParticles(ParticleTypes.SCULK_SOUL, x, y, z, 1 + step / 4, 0.35, 0.15, 0.35, 0.02 + step * 0.003);

		if (step % 4 == 1) {
			level.playSound(null, pos, SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.BLOCKS, 1.0F, 0.6F + step * 0.06F);
		}

		if (step >= STEPS) {
			finish(level, pos, state);
			return;
		}

		step++;
		setChanged();
		level.scheduleTick(pos, state.getBlock(), STEP_TICKS);
	}

	private void finish(ServerLevel level, BlockPos pos, BlockState state) {
		ItemStack original = items.get(ITEM_SLOT);
		items.set(ITEM_SLOT, ItemStack.EMPTY);
		step = 0;
		setChanged();

		if (state.hasProperty(EchoCofferBlock.LIT)) {
			level.setBlock(pos, state.setValue(EchoCofferBlock.LIT, false), 3);
		}

		double x = pos.getX() + 0.5;
		double y = pos.getY() + 1.1;
		double z = pos.getZ() + 0.5;

		level.sendParticles(ParticleTypes.SONIC_BOOM, x, y + 0.3, z, 1, 0.0, 0.0, 0.0, 0.0);
		level.sendParticles(ParticleTypes.SCULK_SOUL, x, y, z, 12, 0.3, 0.3, 0.3, 0.06);
		level.playSound(null, pos, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.BLOCKS, 0.5F, 1.6F);

		if (original.isEmpty()) {
			return;
		}

		ItemStack copy = original.copy();

		// Thrown apart so they land as two separate items instead of merging on the ground.
		double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
		double dx = Math.cos(angle) * 0.2;
		double dz = Math.sin(angle) * 0.2;
		popOut(level, x, y, z, original, dx, dz);
		popOut(level, x, y, z, copy, -dx, -dz);
	}

	private static void popOut(ServerLevel level, double x, double y, double z, ItemStack stack, double dx, double dz) {
		ItemEntity entity = new ItemEntity(level, x, y, z, stack);
		entity.setDeltaMovement(dx, 0.35, dz);
		entity.setDefaultPickUpDelay();
		level.addFreshEntity(entity);
	}

	// ---------------------------------------------------------------- saving

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		ContainerHelper.saveAllItems(tag, items, registries);
		tag.putInt("step", step);
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		items.clear();
		ContainerHelper.loadAllItems(tag, items, registries);
		step = Math.max(0, Math.min(STEPS, tag.getIntOr("step", 0)));
	}

	// ---------------------------------------------------------------- screen

	@Override
	public Component getDisplayName() {
		return Component.translatable("block.zacs_echo_coffer.echo_coffer");
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
		return new EchoCofferMenu(containerId, inventory, this);
	}

	// ---------------------------------------------------------------- container

	@Override
	public int getContainerSize() {
		return SLOT_COUNT;
	}

	@Override
	public boolean isEmpty() {
		for (ItemStack stack : items) {
			if (!stack.isEmpty()) {
				return false;
			}
		}

		return true;
	}

	@Override
	public ItemStack getItem(int slot) {
		return slot >= 0 && slot < items.size() ? items.get(slot) : ItemStack.EMPTY;
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		ItemStack removed = ContainerHelper.removeItem(items, slot, amount);

		if (!removed.isEmpty()) {
			setChanged();
		}

		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return ContainerHelper.takeItem(items, slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		if (slot < 0 || slot >= items.size()) {
			return;
		}

		items.set(slot, stack);
		setChanged();
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return slot == ITEM_SLOT ? Duplication.canDuplicate(stack) : Duplication.isFuel(stack);
	}

	@Override
	public boolean stillValid(Player player) {
		return Container.stillValidBlockEntity(this, player);
	}

	@Override
	public void clearContent() {
		items.clear();
		setChanged();
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return NO_SLOTS;
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
		return false;
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
		return false;
	}
}
