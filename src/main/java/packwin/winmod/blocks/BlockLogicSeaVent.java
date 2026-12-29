package packwin.winmod.blocks;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.material.Materials;

import packwin.winmod.seavent.TileEntitySeaVent;

public class BlockLogicSeaVent extends BlockLogic {

	public BlockLogicSeaVent(Block<?> block) {
		super(block, Materials.STONE);

		block.withEntity(TileEntitySeaVent::new);
	}
}
