package packwin.winmod.client.model.item;

import net.minecraft.client.render.item.model.ItemModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.DyeColor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import packwin.winmod.blocks.FurnitureColour;

public class ItemModelFurnitureColoured
	extends ItemModelStandard {

	private final IconCoordinate[] icons =
		new IconCoordinate[16];

	public ItemModelFurnitureColoured(
		Item item,
		String furniture
	) {
		super(item);

		for (DyeColor colour : DyeColor.values()) {

			int index = colour.blockMeta;

			if (colour == DyeColor.RED) {
				icons[index] = this.icon;
				continue;
			}

			icons[index] = TextureRegistry.getTexture(
				"winmod:item/"
					+ furniture + "/"
					+ colour.colorID
			);
		}
	}

	@Override
	public @NotNull IconCoordinate getIcon(
		@Nullable Entity entity,
		@NotNull ItemStack itemStack
	) {
		DyeColor colour = FurnitureColour.decode(
			itemStack.getMetadata()
		);

		return icons[colour.blockMeta];
	}
}
