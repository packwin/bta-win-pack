package packwin.winmod.blocks;

import java.util.Random;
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
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import packwin.winmod.WMBlocks;

public class BlockLogicCoralStem extends BlockLogic {
	private static final int[][] SIDES = {
		{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, 1, 0}
	};

	public BlockLogicCoralStem(Block<?> block, Material material) {
		super(block, material);
		block.setTicking(true);
	}

	@Override
	public void updateTick(World world, @NotNull TilePosc pos, @NotNull Random rand, boolean isRandomTick) {
		if (world.isClientSide) return;

		int[] side = SIDES[rand.nextInt(SIDES.length)];
		TilePos target = new TilePos(pos.x() + side[0], pos.y() + side[1], pos.z() + side[2]);

		if (world.getBlockMaterial(target) != Materials.WATER || world.getBlockData(target) != 0) return;

		Block<?>[] corals = {
			WMBlocks.CORAL_BLUE,
			WMBlocks.CORAL_PINK,
			WMBlocks.CORAL_PURPLE,
			WMBlocks.CORAL_RED,
			WMBlocks.CORAL_YELLOW
		};

		world.setBlockTypeNotify(target, corals[rand.nextInt(corals.length)]);
	}

	@Override
	public ItemStack[] getBreakResult(
		@NotNull World world,
		@NotNull EnumDropCause dropCause,
		int data,
		@Nullable TileEntity tileEntity) {

		if (dropCause == EnumDropCause.PICK_BLOCK
			|| dropCause == EnumDropCause.SILK_TOUCH) {

			return new ItemStack[]{new ItemStack(this)};
		}

		return null;
	}
}
