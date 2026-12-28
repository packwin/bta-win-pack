package packwin.winmod.blocks;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicSlabPainted;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;

public class BlockLogicSlabWool extends BlockLogicSlabPainted {
	public BlockLogicSlabWool(Block<?> block, Block<?> modelBlock) {
		super(block, modelBlock);
	}

    @Override
	public void removeDye(@NotNull World world, @NotNull TilePosc tilePos) {
		int meta = world.getBlockData(tilePos);
		world.setBlockTypeDataNotify(tilePos, Blocks.WOOL, meta & 15);
	}
}
