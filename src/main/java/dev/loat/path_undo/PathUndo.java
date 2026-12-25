package dev.loat.path_undo;

import dev.loat.path_undo.logging.Logger;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.BlockEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;


public class PathUndo implements ModInitializer {

    /**
     * Mod entry point. Registers a callback for when the player uses a block.
     * If the block is a dirt path and the player is holding a shovel,
     * it will turn the dirt path back into regular dirt, play a sound, and damage the shovel.
     */
    @Override
    public void onInitialize() {
        Logger.setLoggerClass(this.getClass());
        Logger.info("Mod initialized!");

        BlockEvents.USE_ITEM_ON.register((
            itemStack,
            blockState,
            level,
            blockPos,
            player,
            hand,
            hitResult
        ) -> {
            if (level.isClientSide()) return InteractionResult.PASS;

            if (blockState.is(Blocks.DIRT_PATH) && itemStack.is(ItemTags.SHOVELS)) {

                level.setBlockAndUpdate(blockPos, Blocks.DIRT.defaultBlockState());

                level.playSound(null, blockPos, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0F, 1.0F);

                itemStack.hurtAndBreak(1, player, hand);

                player.swing(hand, itemStack.getInteractAnimation(), true);
                
                return InteractionResult.CONSUME;
            }

            return InteractionResult.PASS;
        });
    }
}
