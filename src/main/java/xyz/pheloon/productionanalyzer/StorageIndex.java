package xyz.pheloon.productionanalyzer;

import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.item.Item;
import xyz.pheloon.productionanalyzer.records.TrackedInventoryKey;

import java.util.HashMap;
import java.util.Map;

public final class StorageIndex {

    private static final Map<TrackedInventoryKey, InventorySnapshot> INVENTORIES = new HashMap<>();
    private static final Object2LongMap<Item> GLOBAL_TOTALS = new Object2LongOpenHashMap<>();

    public static void registerOrUpdate(
            TrackedInventoryKey key,
            InventorySnapshot newSnapshot
    ) {
        InventorySnapshot old = INVENTORIES.put(key, newSnapshot);

        if (old != null) {
            subtractSnapshot(old);
        }

        addSnapshot(newSnapshot);
    }

    public static void remove(TrackedInventoryKey key) {
        InventorySnapshot snapshot = INVENTORIES.remove(key);
        if (snapshot != null) {
            subtractSnapshot(snapshot);
        }
    }

    public static Object2LongMap<Item> getGlobalTotals() {
        return GLOBAL_TOTALS;
    }

    private static void addSnapshot(InventorySnapshot snap) {
        snap.counts().forEach((item, count) -> GLOBAL_TOTALS.merge(item, count, Long::sum));
    }

    private static void subtractSnapshot(InventorySnapshot snap) {
        snap.counts().forEach((item, count) ->
                GLOBAL_TOTALS.merge(item, -count, Long::sum)
        );
    }
    public static boolean isTrackedInventory(TrackedInventoryKey key) {
        return INVENTORIES.containsKey(key);
    }
}
