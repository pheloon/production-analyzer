package xyz.pheloon.productionanalyzer;

import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class InventorySnapshot {
    private final Object2LongMap<Item> counts = new Object2LongOpenHashMap<>();

    public void add(Item item, long amount) {
        counts.merge(item, amount, Long::sum);
    }

    public Object2LongMap<Item> counts() {
        return counts;
    }

    public static InventorySnapshot fromInventory(Inventory inv) {
        InventorySnapshot snapshot = new InventorySnapshot();

        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty()) {
                snapshot.add(stack.getItem(), stack.getCount());
                if (stack.getItem() == Items.SHULKER_BOX) {
                    ContainerComponent containerContents = stack.get(DataComponentTypes.CONTAINER);
                    if (containerContents != null) {
                        Iterable<ItemStack> itemStacks = containerContents.iterateNonEmpty();
                        for (ItemStack innerStack : itemStacks) {
                            snapshot.add(innerStack.getItem(), innerStack.getCount());
                        }
                    }
                }
            }
        }

        return snapshot;
    }

    @Override
    public String toString() {
        return "InventorySnapshot{" + "counts=" + counts + '}';
    }
}
