package packwin.winmod.mixin;

import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import packwin.winmod.blocks.FurnitureColour;

@Mixin(value = Item.class, remap = false)
public abstract class ItemFurnitureMixin {

	@Inject(
		method = "getLanguageKey",
		at = @At("RETURN"),
		cancellable = true
	)
	private void winmod$furnitureLanguageKey(
		ItemStack selfStack,
		CallbackInfoReturnable<String> cir
	) {
		Item item = (Item) (Object) this;

		if (item != Items.BED && item != Items.SEAT) {
			return;
		}

		String colour = FurnitureColour.decode(
			selfStack.getMetadata()
		).colorID;

		cir.setReturnValue(
			cir.getReturnValue() + "." + colour
		);
	}
}
