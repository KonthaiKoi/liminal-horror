package com.example.horror.block;

import com.example.horror.lore.LoreManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Spot the memory that was altered: one pane in five has a different face. */
public class MemoryPaneBlock extends Block {
    public static final BooleanProperty ODD = BooleanProperty.create("odd");

    public MemoryPaneBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ODD, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ODD);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (player instanceof ServerPlayer server) LoreManager.memory(server, state.getValue(ODD));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
