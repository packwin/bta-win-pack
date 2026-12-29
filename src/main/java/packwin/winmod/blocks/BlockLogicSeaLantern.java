package packwin.winmod.blocks;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import packwin.winmod.WMBlocks;

public class BlockLogicSeaLantern extends BlockLogic {
	private static final int[][] SIDES = {
		{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
	};

	public BlockLogicSeaLantern(Block<?> block, Material material) {
		super(block, material);
	}

	@Override
	public void onPlacedByWorld(World world, TilePosc pos) {
		super.onPlacedByWorld(world, pos);
		updateLight(world, pos);
	}

	@Override
	public void onNeighborChanged(World world, TilePosc pos, Block<?> neighbor) {
		updateLight(world, pos);
	}

	private void updateLight(World world, TilePosc pos) {
		if (world.isClientSide) return;

		boolean wet = false;
		for (int[] s : SIDES) {
			TilePos side = new TilePos(pos.x() + s[0], pos.y() + s[1], pos.z() + s[2]);
			if (world.getBlockMaterial(side) == Materials.WATER) wet = true;
		}

		Block<?> wanted = wet ? WMBlocks.SEA_LANTERN_LIT : WMBlocks.SEA_LANTERN;
		if (block != wanted) world.setBlockTypeNotify(pos, wanted);
	}

	@Override
	public ItemStack[] getBreakResult(World world, EnumDropCause cause, int data, TileEntity tile) {
		return new ItemStack[]{new ItemStack(WMBlocks.SEA_LANTERN)}; // both drop the normal one
	}
}
