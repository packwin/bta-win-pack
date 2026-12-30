package packwin.winmod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.client.render.block.model.BlockModel;
import net.minecraft.client.render.terrain.ChunkRendererMultiDraw;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import packwin.winmod.client.model.block.BlockModelSeagrass;

@Mixin(value = ChunkRendererMultiDraw.class, remap = false)
public abstract class ChunkRendererMultiDrawMixin {

	@WrapOperation(
		method = "rebuild",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/block/model/BlockModel;renderLayer()I"
		)
	)
	private int winmod$seagrassRenderLayer(
		BlockModel<?> model,
		Operation<Integer> original,
		@Local(name = "renderPass") int renderPass
	) {
		if (model instanceof BlockModelSeagrass<?>) {
			return renderPass;
		}

		return original.call(model);
	}

	@WrapOperation(
		method = "rebuild",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/terrain/ChunkRendererMultiDraw;renderBlock(Lnet/minecraft/core/world/WorldSource;Lnet/minecraft/client/render/block/model/BlockModel;Lnet/minecraft/core/world/pos/TilePos;)Z"
		)
	)
	private boolean winmod$renderSeagrass(
		ChunkRendererMultiDraw renderer,
		WorldSource worldSource,
		BlockModel<?> model,
		TilePos tilePos,
		Operation<Boolean> original,
		@Local(name = "renderPass") int renderPass,
		@Local(name = "needsMoreRenderPasses")
		com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef needsMoreRenderPasses
	) {
		if (model instanceof BlockModelSeagrass<?> seagrass) {
			if (renderPass == 0) {
				needsMoreRenderPasses.set(true);

				return original.call(
					renderer,
					worldSource,
					seagrass.getPlantModel(),
					tilePos
				);
			}

			return original.call(
				renderer,
				worldSource,
				seagrass.getWaterModel(),
				tilePos
			);
		}

		return original.call(
			renderer,
			worldSource,
			model,
			tilePos
		);
	}
}
