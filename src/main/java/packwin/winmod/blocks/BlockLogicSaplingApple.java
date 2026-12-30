package packwin.winmod.blocks;

import java.util.Random;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.BlockLogicSaplingBase;
import net.minecraft.core.world.World;
import net.minecraft.core.world.generate.feature.WorldFeature;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import packwin.winmod.world.feature.WorldFeatureAppleTreeFancy;
import packwin.winmod.world.feature.WorldFeatureTreeApple;

public class BlockLogicSaplingApple extends BlockLogicSaplingBase {

	public BlockLogicSaplingApple(@NotNull Block<?> block) {
		super(block);
	}

	@Override
	public void growTree(@NotNull World world, @NotNull TilePosc tilePos, @NotNull Random random) {

		WorldFeature tree;

		if (random.nextInt(10) == 0) {

			tree = new WorldFeatureAppleTreeFancy(Blocks.LEAVES_OAK.id(), Blocks.LOG_OAK.id());

		} else {
			tree = new WorldFeatureTreeApple();
		}

		world.setBlockType(tilePos, Blocks.AIR);

		if (!tree.place(world, random, tilePos.x(), tilePos.y(), tilePos.z())) {

			world.setBlockType(tilePos, this.block);
		}
	}
}
