package packwin.winmod.blocks;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;

public final class BlockSeagrassHelper {

	private BlockSeagrassHelper() {}

	public static boolean canPlaceAt(World world, TilePosc tilePos) {
		return world.getBlockType(tilePos) == Blocks.FLUID_WATER_STILL
			&& world.getBlockData(tilePos) == 0
			&& canStay(world, tilePos);
	}

	public static boolean canStay(World world, TilePosc tilePos) {
		Block<?> below = world.getBlockType(tilePos.down(new TilePos()));

		return below == Blocks.SAND
			|| below == Blocks.DIRT
			|| below == Blocks.DIRT_SCORCHED
			|| below == Blocks.MUD;
	}

	private static final ThreadLocal<Boolean> BUCKET_PICKUP =
		ThreadLocal.withInitial(() -> false);

	public static boolean isBucketPickup() {
		return BUCKET_PICKUP.get();
	}

	public static void setBucketPickup(boolean value) {
		if (value) {
			BUCKET_PICKUP.set(true);
		} else {
			BUCKET_PICKUP.remove();
		}
	}
}
