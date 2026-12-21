package net.svisvi.jigsawpp.procedures.ut;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;

/**
 * Block#use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult) was split in 1.20.5 into
 * useItemOn (called for each hand, also with an empty hand, like the old use) and useWithoutItem.
 * The mod's blocks keep their old use(...) body and are called from useItemOn through these mappings.
 * PASS keeps meaning "not handled": PASS_TO_DEFAULT_BLOCK_INTERACTION lets the game continue exactly as PASS did
 * (the blocks have no useWithoutItem of their own, so the default PASS follows).
 */
public class LegacyBlockUse {
    public static ItemInteractionResult toItemInteractionResult(InteractionResult result) {
        return switch (result) {
            case SUCCESS, SUCCESS_NO_ITEM_USED -> ItemInteractionResult.SUCCESS;
            case CONSUME -> ItemInteractionResult.CONSUME;
            case CONSUME_PARTIAL -> ItemInteractionResult.CONSUME_PARTIAL;
            case PASS -> ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            case FAIL -> ItemInteractionResult.FAIL;
        };
    }

    public static InteractionResult fromItemInteractionResult(ItemInteractionResult result) {
        return result.result();
    }
}
