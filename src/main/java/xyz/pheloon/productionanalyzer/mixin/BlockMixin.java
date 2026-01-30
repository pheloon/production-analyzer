package xyz.pheloon.productionanalyzer.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xyz.pheloon.productionanalyzer.StorageIndex;
import xyz.pheloon.productionanalyzer.helpers.InventoryHelpers;
import xyz.pheloon.productionanalyzer.records.TrackedInventoryKey;

@Mixin(Block.class)
public abstract class BlockMixin {

    @Inject(
            method = "onBreak",
            at = @At("HEAD")
    )
    private void onBreak(
            World world, BlockPos pos, BlockState state, PlayerEntity player, CallbackInfoReturnable<BlockState> cir
    ) {
        if (world.isClient()) return;

        BlockEntity be = world.getBlockEntity(pos);
        if (!InventoryHelpers.isBlockEntityTrackable(be)) return;

        TrackedInventoryKey key = new TrackedInventoryKey(
                world.getRegistryKey(),
                pos
        );

        StorageIndex.remove(key);
    }
}
