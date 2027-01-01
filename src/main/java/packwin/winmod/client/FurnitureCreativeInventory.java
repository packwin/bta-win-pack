package packwin.winmod.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.util.helper.DyeColor;

import packwin.winmod.blocks.FurnitureColour;

import turniplabs.halplibe.helper.creativeInventory.CreativeInventoryPlacement;
import turniplabs.halplibe.helper.creativeInventory.CreativeInventoryRegistry;

public final class FurnitureCreativeInventory {

	private FurnitureCreativeInventory() {}

	public static void register() {

		CreativeInventoryRegistry.INSTANCE.register(
			Items.BED,
			new CreativeInventoryPlacement.After(() -> Items.BED)
				.setCustomSupplier(() -> getVariants(Items.BED))
		);

		CreativeInventoryRegistry.INSTANCE.register(
			Items.SEAT,
			new CreativeInventoryPlacement.After(() -> Items.SEAT)
				.setCustomSupplier(() -> getVariants(Items.SEAT))
		);
	}

	private static List<ItemStack> getVariants(Item item) {

		List<ItemStack> stacks = new ArrayList<>();

		for (DyeColor colour : DyeColor.blockOrderedColors()) {

			// The original red item is already in the inventory.
			if (colour == DyeColor.RED) {
				continue;
			}

			stacks.add(new ItemStack(
				item,
				1,
				FurnitureColour.encode(colour)
			));
		}

		return stacks;
	}
}
