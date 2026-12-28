package packwin.winmod;

import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemBucket;
import net.minecraft.core.item.ItemSeeds;
import net.minecraft.core.util.collection.NamespaceID;
import turniplabs.halplibe.helper.ItemBuilder;
import turniplabs.halplibe.helper.creativeInventory.CreativeInventoryCategory;
import turniplabs.halplibe.helper.creativeInventory.CreativeInventoryPlacement;

public class WMItems {
//	public static Item hay;
	public static Item COFFEE_BEANS;
	public static Item COFFEE_ROASTED;

	public static void register() {
//		int startingItemID = 25000;

		COFFEE_BEANS = new ItemBuilder(WinMod.MOD_ID)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
            .build(new ItemSeeds("coffee.beans", "winmod:item/coffee_beans", 25000, WMBlocks.CROPS_COFFEE));

		COFFEE_ROASTED = new ItemBuilder(WinMod.MOD_ID)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build(new Item("coffee.roasted", "winmod:item/coffee_roasted", 25001));
	}

	public static final NamespaceID STATE_COFFEE = new NamespaceID("winmod", "coffee");

	public static void registerBucketStates() {
		ItemBucket.registerState(STATE_COFFEE, new ItemBucket.BucketState("coffee", 8, 4));
	}
}
