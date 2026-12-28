package packwin.winmod.blocks;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicRotatable;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;

public class BlockLogicPipe extends BlockLogicRotatable {
	public BlockLogicPipe(Block<?> block) {
		super(block, Materials.STONE);
	}

	@Override
	public void onPlacedByMob(World world, TilePosc pos, Side side, Mob mob, double x, double y) {
		onPlacedOnSide(world, pos, side, x, y);
	}

	@Override
	public void onPlacedOnSide(World world, TilePosc pos, Side side, double x, double y) {
		// Align pipe to face block that pipe is placed on
		world.setBlockDataNotify(pos, setDirection(0, side.opposite().direction()));
	}
}
