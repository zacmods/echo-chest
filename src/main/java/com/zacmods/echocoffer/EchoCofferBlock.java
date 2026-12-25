package com.zacmods.echocoffer;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Echo Coffer. Right-click to open it. While it's working (glowing) it can't be opened.
 * Broken, it drops itself and spills whatever is inside, like a chest.
 */
public class EchoCofferBlock extends BaseEntityBlock {
	/** On while the box is copying something. */
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	public static final MapCodec<EchoCofferBlock> CODEC = simpleCodec(EchoCofferBlock::new);

	public EchoCofferBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(LIT, false));
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LIT);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new EchoCofferBlockEntity(pos, state);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer
				&& level.getBlockEntity(pos) instanceof EchoCofferBlockEntity box) {
			if (box.isWorking()) {
				serverPlayer.displayClientMessage(Component.translatable("message.zacs_echo_coffer.busy"), true);
			} else {
				serverPlayer.openMenu(box);
			}
		}

		return InteractionResult.sidedSuccess(level.isClientSide());
	}

	/** Spills the contents when the box is broken (later versions of Minecraft do this by themselves). */
	@Override
	public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof EchoCofferBlockEntity box) {
			Containers.dropContents(level, pos, box);
			level.updateNeighbourForOutputSignal(pos, this);
		}

		super.onRemove(state, level, pos, newState, movedByPiston);
	}

	/** The copying animation runs on scheduled block ticks, a step every few ticks. */
	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (level.getBlockEntity(pos) instanceof EchoCofferBlockEntity box) {
			box.workTick(level, pos, state);
		}
	}
}
