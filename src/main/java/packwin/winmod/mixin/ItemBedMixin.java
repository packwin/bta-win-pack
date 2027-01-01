package packwin.winmod.mixin;

import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemBed;
import net.minecraft.core.item.ItemPlaceablePair;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemBed.class, remap = false)
public abstract class ItemBedMixin extends ItemPlaceablePair {

	protected ItemBedMixin(
		String name,
		String namespaceId,
		int id
	) {
		super(name, namespaceId, id, Blocks.BED, Blocks.BED);
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void winmod$enableSubtypes(
		String name,
		String namespaceId,
		int id,
		CallbackInfo ci
	) {
		this.setHasSubtypes(true);
	}

	@Inject(method = "getPlacement", at = @At("RETURN"))
	private void winmod$applyColour(
		ItemStack selfStack,
		World world,
		Player player,
		TilePosc blockPos,
		Side side,
		double xHit,
		double yHit,
		PlacementResult result,
		CallbackInfoReturnable<PlacementResult> cir
	) {
		PlacementResult placement = cir.getReturnValue();

		int colour = (selfStack.getMetadata() & 15) << 4;

		placement.dataA = (placement.dataA & ~0xF0) | colour;
		placement.dataB = (placement.dataB & ~0xF0) | colour;
	}
}
