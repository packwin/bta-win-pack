package packwin.winmod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemBucket;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.sound.SoundCategory;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import packwin.winmod.ICoffeeDrinker;
import packwin.winmod.WMBlocks;
import packwin.winmod.WMItems;
import packwin.winmod.blocks.BlockSeagrassHelper;

@Mixin(value = ItemBucket.class, remap = false)
public abstract class ItemBucketMixin {
	@Inject(method = "handleEdibleConsumption", at = @At("HEAD"), cancellable = true)
	private void winmod$drinkCoffee(ItemStack itemStack, World world, Player player, CallbackInfoReturnable<ItemStack> cir) {
		if (!WMItems.STATE_COFFEE.equals(ItemBucket.getState(itemStack))) return;

		player.eatFood(itemStack);
		world.playSoundAtEntity(player, player, "random.bite", 0.5f, 1.1f);
		((ICoffeeDrinker) player).winmod$startCoffeeBuff(20 * 150);
		cir.setReturnValue(((ItemBucket) (Object) this).getContainerItemStack(itemStack));
	}

	@WrapOperation(
		method = {
			"tryPickupFluid",
			"onUseByActivator"
		},
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/core/world/World;setBlockTypeNotify(Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/block/Block;)Z"
		)
	)
	private boolean winmod$pickupSeagrassWater(
		World world,
		TilePosc tilePos,
		Block<?> replacement,
		Operation<Boolean> original
	) {
		Block<?> existing = world.getBlockType(tilePos);

		if (replacement == Blocks.AIR
			&& (existing == WMBlocks.SEAGRASS
			|| existing == WMBlocks.SEAGRASS_FLOWING)) {

			boolean previous = BlockSeagrassHelper.isBucketPickup();
			BlockSeagrassHelper.setBucketPickup(true);

			try {
				boolean removed = original.call(world, tilePos, replacement);

				if (removed && !world.isClientSide) {
					world.playSoundEffect(
						null,
						SoundCategory.WORLD_SOUNDS,
						tilePos.x() + 0.5,
						tilePos.y() + 0.5,
						tilePos.z() + 0.5,
						"step.grass",
						1.0F,
						0.8F
					);
				}

				return removed;
			} finally {
				BlockSeagrassHelper.setBucketPickup(previous);
			}
		}

		return original.call(world, tilePos, replacement);
	}
}
