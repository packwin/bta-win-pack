package packwin.winmod.beacon;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

/** Mod settings, read once from config/winmod-beacon.properties. */
final class BeaconConfig {
	private static final Properties PROPS = new Properties();

	static {
		Path file = FabricLoader.getInstance().getConfigDir().resolve("winmod-beacon.properties");
		try {
			if (Files.notExists(file)) {
				Files.createDirectories(file.getParent());
				Files.write(file, List.of(
					"# Restart the game after editing",
					"# Mob-spawning prevention effect radius (1-256)",
					"radius = 24",
					"# Max beacon radius (after range upgrades)",
					"maxRadius = 96",
					"# How many solid blocks protection reaches downwards (0-256)",
					"penetrationDepth = 8",
					"# Preview horizontal radius in blocks (4-128)",
					"previewRange = 48",
					"# Blocks scanned below and above your feet (below: 0-128, above: 0-64)",
					"below = 48",
					"above = 16",
					"# Higher refreshes faster but costs more (1 or more), anything over 24 is probably overkill",
					"rowsPerTick=16"
				));
			}
			try (var reader = Files.newBufferedReader(file)) {
				PROPS.load(reader);
			}
		} catch (IOException e) {
			System.err.println("[winmod] Could not load config, using defaults: " + e);
		}
	}

	static final int RADIUS = read("radius", 24, 1, 256);
	static final int MAX_RADIUS = read("maxRadius", 64, RADIUS, 256);
	static final int PENETRATION_DEPTH = read("penetrationDepth", 8, 0, 256);
	static final int RANGE = read("previewRange", 48, 4, 128);
	static final int BELOW = read("below", 48, 0, 128);
	static final int ABOVE = read("above", 16, 0, 64);
	static final int ROWS_PER_TICK = read("rowsPerTick", 16, 1, RANGE * 2 + 1);

	private static int read(String key, int fallback, int min, int max) {
		int value = fallback;
		try {
			value = Integer.parseInt(PROPS.getProperty(key, "" + fallback).trim());
		} catch (NumberFormatException e) {
			System.err.println("[winmod] Invalid number for " + key + ", using " + fallback);
		}
		return Math.max(min, Math.min(max, value));
	}

	private BeaconConfig() {}
}
