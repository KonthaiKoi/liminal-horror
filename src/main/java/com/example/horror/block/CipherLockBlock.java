package com.example.horror.block;

import com.example.horror.lore.LoreManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Four in a row along +x. Each click turns one digit. */
public class CipherLockBlock extends Block {
    public static final IntegerProperty DIGIT = IntegerProperty.create("digit", 0, 9);
    public static final IntegerProperty INDEX = IntegerProperty.create("index", 0, 3);

    public CipherLockBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(DIGIT, 0).setValue(INDEX, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DIGIT, INDEX);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (player instanceof ServerPlayer server) {
            level.setBlock(pos, state.setValue(DIGIT, (state.getValue(DIGIT) + 1) % 10), 3);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.7F, 0.6F);
            LoreManager.checkLock(server, pos.west(state.getValue(INDEX)));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
