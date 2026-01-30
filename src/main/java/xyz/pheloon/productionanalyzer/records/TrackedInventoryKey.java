package xyz.pheloon.productionanalyzer.records;

import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public record TrackedInventoryKey(
        RegistryKey<World> dimension,
        BlockPos pos
) {}
