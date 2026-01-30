package xyz.pheloon.productionanalyzer.mixin;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xyz.pheloon.productionanalyzer.InventorySnapshot;
import xyz.pheloon.productionanalyzer.StorageIndex;
import xyz.pheloon.productionanalyzer.helpers.InventoryHelpers;
import xyz.pheloon.productionanalyzer.records.TrackedInventoryKey;

@Mixin(HopperBlockEntity.class)
public class HopperBlockEntityMixin {

    @Inject(method = "removeStack", at = @At("RETURN"), remap = false)
    private void inventoryWatcher$onRemoveStackAmount(int slot, int amount, CallbackInfoReturnable<ItemStack> cir) {
        Object self = (Object) this;
        if (!(self instanceof BlockEntity be)) return;
        if (!InventoryHelpers.isBlockEntityTrackable(be)) return;

        World world = be.getWorld();
        if (world == null || world.isClient()) return;

        onContainerContentsChanged(be);
    }

    @Inject(method = "removeStack", at = @At("RETURN"), remap = false)
    private void inventoryWatcher$onRemoveStack(int slot, int amount, CallbackInfoReturnable<ItemStack> cir) {
        Object self = (Object) this;
        if (!(self instanceof BlockEntity be)) return;
        if (!InventoryHelpers.isBlockEntityTrackable(be)) return;

        World world = be.getWorld();
        if (world == null || world.isClient()) return;

        onContainerContentsChanged(be);
    }

    @Inject(method = "setStack", at = @At("RETURN"), remap = false)
    private void inventoryWatcher$onSetStack(int slot, ItemStack stack, CallbackInfo ci) {
        Object self = (Object) this;
        if (!(self instanceof BlockEntity be)) return;
        if (!InventoryHelpers.isBlockEntityTrackable(be)) return;

        World world = be.getWorld();
        if (world == null || world.isClient()) return;

        onContainerContentsChanged(be);
    }

    @Unique
    private static void onContainerContentsChanged(BlockEntity be) {
        World world = be.getWorld();
        if (world == null || world.isClient()) return;
        TrackedInventoryKey key = new TrackedInventoryKey(
                world.getRegistryKey(),
                be.getPos()
        );
        if (!StorageIndex.isTrackedInventory(key)) return;
        InventorySnapshot snapshot = InventorySnapshot.fromInventory((Inventory) be);
        StorageIndex.registerOrUpdate(
                key,
                snapshot
        );
    }
}
