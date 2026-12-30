package packwin.winmod.mixin;

import net.minecraft.core.WeightedRandomBag;
import net.minecraft.core.WeightedRandomLootObject;
import net.minecraft.core.item.ItemBucket;
import net.minecraft.core.item.Items;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import packwin.winmod.WMBlocks;
import packwin.winmod.WMItems;

import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.generate.feature.WorldFeatureDungeon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(value = WorldFeatureDungeon.class, remap = false)
public abstract class WorldFeatureDungeonLootMixin {
	@Shadow
	public WeightedRandomBag<WeightedRandomLootObject> chestLoot;

	@Inject(method = "<init>", at = @At("TAIL"))
	private void winmod$addLoot(CallbackInfo ci) {
		//chestLoot.addEntry(new WeightedRandomLootObject(new ItemStack(WMItems.COFFEE_BEANS), 1, 2), 50.0F);
		//chestLoot.addEntry(new WeightedRandomLootObject(ItemBucket.createItemStack(Items.BUCKET_IRON, WMItems.STATE_COFFEE, 1), 1, 1), 50.0f);
		chestLoot.addEntry(new WeightedRandomLootObject(new ItemStack((WMBlocks.SAPLING_APPLE)), 1, 2), 40.0f);
	}
}
