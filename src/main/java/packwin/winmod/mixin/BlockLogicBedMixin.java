package packwin.winmod.mixin;

import net.minecraft.core.block.BlockLogicBed;
import net.minecraft.core.block.IPainted;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.ItemPaintBrush;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.util.helper.DyeColor;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import packwin.winmod.blocks.FurnitureColour;

@Mixin(value = BlockLogicBed.class, remap = false)
public abstract class BlockLogicBedMixin implements IPainted {

	@Override
	public @NotNull DyeColor fromMetadata(int meta) {
		return FurnitureColour.getBedColour(meta);
	}

	@Override
	public int toMetadata(@NotNull DyeColor colour) {
		return FurnitureColour.encode(colour) << 4;
	}

	@Override
	public int stripColorFromMetadata(int meta) {
		return meta & ~FurnitureColour.BED_COLOUR_MASK;
	}

	@Override
	public void setColor(
		@NotNull World world,
		@NotNull TilePosc tilePos,
		@NotNull DyeColor colour
	) {
		int data = world.getBlockData(tilePos);

		TilePos otherHalf = BlockLogicBed.otherHalf(
			world, tilePos, data
		);

		world.setBlockDataNotify(
			tilePos,
			FurnitureColour.setBedColour(data, colour)
		);

		if (otherHalf != null) {
			int otherData = world.getBlockData(otherHalf);

			world.setBlockDataNotify(
				otherHalf,
				FurnitureColour.setBedColour(otherData, colour)
			);
		}
	}

	@Override
	public void removeDye(
		@NotNull World world,
		@NotNull TilePosc tilePos
	) {
		this.setColor(world, tilePos, DyeColor.RED);
	}

	@Inject(
		method = "getBreakResult",
		at = @At("HEAD"),
		cancellable = true
	)
	private void winmod$colouredBedDrop(
		World world,
		EnumDropCause dropCause,
		int data,
		@Nullable TileEntity tileEntity,
		CallbackInfoReturnable<ItemStack[]> cir
	) {
		cir.setReturnValue(new ItemStack[]{
			new ItemStack(
				Items.BED,
				1,
				FurnitureColour.getBedItemMeta(data)
			)
		});
	}

	@Inject(
		method = "onInteracted",
		at = @At("HEAD"),
		cancellable = true
	)
	private void winmod$allowPainting(
		World world,
		TilePosc tilePos,
		Player player,
		Side side,
		double xHit,
		double yHit,
		CallbackInfoReturnable<Boolean> cir
	) {
		ItemStack held = player.inventory.getCurrentItem();

		if (held != null && held.getItem() instanceof ItemPaintBrush) {
			cir.setReturnValue(false);
		}
	}
}
