package com.example.horror.block;

import com.example.horror.lore.Endings;
import com.example.horror.lore.LoreManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class StationBlock extends Block {
    public enum Type { CLUE, SHARD, GATE }

    private final Type type;

    public StationBlock(Properties properties, Type type) {
        super(properties);
        this.type = type;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (player instanceof ServerPlayer server && hand == InteractionHand.MAIN_HAND) {
            switch (type) {
                case CLUE -> LoreManager.clue(server);
                case SHARD -> LoreManager.shard(server);
                case GATE -> Endings.gate(server);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
