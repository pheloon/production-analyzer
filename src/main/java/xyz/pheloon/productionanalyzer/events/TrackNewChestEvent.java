package xyz.pheloon.productionanalyzer.events;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import xyz.pheloon.productionanalyzer.InventorySnapshot;
import xyz.pheloon.productionanalyzer.StorageIndex;
import xyz.pheloon.productionanalyzer.helpers.InventoryHelpers;
import xyz.pheloon.productionanalyzer.records.TrackedInventoryKey;

public class TrackNewChestEvent {
    public static ActionResult execute(PlayerEntity player, World world, Hand hand, BlockHitResult hitResult) {
        if (world.isClient()) return ActionResult.PASS;

        ItemStack stack = player.getStackInHand(hand);
        if (stack.getItem() != Items.WOODEN_HOE) return ActionResult.PASS;

        BlockPos pos = hitResult.getBlockPos();
        BlockEntity be = world.getBlockEntity(pos);
        if (!InventoryHelpers.isBlockEntityTrackable(be)) return ActionResult.PASS;

        TrackedInventoryKey key = new TrackedInventoryKey(
                world.getRegistryKey(),
                pos
        );

        if (StorageIndex.isTrackedInventory(key)) {
            StorageIndex.remove(key);
            player.sendMessage(Text.literal("Inventory unlinked"), true);
        } else {
            InventorySnapshot snap = InventorySnapshot.fromInventory((Inventory) be);
            StorageIndex.registerOrUpdate(key, snap);
            player.sendMessage(Text.literal("Inventory linked"), true);
        }

        return ActionResult.SUCCESS;
    }
}
