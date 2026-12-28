package packwin.winmod;

import net.fabricmc.api.ClientModInitializer;

import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGenericAxis;
import net.minecraft.client.render.block.model.BlockModelSlab;
import net.minecraft.client.render.block.model.BlockModelStairs;
import net.minecraft.client.render.block.model.generic.BlockModelGenericRotatable;
import net.minecraft.client.render.item.model.ItemModelStandard;
import net.minecraft.core.util.helper.Side;
import packwin.winmod.blocks.BlockModelCoffeeCrop;
import packwin.winmod.models.BlockModelPipe;
import turniplabs.halplibe.event.defs.ClientEvents;
import turniplabs.halplibe.util.dependency.Key;

public class WMClient implements ClientModInitializer{
	@Override
	public void onInitializeClient() {
		ClientEvents.BLOCK_MODEL_RELOAD.listen(Key.of(WinMod.MOD_ID), dispatcher -> {
			dispatcher.addDispatch(WMBlocks.thatch, new BlockModelGenericAxis<>(WMBlocks.thatch,
				BlockModelDispatcher.loadDataModel("winmod:block/thatch").asModel()));

			dispatcher.addDispatch(WMBlocks.thatchSlab, new BlockModelSlab<>(WMBlocks.thatchSlab)
				.setAllTextures("winmod:block/thatch_side")
				.setTex("winmod:block/thatch_end", Side.TOP, Side.BOTTOM));

			dispatcher.addDispatch(WMBlocks.thatchStairs, new BlockModelStairs<>(WMBlocks.thatchStairs)
				.setAllTextures("winmod:block/thatch_side")
				.setTex("winmod:block/thatch_end", Side.TOP, Side.BOTTOM));

			dispatcher.addDispatch(WMBlocks.coffeeCrop, new BlockModelCoffeeCrop<>(WMBlocks.coffeeCrop));

			dispatcher.addDispatch(WMBlocks.pipe, new BlockModelPipe<>(WMBlocks.pipe,
				BlockModelDispatcher.loadDataModel("winmod:block/pipe").asModel()));
		});
		ClientEvents.ITEM_MODEL_RELOAD.listen(Key.of(WinMod.MOD_ID), dispatcher -> {
			dispatcher.addDispatch(new ItemModelStandard(WMItems.COFFEE_BEANS)
				.setIcon("winmod:item/coffee_beans"));

			dispatcher.addDispatch(new ItemModelStandard(WMItems.COFFEE_ROASTED)
				.setIcon("winmod:item/coffee_roasted"));
		});

	}
}
