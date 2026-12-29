package packwin.winmod.blocks;

import java.util.Random;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.BlockLogicFluidFlowing;
import net.minecraft.core.block.FluidWater;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;

public class BlockLogicSeagrassFlowing extends BlockLogicFluidFlowing {

	public BlockLogicSeagrassFlowing(Block<?> block, Block<?> blockStill) {
		super(block, Materials.WATER, new FluidWater(), blockStill);

		this.setBlockBounds(0.1f, 0.0f, 0.1f, 0.9f, 0.8f, 0.9f);
	}

	@Override
	public boolean canPlaceAt(
		@NotNull World world,
		@NotNull TilePosc tilePos
	) {
		return BlockSeagrassHelper.canPlaceAt(world, tilePos);
	}

	public boolean canStay(
		@NotNull World world,
		@NotNull TilePosc tilePos
	) {
		return BlockSeagrassHelper.canStay(world, tilePos);
	}

	@Override
	public void onNeighborChanged(
		@NotNull World world,
		@NotNull TilePosc tilePos,
		@NotNull Block<?> block
	) {
		if (!this.canStay(world, tilePos)) {
			this.restoreWater(world, tilePos);
			return;
		}

		super.onNeighborChanged(world, tilePos, block);
	}

	@Override
	public void updateTick(
		@NotNull World world,
		@NotNull TilePosc tilePos,
		@NotNull Random rand,
		boolean isRandomTick
	) {
		if (!this.canStay(world, tilePos)) {
			this.restoreWater(world, tilePos);
			return;
		}

		super.updateTick(world, tilePos, rand, isRandomTick);
	}

	private void restoreWater(World world, TilePosc tilePos) {
		world.setBlockTypeDataNotify(
			tilePos,
			Blocks.FLUID_WATER_FLOWING,
			world.getBlockData(tilePos)
		);
	}

	@Override
	public void onDestroyedByPlayer(
		@NotNull World world,
		@NotNull TilePosc tilePos,
		@NotNull Side side,
		int data,
		@NotNull Player player,
		@Nullable Item item
	) {
		super.onDestroyedByPlayer(world, tilePos, side, data, player, item);

		if (world.getBlockType(tilePos) == Blocks.AIR) {
			world.setBlockTypeDataNotify(
				tilePos,
				Blocks.FLUID_WATER_FLOWING,
				data
			);
		}
	}

	@Override
	public ItemStack[] getBreakResult(
		@NotNull World world,
		@NotNull EnumDropCause dropCause,
		int data,
		@Nullable TileEntity tileEntity
	) {
		if (dropCause == EnumDropCause.PICK_BLOCK
			|| dropCause == EnumDropCause.SILK_TOUCH) {
			return new ItemStack[]{new ItemStack(this.blockStill)};
		}

		return null;
	}

	@Override
	public boolean canCollideCheck(
		int data,
		boolean shouldCollideWithFluids
	) {
		return true;
	}

	@Override
	public boolean isCollidable() {
		return true;
	}

	@Override
	public @NotNull AABBdc getSelectionAABB(
		@NotNull WorldSource source,
		@NotNull TilePosc tilePos
	) {
		return this.getBounds().translate(
			tilePos.x(),
			tilePos.y(),
			tilePos.z(),
			new AABBd()
		);
	}

	@Override
	public void onRemoved(
		@NotNull World world,
		@NotNull TilePosc tilePos,
		int data
	) {
		super.onRemoved(world, tilePos, data);

		if (!BlockSeagrassHelper.isBucketPickup()
			&& world.getBlockType(tilePos) == Blocks.AIR) {

			world.setBlockTypeDataNotify(
				tilePos,
				Blocks.FLUID_WATER_FLOWING,
				data
			);
		}
	}
}
