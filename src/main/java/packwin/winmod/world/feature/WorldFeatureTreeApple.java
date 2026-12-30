package packwin.winmod.world.feature;

import java.util.Random;

import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.World;
import net.minecraft.core.world.generate.feature.tree.WorldFeatureTree;

import packwin.winmod.WMBlocks;

public class WorldFeatureTreeApple extends WorldFeatureTree {

	public WorldFeatureTreeApple() {
		super(
			Blocks.LEAVES_OAK.id(),
			Blocks.LOG_OAK.id(),
			4
		);
	}

	@Override
	public void placeLeaves(
		World world, int x, int y, int z, Random rand) {

		boolean exposedBelow =
			world.getBlockId(x, y - 1, z) == 0;

		if (exposedBelow && rand.nextInt(5) == 0) {
			world.setBlockAndMetadataWithNotify(
				x, y, z,
				WMBlocks.LEAVES_APPLE_FLOWERING.id(),
				0
			);
		} else {
			world.setBlockWithNotify(
				x, y, z,
				Blocks.LEAVES_OAK.id()
			);
		}
	}

	@Override
	public boolean isLeaf(int id) {
		return id == WMBlocks.LEAVES_APPLE_FLOWERING.id()
			|| id == Blocks.LEAVES_OAK.id();
	}
}
