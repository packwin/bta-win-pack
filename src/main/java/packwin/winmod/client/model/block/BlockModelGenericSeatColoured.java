package packwin.winmod.client.model.block;

import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGeneric;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.DyeColor;
import org.jetbrains.annotations.NotNull;
import org.useless.dragonfly.models.block.StaticBlockModel;
import packwin.winmod.blocks.FurnitureColour;

public class BlockModelGenericSeatColoured<T extends BlockLogic>
	extends BlockModelGeneric<T> {

	private final StaticBlockModel[] models =
		new StaticBlockModel[16];

	public BlockModelGenericSeatColoured(Block<T> block) {

		super(
			block,
			BlockModelDispatcher.loadDataModel(
				"minecraft:block/seat"
			)
		);

		for (DyeColor colour : DyeColor.values()) {

			int index = colour.blockMeta;

			if (colour == DyeColor.RED) {
				models[index] = this.staticModel;
				continue;
			}

			models[index] = BlockModelDispatcher
				.loadDataModel(
					"winmod:block/seat/" + colour.colorID
				)
				.asModel();
		}
	}

	@Override
	public @NotNull StaticBlockModel getModelFromData(int data) {
		return models[
			FurnitureColour.getSeatColour(data).blockMeta
			];
	}
}
