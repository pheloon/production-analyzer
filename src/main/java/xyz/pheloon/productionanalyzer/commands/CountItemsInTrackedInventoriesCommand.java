package xyz.pheloon.productionanalyzer.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.ItemStackArgumentType;
import net.minecraft.item.Item;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import xyz.pheloon.productionanalyzer.ProductionAnalyzer;
import xyz.pheloon.productionanalyzer.StorageIndex;

public class CountItemsInTrackedInventoriesCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess context) {
        dispatcher.register(CommandManager.literal("countItems")
                        .then(CommandManager.argument("item", ItemStackArgumentType.itemStack(context))
                                .executes(CountItemsInTrackedInventoriesCommand::executes))
        );
    }

    public static int executes(CommandContext<ServerCommandSource> context) {
        var itemArg = ItemStackArgumentType.getItemStackArgument(context, "item");
        var item = itemArg.getItem();

        Object2LongMap<Item> totals = StorageIndex.getGlobalTotals();
        long count = totals.getOrDefault(item, 0L);
        context.getSource().sendFeedback(() ->
                        net.minecraft.text.Text.literal(
                                "Total count of item '" + item.getName().getString() +
                                        "' in tracked inventories: " + count + "."
                        ),
                false
        );

        return Command.SINGLE_SUCCESS;
    }
}
