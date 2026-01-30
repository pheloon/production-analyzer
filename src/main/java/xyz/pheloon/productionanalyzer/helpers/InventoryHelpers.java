package xyz.pheloon.productionanalyzer.helpers;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import xyz.pheloon.productionanalyzer.InventorySnapshot;

public class InventoryHelpers {
    public static boolean isBlockEntityTrackable(BlockEntity blockEntity) {
        return blockEntity instanceof ChestBlockEntity || blockEntity instanceof HopperBlockEntity || blockEntity instanceof ShulkerBoxBlockEntity;
    }
}
