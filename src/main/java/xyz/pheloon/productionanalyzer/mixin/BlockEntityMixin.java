package xyz.pheloon.productionanalyzer.mixin;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.pheloon.productionanalyzer.InventorySnapshot;
import xyz.pheloon.productionanalyzer.ProductionAnalyzer;
import xyz.pheloon.productionanalyzer.StorageIndex;
import xyz.pheloon.productionanalyzer.helpers.InventoryHelpers;
import xyz.pheloon.productionanalyzer.records.TrackedInventoryKey;

@Mixin(BlockEntity.class)
public abstract class BlockEntityMixin {

    @Unique
    private DefaultedList<ItemStack> inventoryWatcher$lastSnapshot;

    @Inject(method = "markDirty*", at = @At("HEAD"))
    private void inventoryWatcher$onMarkDirty(CallbackInfo ci) {
        BlockEntity be = (BlockEntity) (Object) this;
        if (!InventoryHelpers.isBlockEntityTrackable(be)) {
            return;
        }

        World world = be.getWorld();
        if (world == null || world.isClient()) return;

        if (!(be instanceof Inventory inv)) return;

        DefaultedList<ItemStack> current = DefaultedList.ofSize(inv.size(), ItemStack.EMPTY);
        for (int i = 0; i < inv.size(); i++) {
            current.set(i, inv.getStack(i).copy());
        }

        if (inventoryWatcher$lastSnapshot == null) {
            inventoryWatcher$lastSnapshot = copyInventory(current);
            return;
        }

        if (!inventoriesEqual(inventoryWatcher$lastSnapshot, current)) {
            onContainerContentsChanged(be);
            inventoryWatcher$lastSnapshot = copyInventory(current);
        }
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

    @Unique
    private static DefaultedList<ItemStack> copyInventory(DefaultedList<ItemStack> original) {
        DefaultedList<ItemStack> copy =
                DefaultedList.ofSize(original.size(), ItemStack.EMPTY);
        for (int i = 0; i < original.size(); i++) {
            copy.set(i, original.get(i).copy());
        }
        return copy;
    }

    @Unique
    private static boolean inventoriesEqual(
            DefaultedList<ItemStack> a,
            DefaultedList<ItemStack> b
    ) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            if (!ItemStack.areEqual(a.get(i), b.get(i))) {
                return false;
            }
        }
        return true;
    }
}
