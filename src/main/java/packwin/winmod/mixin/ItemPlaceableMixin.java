package packwin.winmod.mixin;

import net.minecraft.core.block.Block;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemPlaceable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ItemPlaceable.class, remap = false)
public abstract class ItemPlaceableMixin extends Item {

	protected ItemPlaceableMixin(
		String name,
		String namespaceId,
		int id
	) {
		super(name, namespaceId, id);
	}

	@Inject(
		method = "<init>(Ljava/lang/String;Ljava/lang/String;ILnet/minecraft/core/block/Block;)V",
		at = @At("RETURN")
	)
	private void winmod$enableSeatSubtypes(
		String name,
		String namespaceId,
		int id,
		Block<?> block,
		CallbackInfo ci
	) {
		if ("minecraft:item/seat".equals(namespaceId)) {
			this.setHasSubtypes(true);
		}
	}
}
