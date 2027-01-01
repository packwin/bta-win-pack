package packwin.winmod.mixin;

import net.minecraft.core.block.BlockLogicSeat;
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
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import packwin.winmod.blocks.FurnitureColour;

@Mixin(value = BlockLogicSeat.class, remap = false)
public abstract class BlockLogicSeatMixin implements IPainted {

	@Override
	public @NotNull DyeColor fromMetadata(int meta) {
		return FurnitureColour.getSeatColour(meta);
	}

	@Override
	public int toMetadata(@NotNull DyeColor colour) {
		return FurnitureColour.encode(colour);
	}

	@Override
	public int stripColorFromMetadata(int meta) {
		return meta & ~FurnitureColour.SEAT_COLOUR_MASK;
	}

	@Override
	public void removeDye(
		@NotNull World world,
		@NotNull TilePosc tilePos
	) {
		this.setColor(world, tilePos, DyeColor.RED);
	}

	public int getPlacedData(
		@Nullable Player player,
		@NotNull ItemStack itemStack,
		@NotNull World world,
		@NotNull TilePosc tilePos,
		@NotNull Side side,
		double xHit,
		double yHit
	) {
		return itemStack.getMetadata() & 15;
	}

	@Inject(
		method = "getBreakResult",
		at = @At("HEAD"),
		cancellable = true
	)
	private void winmod$colouredSeatDrop(
		World world,
		EnumDropCause dropCause,
		int data,
		@Nullable TileEntity tileEntity,
		CallbackInfoReturnable<ItemStack[]> cir
	) {
		if (dropCause == EnumDropCause.IMPROPER_TOOL) {
			cir.setReturnValue(null);
			return;
		}

		cir.setReturnValue(new ItemStack[]{
			new ItemStack(Items.SEAT, 1, data & 15)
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
