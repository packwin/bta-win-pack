package packwin.winmod;

import net.fabricmc.api.ClientModInitializer;

import net.minecraft.client.gui.options.components.KeyBindingComponent;
import net.minecraft.client.gui.options.components.OptionsCategory;
import net.minecraft.client.gui.options.data.OptionsPages;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.block.model.generic.BlockModelGenericAxis;
import net.minecraft.client.render.block.model.BlockModelSlab;
import net.minecraft.client.render.block.model.BlockModelStairs;
import net.minecraft.client.render.item.model.ItemModelStandard;
import net.minecraft.client.render.particle.Particle;
import net.minecraft.client.render.particle.ParticleEntry;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import packwin.winmod.particles.ParticleBeaconSplash;
import turniplabs.halplibe.event.defs.ClientEvents;
import turniplabs.halplibe.helper.ParticleHelper;
import turniplabs.halplibe.util.dependency.Key;

import packwin.winmod.beacon.SpawnPreview;
import packwin.winmod.blocks.BlockModelCoffeeCrop;
import packwin.winmod.models.BlockModelPipe;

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

			dispatcher.addDispatch(WMBlocks.beacon, new BlockModelStandard<>(WMBlocks.beacon)
				.setTex("winmod:block/beacon_top", Side.TOP)
				.setTex("winmod:block/beacon_bottom", Side.BOTTOM)
				.setTex("winmod:block/beacon_side", Side.NORTH, Side.SOUTH, Side.EAST, Side.WEST));
		});

		ClientEvents.ITEM_MODEL_RELOAD.listen(Key.of(WinMod.MOD_ID), dispatcher -> {
			dispatcher.addDispatch(new ItemModelStandard(WMItems.COFFEE_BEANS)
				.setIcon("winmod:item/coffee_beans"));

			dispatcher.addDispatch(new ItemModelStandard(WMItems.COFFEE_ROASTED)
				.setIcon("winmod:item/coffee_roasted"));
		});

		GameSettings.register(SpawnPreview.KEY);
		ClientEvents.AFTER_CLIENT_START.listen(Key.of(WinMod.MOD_ID), () -> {
			OptionsPages.CONTROLS.withComponent(
				new OptionsCategory("gui.options.page.controls.category.winmod")
					.withComponent(new KeyBindingComponent(SpawnPreview.KEY)));

			ParticleHelper.createParticle("winmod_beacon_splash", new ParticleEntry() {
				@Override
				public Particle newParticle(World world, double x, double y, double z, double xa, double ya, double za, int data) {
					return new ParticleBeaconSplash(world, x, y, z, xa, ya, za);
				}
			});
		});

	}
}
