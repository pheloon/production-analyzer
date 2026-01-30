package xyz.pheloon.productionanalyzer;

import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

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
            }
        }

        return snapshot;
    }

    @Override
    public String toString() {
        return "InventorySnapshot{" + "counts=" + counts + '}';
    }
}
