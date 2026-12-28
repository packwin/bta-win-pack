package packwin.winmod.mixin;

import com.mojang.nbt.tags.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.core.block.entity.TileEntityBasket$BasketEntry")
public interface TileEntityBasketEntryAccessor {

	@Accessor("id")
	int winmod$getId();

	@Accessor("metadata")
	int winmod$getMetadata();

	@Accessor("tag")
	CompoundTag winmod$getTag();
}
