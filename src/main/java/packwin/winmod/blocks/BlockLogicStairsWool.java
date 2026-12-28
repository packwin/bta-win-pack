package packwin.winmod.blocks;

import net.minecraft.core.block.*;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;

public class BlockLogicStairsWool extends BlockLogicStairsPainted {
	public BlockLogicStairsWool(Block<?> block, Block<?> modelBlock) {
		super(block, modelBlock);
	}

    @Override
	public void removeDye(@NotNull World world, @NotNull TilePosc tilePos) {
		int meta = world.getBlockData(tilePos);
		world.setBlockTypeDataNotify(tilePos, Blocks.WOOL, meta & 15);
	}
}
