package packwin.winmod.beacon;

import java.util.*;

import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.Tag;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.ChunkPos;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicSlab;
import net.minecraft.core.block.BlockLogicStairs;
import packwin.winmod.WMBlocks;

/**
 * Every beacon position, per dimension. Saved with the world, so chunks need not be loaded.
 */
public final class BeaconStore {
	private static final String KEY = "Beacons";
	private static final Map<Integer, Map<Pos, Integer>> BEACONS = new HashMap<>();
	private static final Set<Integer> LOADED = new HashSet<>();
	private static Object owner;

	private record Pos(int x, int y, int z) {
	}

	public static void clear() {
		BEACONS.clear();
		LOADED.clear();
		owner = null;
	}

	public static void add(World world, int x, int y, int z) {
		get(world.dimension.id).putIfAbsent(new Pos(x, y, z), BeaconConfig.RADIUS);
	}

	public static void remove(World world, int x, int y, int z) {
		get(world.dimension.id).remove(new Pos(x, y, z));
	}

	/**
	 * Returns false if the beacon is already at maximum range.
	 */
	public static boolean upgrade(World world, int x, int y, int z) {
		Pos pos = new Pos(x, y, z);
		int radius = get(world.dimension.id).getOrDefault(pos, BeaconConfig.RADIUS);
		if (radius >= BeaconConfig.MAX_RADIUS) return false;
		get(world.dimension.id).put(pos, Math.min(radius + 2, BeaconConfig.MAX_RADIUS));
		return true;
	}

	public static boolean isProtected(World world, Entity entity) {
		int lowestBeacon = Integer.MAX_VALUE;

		Iterator<Map.Entry<Pos, Integer>> iterator =
			get(world.dimension.id).entrySet().iterator();

		while (iterator.hasNext()) {
			Map.Entry<Pos, Integer> entry = iterator.next();
			Pos p = entry.getKey();

			// Only validate beacons in loaded chunks.
			if (world.getChunkProvider().chunkExists(new ChunkPos(p.x >> 4, p.z >> 4))) {
				TilePos pos = new TilePos(p.x, p.y, p.z);

				// Remove ghost beacons.
				if (world.getBlockType(pos) != WMBlocks.BEACON) {
					iterator.remove();
					continue;
				}
			}

			int radius = entry.getValue();

			if (Math.abs(entity.y - p.y) > radius) continue;

			double dx = entity.x - (p.x + 0.5);
			double dz = entity.z - (p.z + 0.5);

			if (dx * dx + dz * dz > radius * radius) continue;

			lowestBeacon = Math.min(lowestBeacon, p.y);
		}

		if (lowestBeacon == Integer.MAX_VALUE) return false;

		int x = (int) Math.floor(entity.x);
		int z = (int) Math.floor(entity.z);

		int top = Math.min(surfaceY(world, x, z), lowestBeacon);

		int blocks = 0;

		for (int y = (int) Math.floor(entity.y); y < top; y++) {
			if (isSurface(world, x, y, z)
				&& ++blocks > BeaconConfig.PENETRATION_DEPTH) {
				return false;
			}
		}

		return true;
	}

	/**
	 * The Y just above the highest block that counts as surface.
	 */
	private static int surfaceY(World world, int x, int z) {
		int y = world.getHeightValue(x, z);
		while (y > 0 && !isSurface(world, x, y - 1, z)) y--;
		return y;
	}

	/**
	 * Full solid blocks, slabs and stairs count. Glass, leaves, water and plants don't.
	 */
	private static boolean isSurface(World world, int x, int y, int z) {
		TilePos pos = new TilePos(x, y, z);
		if (world.isBlockNormalCube(pos)) return true;
		Block<?> block = world.getBlockType(pos);
		Object logic = block.getLogic();
		return logic instanceof BlockLogicSlab || logic instanceof BlockLogicStairs;
	}

	public static void load(Object storage, int dimension, CompoundTag data) {
		if (owner != storage) { // a different world was opened
			BEACONS.clear();
			LOADED.clear();
			owner = storage;
		}
		if (!LOADED.add(dimension) || data == null) return;
		for (Tag<?> value : data.getCompound(KEY).getValues()) {
			if (value instanceof CompoundTag t) {
				int radius = t.getInteger("r");
				get(dimension).put(new Pos(t.getInteger("x"), t.getInteger("y"), t.getInteger("z")),
					radius > 0 ? radius : BeaconConfig.RADIUS);
			}
		}
	}

	public static void save(int dimension, CompoundTag data) {
		CompoundTag list = new CompoundTag();
		int i = 0;
		for (Pos p : get(dimension).keySet()) {
			CompoundTag t = new CompoundTag();
			t.putInt("x", p.x);
			t.putInt("y", p.y);
			t.putInt("z", p.z);
			t.putInt("r", get(dimension).get(p));
			list.putCompound(String.valueOf(i++), t);
		}
		data.putCompound(KEY, list);
	}

	private static Map<Pos, Integer> get(int dimension) {
		return BEACONS.computeIfAbsent(dimension, d -> new HashMap<>());
	}

	public static int getRadius(World world, int x, int y, int z) {
		return get(world.dimension.id).getOrDefault(new Pos(x, y, z), BeaconConfig.RADIUS);
	}

	public static void setRadius(World world, int x, int y, int z, int radius) {
		get(world.dimension.id).put(new Pos(x, y, z), Math.min(radius, BeaconConfig.MAX_RADIUS));
	}
}
