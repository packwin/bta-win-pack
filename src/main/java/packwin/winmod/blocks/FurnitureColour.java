package packwin.winmod.blocks;

import net.minecraft.core.util.helper.DyeColor;

public final class FurnitureColour {

	public static final int BED_COLOUR_MASK = 0xF0;
	public static final int SEAT_COLOUR_MASK = 0x0F;

	private FurnitureColour() {}

	public static int encode(DyeColor colour) {
		return colour.blockMeta ^ DyeColor.RED.blockMeta;
	}

	public static DyeColor decode(int metadata) {
		return DyeColor.colorFromBlockMeta(
			(metadata & 15) ^ DyeColor.RED.blockMeta
		);
	}

	public static int getBedItemMeta(int data) {
		return (data >> 4) & 15;
	}

	public static DyeColor getBedColour(int data) {
		return decode(getBedItemMeta(data));
	}

	public static int setBedColour(int data, DyeColor colour) {
		return (data & ~BED_COLOUR_MASK)
			| (encode(colour) << 4);
	}

	public static DyeColor getSeatColour(int data) {
		return decode(data & SEAT_COLOUR_MASK);
	}

	public static int setSeatColour(int data, DyeColor colour) {
		return (data & ~SEAT_COLOUR_MASK)
			| encode(colour);
	}
}
