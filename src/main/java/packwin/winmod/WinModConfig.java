package packwin.winmod;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Properties;

/** Feature switches, loaded once before any WinMod mixins are applied. */
public final class WinModConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("winmod/config");

	private static final Properties PROPS = readConfig();

	public static final boolean OCEAN_FEATURES = readBoolean("oceanFeatures");
	public static final boolean COFFEE_LOOT_SPAWNS = readBoolean("coffeeLootSpawns");
	public static final boolean BREEDING_BACKPORT = readBoolean("breedingBackport");

	private WinModConfig() {}

	/** Called from the mixin plugin, before Minecraft classes are loaded. */
	public static void load() {
		LOGGER.info("WinMod features: oceanFeatures={}, coffeeLootSpawns={}, breedingBackport={}",
			OCEAN_FEATURES, COFFEE_LOOT_SPAWNS, BREEDING_BACKPORT);
	}

	private static Properties readConfig() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve("winmod.properties");
		Properties properties = new Properties();

		try {
			Files.createDirectories(file.getParent());

			if (Files.notExists(file)) {
				Files.writeString(file, """
					# WinMod configuration
					# Restart Minecraft or the dedicated server after editing.
					# Keep breedingBackport identical on the server and all clients.

					# Generate coral reefs, sea vents and seagrass (including inland water).
					oceanFeatures = true

					# Add coffee-related loot to dungeons and coffee beans to labyrinths.
					coffeeLootSpawns = true

					# Enable breeding, baby animals, persistent animals and custom herd spawning.
					# When false, vanilla BTA spawning and despawning are restored.
					breedingBackport = false
					""", StandardOpenOption.CREATE_NEW);
			}

			try (var reader = Files.newBufferedReader(file)) {
				properties.load(reader);
			}
		} catch (IOException | IllegalArgumentException e) {
			LOGGER.warn("Could not load {}; using default settings.", file, e);
			properties.clear();
		}

		return properties;
	}

	private static boolean readBoolean(String key) {
		String value = PROPS.getProperty(key, "true").trim();

		if ("true".equalsIgnoreCase(value)) return true;
		if ("false".equalsIgnoreCase(value)) return false;

		LOGGER.warn("Invalid value for {}: '{}'. Expected true or false; using true.", key, value);
		return true;
	}
}
