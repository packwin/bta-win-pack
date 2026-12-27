package packwin.winmod.mixin;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemBucket;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import packwin.winmod.CoffeeDrinker;
import packwin.winmod.WMItems;

@Mixin(value = ItemBucket.class, remap = false)
public abstract class ItemBucketMixin {
	@Inject(method = "handleEdibleConsumption", at = @At("HEAD"), cancellable = true)
	private void winmod$drinkCoffee(ItemStack itemStack, World world, Player player, CallbackInfoReturnable<ItemStack> cir) {
		if (!WMItems.STATE_COFFEE.equals(ItemBucket.getState(itemStack))) return;

		player.eatFood(itemStack);
		world.playSoundAtEntity(player, player, "random.bite", 0.5f, 1.1f);
		((CoffeeDrinker) player).winmod$startCoffeeBuff(20 * 300);
		cir.setReturnValue(((ItemBucket) (Object) this).getContainerItemStack(itemStack));
	}
}
