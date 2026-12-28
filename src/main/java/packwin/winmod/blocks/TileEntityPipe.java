package packwin.winmod.blocks;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.BlockLogicChest;
import net.minecraft.core.block.BlockLogicRotatable;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.entity.TileEntityBasket;
import net.minecraft.core.block.entity.TileEntityChest;
import net.minecraft.core.block.entity.TileEntityFurnace;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.util.helper.Direction;
import net.minecraft.core.world.pos.TilePos;

public class TileEntityPipe extends TileEntity {
	private int timer;

	@Override
	public void tick() {
		if (worldObj == null || worldObj.isClientSide || ++timer < 8) return;
		timer = 0;

		Direction out = BlockLogicRotatable.getDirectionFromMeta(worldObj.getBlockData(tilePos));
		TileEntity from = worldObj.getTileEntity(tilePos.add(out.side().opposite().direction(), new TilePos()));

		TilePos targetPos = tilePos.add(out, new TilePos());
		TileEntity to = worldObj.getTileEntity(targetPos);

		Container target = null;

		if (to instanceof TileEntityChest) {
			target = BlockLogicChest.getInventory(worldObj, targetPos);
		} else if (to instanceof Container container) {
			target = container;
		}

		if (!(from instanceof Container source) ||
			target == null ||
			to instanceof TileEntityBasket) return;

		for (int i = 0; i < source.getContainerSize(); i++) {
			if (from instanceof TileEntityFurnace && i != 2) continue;

			ItemStack stack = source.getItem(i);
			if (stack == null || stack.stackSize <= 0) continue;

			ItemStack one = stack.copy();
			one.stackSize = 1;

			boolean moved = insert(target, one, out);

			if (moved) {
				stack.stackSize--;
				source.setItem(i, stack.stackSize == 0 ? null : stack);

				from.setChanged();
				to.setChanged();
				return;
			}
		}

	}

	private boolean insert(Container target, ItemStack one, Direction out) {
		int first = 0;
		int end = target.getContainerSize();
		if (target instanceof TileEntityFurnace) {
			// ADD COMMENT HERE
			first = out == Direction.DOWN ? 0 : 1;
			end = first + 1;
		}

		for (int i = first; i < end; i++) {
			ItemStack there = target.getItem(i);
			if (there != null && there.canStackWith(one) && there.stackSize < there.getMaxStackSize()) {
				there.stackSize++;
				target.setItem(i, there);
				return true;
			}
		}

		for (int i = first; i < end; i++) {
			if (target.getItem(i) == null) {
				target.setItem(i, one);
				return true;
			}
		}

		return false;
	}

	@Override
	public void readAdditionalData(CompoundTag tag) {}

	@Override
	public void writeAdditionalData(CompoundTag tag) {}

}
