package packwin.winmod.client.model.block;

import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGeneric;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import org.jetbrains.annotations.NotNull;
import org.useless.dragonfly.models.block.StaticBlockModel;

public class BlockModelCoffeeCrop<T extends BlockLogic> extends BlockModelGeneric<T> {
	private final StaticBlockModel[] stages = new StaticBlockModel[8];

	public BlockModelCoffeeCrop(Block<T> block) {
		super(block, BlockModelDispatcher.loadDataModel("winmod:block/coffee_stage0"));
		for (int i = 0; i < stages.length; i++) {
			stages[i] = BlockModelDispatcher.loadDataModel("winmod:block/coffee_stage" + i).asModel();
		}
	}

	@Override
	public @NotNull StaticBlockModel getModelFromData(int data) {
		return stages[Math.min(data, stages.length - 1)];
	}
}
