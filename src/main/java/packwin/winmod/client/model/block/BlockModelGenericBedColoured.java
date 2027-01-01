package packwin.winmod.client.model.block;

import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGenericBed;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.BlockLogicBed;
import net.minecraft.core.util.helper.DyeColor;
import org.jetbrains.annotations.NotNull;
import org.useless.dragonfly.models.block.StaticBlockModel;
import packwin.winmod.blocks.FurnitureColour;

public class BlockModelGenericBedColoured<T extends BlockLogic>
	extends BlockModelGenericBed<T> {

	private final StaticBlockModel[] heads =
		new StaticBlockModel[16];

	private final StaticBlockModel[] feet =
		new StaticBlockModel[16];

	public BlockModelGenericBedColoured(Block<T> block) {
		super(block);

		for (DyeColor colour : DyeColor.values()) {

			int index = colour.blockMeta;

			if (colour == DyeColor.RED) {
				heads[index] = this.head;
				feet[index] = this.staticModel;
				continue;
			}

			String path = "winmod:block/bed/"
				+ colour.colorID;

			heads[index] = BlockModelDispatcher
				.loadDataModel(path + "/head")
				.asModel();

			feet[index] = BlockModelDispatcher
				.loadDataModel(path + "/foot")
				.asModel();
		}
	}

	@Override
	public @NotNull StaticBlockModel getModelFromData(int data) {

		int index = FurnitureColour
			.getBedColour(data).blockMeta;

		return BlockLogicBed.IS_HEAD.bool(data)
			? heads[index]
			: feet[index];
	}
}
