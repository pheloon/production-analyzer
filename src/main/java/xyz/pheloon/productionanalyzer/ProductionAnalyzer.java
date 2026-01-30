package xyz.pheloon.productionanalyzer;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import xyz.pheloon.productionanalyzer.commands.CountItemsInTrackedInventoriesCommand;
import xyz.pheloon.productionanalyzer.events.TrackNewChestEvent;

public class ProductionAnalyzer implements ModInitializer {
	public static final String MOD_ID = "production-analyzer";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		UseBlockCallback.EVENT.register(TrackNewChestEvent::execute);
		CommandRegistrationCallback.EVENT.register((dispatcher, context, environment) -> {
			CountItemsInTrackedInventoriesCommand.register(dispatcher, context);
		});
		LOGGER.info("ProductionAnalyzer has been initialized!");
	}
}