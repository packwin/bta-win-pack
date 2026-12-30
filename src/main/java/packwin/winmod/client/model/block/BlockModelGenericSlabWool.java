package packwin.winmod.client.model.block;

import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGeneric;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.DyeColor;
import org.jetbrains.annotations.NotNull;
import org.useless.dragonfly.models.block.StaticBlockModel;

public class BlockModelGenericSlabWool<T extends BlockLogic> extends BlockModelGeneric<T> {

	public final StaticBlockModel[] upper = new StaticBlockModel[16];
	public final StaticBlockModel[] lower = new StaticBlockModel[16];
	public final StaticBlockModel[] full = new StaticBlockModel[16];

	public BlockModelGenericSlabWool(@NotNull Block<T> block) {
		super(block, BlockModelDispatcher.loadDataModel(
			"winmod:block/slab/wool/white/lower"
		));

		for (DyeColor color : DyeColor.blockOrderedColors()) {
			String path = "winmod:block/slab/wool/" + color.colorID + "/";

			this.upper[color.blockMeta] =
				BlockModelDispatcher.loadDataModel(path + "upper").asModel();

			this.lower[color.blockMeta] =
				BlockModelDispatcher.loadDataModel(path + "lower").asModel();

			this.full[color.blockMeta] =
				BlockModelDispatcher.loadDataModel(path + "full").asModel();
		}
	}

	@Override
	public @NotNull StaticBlockModel getModelFromData(int data) {
		int color = (data >> 4) & 15;

		return switch (data & 3) {
			case 1 -> this.full[color];
			case 2 -> this.upper[color];
			default -> this.lower[color];
		};
	}
}
