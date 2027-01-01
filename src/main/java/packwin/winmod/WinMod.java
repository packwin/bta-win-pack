package packwin.winmod;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.net.command.CommandManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.data.DataLoader;
import packwin.winmod.commands.PingCommand;
import turniplabs.halplibe.HalpLibe;
import turniplabs.halplibe.event.defs.CommonEvents;
import turniplabs.halplibe.util.dependency.Key;
import turniplabs.halplibe.helper.RecipeBuilder;

public class WinMod implements ModInitializer {

	public static final String MOD_ID =
		HalpLibe.registerMod("winmod", true);

	public static final Logger LOGGER =
		LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		CommonEvents.BEFORE_GAME_START.listen(
			Key.of(MOD_ID), this::beforeGameStart
		);

		CommonEvents.AFTER_GAME_START.listen(
			Key.of(MOD_ID), this::afterGameStart
		);

		CommonEvents.AFTER_BLOCK_INIT.listen(
			Key.of(MOD_ID), WMItems::registerBucketStates
		);

		CommonEvents.RECIPES_NAMESPACE_INIT.listen(
			Key.of(MOD_ID),
			() -> RecipeBuilder.initNameSpace(MOD_ID)
		);

		CommonEvents.RECIPES_READY.listen(
			Key.of(MOD_ID), this::registerRecipes
		);

		CommandManager.registerServerCommand(PingCommand::register);

		LOGGER.info("WinMod initialized.");
	}

	public void beforeGameStart() {
		WMBlocks.register();
		WMItems.register();
	}

	public void afterGameStart() {
	}

	private void registerRecipes() {
		RecipeBuilder.ModifyWorkbench("minecraft")
			.removeRecipe("bed")
			.removeRecipe("seat");

		RecipeBuilder.addItemsToGroup(WinMod.MOD_ID, "corals",
			WMBlocks.CORAL_BLUE,
			WMBlocks.CORAL_PINK,
			WMBlocks.CORAL_PURPLE,
			WMBlocks.CORAL_RED,
			WMBlocks.CORAL_YELLOW
		);

		DataLoader.loadRecipesFromFile(
			"/assets/winmod/recipes/workbench.json"
		);

		DataLoader.loadRecipesFromFile(
			"/assets/winmod/recipes/furnace.json"
		);
	}
}
