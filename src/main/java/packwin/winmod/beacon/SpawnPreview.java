package packwin.winmod.beacon;

import net.minecraft.client.Minecraft;
import net.minecraft.client.input.InputDevice;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.core.entity.monster.MobCreeper;
import net.minecraft.core.world.World;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.monster.MobSpider;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.block.BlockLogicLayerSnow;
import net.minecraft.core.world.pos.TilePos;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Client-side scan data for the beacon spawn preview. */
public final class SpawnPreview {
	public static final KeyBinding KEY = new KeyBinding("key.winmod.preview")
		.setDefault(InputDevice.keyboard, 23); // I

	private static final int RANGE = BeaconConfig.RANGE;
	private static final int BELOW = BeaconConfig.BELOW;
	private static final int ABOVE = BeaconConfig.ABOVE;
	private static final int WIDTH = RANGE * 2 + 1;

	private static final int ROWS_PER_TICK = BeaconConfig.ROWS_PER_TICK;

	/** One list per X row, slotted by world X so rows stay valid as the player moves. */
	@SuppressWarnings("unchecked")
	private static final List<Marker>[] ROWS = new List[WIDTH];

	private static boolean enabled;
	private static boolean wasDown;
	private static int nextRow;
	private static World world;
	private static MobCreeper probe;
	private static MobSpider spiderProbe;

	/**
	 * y is the mob's feet position. The overlay is drawn just above the top face
	 * of the supporting block, which is at that same Y coordinate.
	 */
	enum MarkerType {
		PROTECTED,
		SPAWNABLE_NOW,
		NOT_SPAWNABLE_NOW
	}

	record Marker(int x, int y, int z, double lift, MarkerType type) {}

	private SpawnPreview() {}

	public static void tick(Minecraft mc) {
		boolean down = KEY.isPressed();
		if (down && !wasDown && mc.currentScreen == null) {
			enabled = !enabled;
			clear();
		}
		wasDown = down;

		if (mc.currentWorld == null) {
			world = null;
			probe = null;
			spiderProbe = null;
			clear();
			return;
		}
		if (!enabled || mc.thePlayer == null) return;

		if (world != mc.currentWorld) {
			world = mc.currentWorld;
			probe = new MobCreeper(world);
			spiderProbe = new MobSpider(world);
			clear();
		}

		int centerX = (int) Math.floor(mc.thePlayer.x);
		int centerY = (int) Math.floor(mc.thePlayer.y);
		int centerZ = (int) Math.floor(mc.thePlayer.z);

		int minX = centerX - RANGE;
		for (int i = 0; i < ROWS_PER_TICK; i++) {
			// The X coordinate in the current range that belongs to this slot
			int x = minX + Math.floorMod(nextRow - minX, WIDTH);
			ROWS[nextRow] = scanRow(x, centerY, centerZ);
			nextRow = (nextRow + 1) % WIDTH;
		}
	}

	private static List<Marker> scanRow(int x, int playerY, int playerZ) {
		List<Marker> found = new ArrayList<>();

		for (int z = playerZ - RANGE; z <= playerZ + RANGE; z++) {
			for (int y = playerY - BELOW; y <= playerY + ABOVE; y++) {
				// Do not use canSpawnHere() to discover positions: that method
				// includes the current light test, which hides valid positions in daylight.
				if (!hasPhysicalSpawnSpace(x, y, z)) continue;
				double lift = snowHeight(x, y, z);
				probe.setPos(x + 0.5, y, z + 0.5);
				if (BeaconStore.isProtected(world, probe)) {
					found.add(new Marker(x, y, z, lift, MarkerType.PROTECTED));
				} else if (canSpawnUnderCurrentConditions(x, y, z)) {
					found.add(new Marker(x, y, z, lift, MarkerType.SPAWNABLE_NOW));
				} else {
					found.add(new Marker(x, y, z, lift, MarkerType.NOT_SPAWNABLE_NOW));
				}
			}
		}

		return found;
	}

	/**
	 * Checks the stable, geometry-based part of a normal hostile-mob spawn
	 * location. A normal solid block supports the mob, and two air blocks give
	 * a 1.8-block-tall creeper room to stand.
	 * This deliberately does not inspect sky light or block light.
	 */
	private static boolean hasPhysicalSpawnSpace(int x, int y, int z) {
		if (!suffocates(x, y - 1, z) || suffocates(x, y, z)
			|| world.getBlockMaterial(new TilePos(x, y, z)).isLiquid()) return false;
		if (Blocks.hasTag(world.getBlockType(new TilePos(x, y, z)).id(), BlockTags.PREVENT_MOB_SPAWNS)) return false;
		return fits(probe, x, y, z) || fits(spiderProbe, x, y, z);

	}

	/** The hitbox part of Mob.canSpawnHere(), without the light tests. */
	private static boolean fits(Mob mob, int x, int y, int z) {
		mob.setPos(x + 0.5, y, z + 0.5);
		return world.getCubes(mob, mob.bb).isEmpty() && !world.getIsAnyLiquid(mob.bb);
	}


	private static boolean suffocates(int x, int y, int z) {
		return world.shouldBlockSuffocateEntities(new TilePos(x, y, z), Entity.class);
	}

	/** How far to raise the marker so it sits on top of snow. */
	private static double snowHeight(int x, int y, int z) {
		TilePos pos = new TilePos(x, y, z);
		if (world.isAirBlock(pos)) return 0;
		if (!(world.getBlockType(pos).getLogic() instanceof BlockLogicLayerSnow)) return 0;
		return ((world.getBlockData(pos) & 7) + 1) * 0.125;
	}

	/** Uses the game's own full spawn test only to choose the current-light colour. */
	private static boolean canSpawnUnderCurrentConditions(int x, int y, int z) {
		probe.setPos(x + 0.5, y, z + 0.5);
		spiderProbe.setPos(x + 0.5, y, z + 0.5);
		// The game's light check can be random; retry to avoid false "not now" results.
		for (int i = 0; i < 8; i++) {
			if (probe.canSpawnHere() || spiderProbe.canSpawnHere()) return true;
		}
		return false;
	}

	static boolean isEnabled() {
		return enabled && world != null;
	}

	static List<Marker>[] getRows() {
		return ROWS;
	}

	private static void clear() {
		Arrays.fill(ROWS, null);
	}
}
