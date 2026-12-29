package packwin.winmod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.render.block.color.BlockColor;
import net.minecraft.client.render.block.color.BlockColorDispatcher;
import net.minecraft.client.render.block.model.BlockModelFluid;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import packwin.winmod.models.BlockModelSeagrass;
import packwin.winmod.WMBlocks;

@Mixin(value = BlockModelFluid.class, remap = false)
public abstract class BlockModelFluidMixin {

	@WrapOperation(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/block/color/BlockColor;getWorldColor(Lnet/minecraft/core/world/WorldSource;Lnet/minecraft/core/world/pos/TilePosc;I)I"
		)
	)
	private int winmod$waterColour(
		BlockColor colour,
		WorldSource worldSource,
		TilePosc tilePos,
		int tintIndex,
		Operation<Integer> original
	) {
		BlockModelFluid<?> model =
			(BlockModelFluid<?>) (Object) this;

		if (model.block == WMBlocks.SEAGRASS
			|| model.block == WMBlocks.SEAGRASS_FLOWING) {

			BlockColor waterColour = BlockColorDispatcher
				.getInstance()
				.getDispatch(Blocks.FLUID_WATER_STILL);

			return original.call(
				waterColour, worldSource, tilePos, tintIndex
			);
		}

		return original.call(
			colour, worldSource, tilePos, tintIndex
		);
	}
}
