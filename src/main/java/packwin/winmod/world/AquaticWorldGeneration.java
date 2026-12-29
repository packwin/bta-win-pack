package packwin.winmod.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import packwin.winmod.WMBlocks;
import packwin.winmod.blocks.BlockSeagrassHelper;
import packwin.winmod.seavent.TileEntitySeaVent;

public final class AquaticWorldGeneration {

	private AquaticWorldGeneration() {
	}

	private static final double REEF_BASE_CHANCE = 1.0 / 640.0;
	private static final double REEF_COLD_MULTIPLIER = 0.1;
	private static final double REEF_WARM_MULTIPLIER = 1.9;
	private static final int REEF_VENT_CHANCE = 3;
	private static final int REEF_MAX_VENTS = 4;
	private static final int REEF_EXTRA_VENT_CHANCE = 2;
	private static final int VENT_BASALT_RADIUS = 4;
	private static final int VENT_BASALT_MIN_BLOCKS = 25;
	private static final int VENT_BASALT_MAX_BLOCKS = 55;

	private static final int[][] BASALT_DIRECTIONS = {{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, 1, 0}, {0, -1, 0}};

	private static final int REEF_MIN_RADIUS = 7;
	private static final int REEF_MAX_RADIUS = 15;
	private static final double REEF_EXTENSION_CHANCE = 0.20;
	private static final int REEF_EXTENSION_DISTANCE = 12;
	private static final int REEF_EXTENSION_MAX_FORMATIONS = 8;
	private static final int REEF_MIN_FORMATIONS = 6;
	private static final int REEF_MAX_FORMATIONS = 36;
	private static final int CORAL_FORMATION_SPACING = 5;
	private static final int STANDALONE_STEM_SPACING = 2;
	private static final int STEM_FORMATION_SPACING = 4;

	private static final int REEF_MIN_STANDALONE_STEMS = 3;
	private static final int REEF_MAX_STANDALONE_STEMS = 8;
	private static final int BRANCH_LANTERN_CHANCE = 2;
	private static final int[][] HORIZONTAL_DIRECTIONS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

	private static final int OCEAN_MIN_DEPTH = 6;
	private static final int OCEAN_MIN_SAMPLES = 6;

	public enum WaterRegion {
		NONE, RIVER, OCEAN
	}

	public static void generateSeagrass(World world, Random random, int x, int z, int radius, int attempts) {
		for (int i = 0; i < attempts; i++) {

			int px = x + random.nextInt(radius * 2 + 1) - radius;
			int pz = z + random.nextInt(radius * 2 + 1) - radius;

			TilePos pos = findSurfaceWaterBed(world, px, pz);

			if (pos == null) continue;

			Block<?> block = world.getBlockType(pos);

			if (block != Blocks.FLUID_WATER_STILL && block != Blocks.FLUID_WATER_FLOWING) continue;

			if (world.getBlockData(pos) != 0) continue;

			if (!BlockSeagrassHelper.canStay(world, pos)) continue;

			world.setBlockTypeDataNotify(pos, WMBlocks.SEAGRASS, 0);
		}
	}

	public static boolean shouldGenerateReef(Random random, double temperature) {
		temperature = Math.max(0.0, Math.min(1.0, temperature));

		double multiplier = REEF_COLD_MULTIPLIER + temperature * (REEF_WARM_MULTIPLIER - REEF_COLD_MULTIPLIER);

		return random.nextDouble() < REEF_BASE_CHANCE * multiplier;
	}

	/**
	 * Called once per decorated chunk, using its world-coordinate centre.
	 */
	public static boolean generateReefForChunk(World world, Random random, int x, int z) {
		int centreX = (x >> 4) * 16 + 16;
		int centreZ = (z >> 4) * 16 + 16;
		if (getWaterRegion(world, centreX, centreZ) != WaterRegion.OCEAN) return false;

		double temperature = world.getBiomeProvider().getTemperatures(null, centreX, centreZ, 1, 1)[0];
		boolean newReef = shouldGenerateReef(random, temperature);
		if (!newReef && random.nextDouble() >= REEF_EXTENSION_CHANCE * Math.max(0.1, Math.min(1.0, temperature)))
			return false;

		List<TilePos> existing = findExistingStems(world, centreX, centreZ);
		if (!newReef && existing.isEmpty()) return false;
		return generateReefSection(world, random, centreX, centreZ, existing);
	}

	private static List<TilePos> findExistingStems(World world, int centreX, int centreZ) {
		List<TilePos> stems = new ArrayList<>();
		int sea = world.getWorldType().getOceanY();
		int minY = world.getWorldType().getMinY(world);
		for (int x = centreX - 16; x < centreX + 16; x++) {
			for (int z = centreZ - 16; z < centreZ + 16; z++) {
				TilePos pos = new TilePos(x, sea - 1, z);
				if (!pos.inBounds(world)) continue;
				while (pos.y > minY) {
					Block<?> block = world.getBlockType(pos);
					if (block == WMBlocks.CORAL_STEM) {
						stems.add(new TilePos(pos.x(), pos.y(), pos.z()));
						break;
					}
					if (!block.hasTag(BlockTags.IS_WATER) && !isCoral(block)) break;
					pos.y--;
				}
			}
		}
		return stems;
	}

	private static boolean isCoral(Block<?> block) {
		return block == WMBlocks.CORAL_BLUE || block == WMBlocks.CORAL_PINK || block == WMBlocks.CORAL_PURPLE || block == WMBlocks.CORAL_RED || block == WMBlocks.CORAL_YELLOW || block == WMBlocks.CORAL_STEM || block == WMBlocks.SEA_LANTERN || block == WMBlocks.SEA_LANTERN_LIT;
	}

	private static boolean generateReefSection(World world, Random random, int x, int z, List<TilePos> existing) {
		Block<?>[] corals = {WMBlocks.CORAL_BLUE, WMBlocks.CORAL_PINK, WMBlocks.CORAL_PURPLE, WMBlocks.CORAL_RED, WMBlocks.CORAL_YELLOW};
		boolean extension = !existing.isEmpty();
		int radius = REEF_MIN_RADIUS + random.nextInt(REEF_MAX_RADIUS - REEF_MIN_RADIUS + 1);
		double sizeFactor = (double) (radius * radius - REEF_MIN_RADIUS * REEF_MIN_RADIUS) / (REEF_MAX_RADIUS * REEF_MAX_RADIUS - REEF_MIN_RADIUS * REEF_MIN_RADIUS);
		int targetFormations = REEF_MIN_FORMATIONS + (int) Math.round(sizeFactor * (REEF_MAX_FORMATIONS - REEF_MIN_FORMATIONS));

		if (extension) targetFormations = 3 + random.nextInt(REEF_EXTENSION_MAX_FORMATIONS - 2);

		List<TilePos> formations = new ArrayList<>(existing);
		int generated = 0;
		for (int i = 0; i < targetFormations * 24 && generated < targetFormations; i++) {
			int px = x + random.nextInt(radius * 2 + 1) - radius;
			int pz = z + random.nextInt(radius * 2 + 1) - radius;
			TilePos pos = findSeabed(world, px, pz);
			if (pos == null || !isInsideReefArea(pos, x, z)) continue;
			if (extension && !hasNearbyPosition(pos, existing, REEF_EXTENSION_DISTANCE)) continue;
			if (hasNearbyPosition(pos, formations, CORAL_FORMATION_SPACING)) continue;
			Block<?> ground = world.getBlockType(new TilePos(px, pos.y() - 1, pz));
			if (ground != Blocks.SAND && ground != Blocks.DIRT) continue;
			if (generateCoralFormation(world, random, pos, corals[random.nextInt(corals.length)], x, z)) {
				generated++;
				formations.add(new TilePos(pos.x(), pos.y(), pos.z()));
			}
		}
		if (generated == 0) return false;

		generateStandaloneStems(world, random, x, z, radius, formations);
		if (!extension && random.nextInt(REEF_VENT_CHANCE) != 0) {
			for (int i = 0; i < REEF_MAX_VENTS; i++) {
				if (!generateSeaVent(world, random, x, z, radius)) break;
				// Chance of generating another vent.
				if (random.nextInt(REEF_EXTRA_VENT_CHANCE) != 0) break;
			}
		}
		return true;
	}

	private static boolean isInsideReefArea(TilePos pos, int centreX, int centreZ) {
		// Leave a one-block margin for immediate neighbour notifications.
		return pos.x() >= centreX - 15 && pos.x() < centreX + 15 && pos.z() >= centreZ - 15 && pos.z() < centreZ + 15;
	}

	private static void generateCoralBranch(World world, Random random, TilePos start, Block<?> coral, int centreX, int centreZ) {
		int[] direction = HORIZONTAL_DIRECTIONS[random.nextInt(HORIZONTAL_DIRECTIONS.length)];

		int length = 2 + random.nextInt(3);

		TilePos current = new TilePos(start.x(), start.y(), start.z());

		int placed = 0;

		for (int i = 0; i < length; i++) {

			TilePos next = new TilePos(current.x() + direction[0], current.y(), current.z() + direction[1]);

			if (!canPlaceCoral(world, next, centreX, centreZ)) break;

			if (!world.setBlockTypeDataNotify(next, coral, 0)) break;

			current = next;
			placed++;

			// 60% chance of curving upwards.
			if (random.nextInt(5) < 3) {

				TilePos above = new TilePos(current.x(), current.y() + 1, current.z());

				if (canPlaceCoral(world, above, centreX, centreZ) && world.setBlockTypeDataNotify(above, coral, 0)) {

					current = above;
					placed++;
				}
			}
		}

		// Replace the tip of a successful branch with a lantern.
		if (placed >= 2 && random.nextInt(BRANCH_LANTERN_CHANCE) == 0) {

			world.setBlockTypeDataNotify(current, WMBlocks.SEA_LANTERN, 0);
		}
	}

	private static boolean generateCoralFormation(World world, Random random, TilePos base, Block<?> coral, int centreX, int centreZ) {
		int height = 2 + random.nextInt(3);

		// Ensure the entire trunk can fit.
		for (int i = 0; i <= height; i++) {

			TilePos pos = new TilePos(base.x(), base.y() + i, base.z());

			if (!canPlaceCoral(world, pos, centreX, centreZ)) return false;
		}

		// Place the stem at the very bottom.
		if (!world.setBlockTypeDataNotify(base, WMBlocks.CORAL_STEM, 0)) {
			return false;
		}

		// Generate the complete trunk first.
		int actualHeight = 0;

		for (int i = 1; i <= height; i++) {

			TilePos pos = new TilePos(base.x(), base.y() + i, base.z());

			if (!world.setBlockTypeDataNotify(pos, coral, 0)) break;

			actualHeight++;
		}

		// Generate branches from the completed trunk.
		for (int i = 1; i <= actualHeight; i++) {

			TilePos pos = new TilePos(base.x(), base.y() + i, base.z());

			int branches = 1 + random.nextInt(2);

			for (int j = 0; j < branches; j++) {
				generateCoralBranch(world, random, pos, coral, centreX, centreZ);
			}
		}

		return true;
	}

	private static boolean canPlaceCoral(World world, TilePos pos, int centreX, int centreZ) {
		if (!pos.inBounds(world)) return false;

		if (!isInsideReefArea(pos, centreX, centreZ)) {
			return false;
		}

		Block<?> block = world.getBlockType(pos);

		return block == Blocks.FLUID_WATER_STILL || block == Blocks.FLUID_WATER_FLOWING;
	}

	private static void generateStandaloneStems(World world, Random random, int x, int z, int radius, List<TilePos> formations) {
		int target = REEF_MIN_STANDALONE_STEMS + random.nextInt(REEF_MAX_STANDALONE_STEMS - REEF_MIN_STANDALONE_STEMS + 1);

		List<TilePos> stems = new ArrayList<>();

		for (int i = 0; i < target * 16 && stems.size() < target; i++) {

			int px = x + random.nextInt(radius * 2 + 1) - radius;
			int pz = z + random.nextInt(radius * 2 + 1) - radius;

			TilePos pos = findSeabed(world, px, pz);

			if (pos == null) continue;

			if (!canPlaceCoral(world, pos, x, z)) continue;

			// Keep stems within the reef, but away from trunks.
			if (!hasNearbyPosition(pos, formations, REEF_EXTENSION_DISTANCE)) continue;

			// Keep away from the main coral formations.
			if (hasNearbyPosition(pos, formations, STEM_FORMATION_SPACING)) {
				continue;
			}

			// Keep standalone stems apart from each other.
			if (hasNearbyPosition(pos, stems, STANDALONE_STEM_SPACING)) {
				continue;
			}

			Block<?> ground = world.getBlockType(new TilePos(pos.x(), pos.y() - 1, pos.z()));

			if (ground != Blocks.SAND && ground != Blocks.DIRT) continue;

			if (world.setBlockTypeDataNotify(pos, WMBlocks.CORAL_STEM, 0)) {
				stems.add(new TilePos(pos.x(), pos.y(), pos.z()));
			}
		}
	}

	private static boolean hasNearbyPosition(TilePos pos, List<TilePos> positions, int distance) {
		for (TilePos other : positions) {

			int dx = pos.x() - other.x();
			int dz = pos.z() - other.z();

			if (dx * dx + dz * dz < distance * distance) return true;
		}

		return false;
	}

	private static TilePos findSurfaceWaterBed(World world, int x, int z) {
		int minY = world.getWorldType().getMinY(world);
		int maxY = world.getWorldType().getMaxY(world);

		int y = Math.max(minY, Math.min(world.getHeightValue(x, z), maxY - 1));

		TilePos pos = new TilePos(x, y, z);

		if (!pos.inBounds(world)) return null;

		// Find the first non-air block.
		while (pos.y > minY) {
			if (world.getBlockType(pos) != Blocks.AIR) break;

			pos.y--;
		}

		// The surface must be water.
		if (!world.getBlockType(pos).hasTag(BlockTags.IS_WATER)) return null;

		// Descend through the water.
		while (pos.y > minY + 1) {

			TilePos below = new TilePos(x, pos.y() - 1, z);

			if (!world.getBlockType(below).hasTag(BlockTags.IS_WATER)) break;

			pos.y--;
		}

		return pos;
	}

	private static TilePos findSeabed(World world, int x, int z) {
		int seaLevel = world.getWorldType().getOceanY();
		int minY = world.getWorldType().getMinY(world);

		TilePos pos = new TilePos(x, seaLevel - 1, z);

		if (!pos.inBounds(world)) return null;

		if (!world.getBlockType(pos).hasTag(BlockTags.IS_WATER)) return null;

		while (pos.y > minY + 1) {
			TilePos below = new TilePos(x, pos.y - 1, z);

			if (!world.getBlockType(below).hasTag(BlockTags.IS_WATER)) break;

			pos.y--;
		}

		return pos;
	}

	public static boolean generateSeaVent(World world, Random random, int x, int z, int radius) {
		for (int i = 0; i < 64; i++) {

			int px = x + random.nextInt(radius * 2 + 1) - radius;
			int pz = z + random.nextInt(radius * 2 + 1) - radius;

			int localX = px & 15;
			int localZ = pz & 15;

			if (localX < VENT_BASALT_RADIUS || localX > 15 - VENT_BASALT_RADIUS || localZ < VENT_BASALT_RADIUS || localZ > 15 - VENT_BASALT_RADIUS) {
				continue;
			}

			TilePos pos = findSeabed(world, px, pz);

			if (pos == null) continue;

			TilePos floor = new TilePos(pos.x(), pos.y() - 1, pos.z());

			Block<?> ground = world.getBlockType(floor);

			if (ground != Blocks.SAND && ground != Blocks.DIRT && ground != Blocks.GRAVEL && ground != Blocks.STONE)
				continue;

			if (getWaterHeight(world, floor) < 5) continue;

			// Generate the vent first.
			if (!world.setBlockTypeDataNotify(floor, WMBlocks.SEA_VENT, 0)) {
				continue;
			}

			// Surround the vent with a basalt deposit.
			generateBasaltDeposit(world, random, floor, floor.x(), floor.z());

			return true;
		}

		return false;
	}

	private static void generateBasaltDeposit(World world, Random random, TilePos centre, int centreX, int centreZ) {
		int target = VENT_BASALT_MIN_BLOCKS + random.nextInt(VENT_BASALT_MAX_BLOCKS - VENT_BASALT_MIN_BLOCKS + 1);

		List<TilePos> connected = new ArrayList<>();

		// Start growth from the vent itself.
		connected.add(new TilePos(centre.x(), centre.y(), centre.z()));

		int placed = 0;

		for (int i = 0; i < target * 40 && placed < target; i++) {

			TilePos origin = connected.get(random.nextInt(connected.size()));

			int[] direction = BASALT_DIRECTIONS[random.nextInt(BASALT_DIRECTIONS.length)];

			TilePos pos = new TilePos(origin.x() + direction[0], origin.y() + direction[1], origin.z() + direction[2]);

			if (!pos.inBounds(world)) continue;

			// Remain within the current chunk.
			if ((pos.x() >> 4) != (centreX >> 4) || (pos.z() >> 4) != (centreZ >> 4)) {
				continue;
			}

			int dx = pos.x() - centre.x();
			int dy = pos.y() - centre.y();
			int dz = pos.z() - centre.z();

			// Restrict the horizontal radius.
			if (dx * dx + dz * dz > VENT_BASALT_RADIUS * VENT_BASALT_RADIUS) {
				continue;
			}

			// Keep the deposit relatively flat.
			if (dy < -2 || dy > 1) continue;

			// Never obstruct the vent's bubble column.
			if (dx == 0 && dz == 0 && dy >= 0) continue;

			Block<?> existing = world.getBlockType(pos);

			if (existing == Blocks.BASALT) continue;

			boolean water = existing == Blocks.FLUID_WATER_STILL || existing == Blocks.FLUID_WATER_FLOWING;

			// Allow a small mound above the seabed.
			if (!water && !canReplaceWithBasalt(existing)) continue;

			if (world.setBlockTypeDataNotify(pos, Blocks.BASALT, 0)) {
				connected.add(pos);
				placed++;
			}
		}
	}

	private static boolean canReplaceWithBasalt(Block<?> block) {
		return block == Blocks.SAND || block == Blocks.DIRT || block == Blocks.GRAVEL || block == Blocks.STONE || block == Blocks.BASALT;
	}

	private static int getWaterHeight(World world, TilePos pos) {

		int height = 0;

		for (int i = 1; i <= TileEntitySeaVent.MAX_HEIGHT; i++) {

			TilePos above = new TilePos(pos.x(), pos.y() + i, pos.z());

			if (!above.inBounds(world)) break;

			if (!world.getBlockType(above).hasTag(BlockTags.IS_WATER)) break;

			height++;
		}

		return height;
	}

	public static WaterRegion getWaterRegion(World world, int x, int z) {
		int waterSamples = 0;
		int deepSamples = 0;

		for (int dx = -5; dx <= 5; dx += 5) {
			for (int dz = -5; dz <= 5; dz += 5) {

				TilePos seabed = findSeabed(world, x + dx, z + dz);

				if (seabed == null) continue;

				waterSamples++;

				int depth = world.getWorldType().getOceanY() - seabed.y();

				if (depth >= OCEAN_MIN_DEPTH) {
					deepSamples++;
				}
			}
		}

		if (deepSamples >= OCEAN_MIN_SAMPLES) {
			return WaterRegion.OCEAN;
		}

		if (waterSamples > 0) {
			return WaterRegion.RIVER;
		}

		return WaterRegion.NONE;
	}
}
