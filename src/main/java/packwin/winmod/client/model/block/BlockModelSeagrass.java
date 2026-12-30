package packwin.winmod.client.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.model.BlockModel;
import net.minecraft.client.render.block.model.BlockModelCrossedSquares;
import net.minecraft.client.render.block.model.BlockModelFluid;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicFluid;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.util.helper.Side;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class BlockModelSeagrass<T extends BlockLogicFluid>
	extends BlockModelFluid<T> {

	private final BlockModelCrossedSquares<T> plantModel;
	private final BlockModelFluid<T> waterModel;

	public BlockModelSeagrass(
		Block<T> block,
		String stillTexture,
		String flowingTexture,
		String plantTexture
	) {
		super(block, stillTexture, flowingTexture);

		this.waterModel = new BlockModelFluid<>(
			block, stillTexture, flowingTexture
		);

		this.plantModel = new BlockModelCrossedSquares<T>(block) {
			@Override
			public int getStandaloneTintColor(int metadata) {
				return 0xFFFFFFFF;
			}
		};
		this.plantModel.setAllTextures(plantTexture);
	}

	public boolean renderWater(
		@NotNull TessellatorGeneral tessellator,
		@NotNull WorldSource worldSource,
		@NotNull TilePosc tilePos
	) {
		return this.waterModel.render(tessellator, worldSource, tilePos);
	}

	public boolean renderPlant(
		@NotNull TessellatorGeneral tessellator,
		@NotNull WorldSource worldSource,
		@NotNull TilePosc tilePos
	) {
		return this.plantModel.render(tessellator, worldSource, tilePos);
	}

	@Override
	public boolean render(
		@NotNull TessellatorGeneral tessellator,
		@NotNull WorldSource worldSource,
		@NotNull TilePosc tilePos
	) {
		boolean water = this.renderWater(tessellator, worldSource, tilePos);
		boolean plant = this.renderPlant(tessellator, worldSource, tilePos);

		return water || plant;
	}

	@Override
	public void renderStandalone(
		@NotNull TessellatorGeneral tessellator,
		int metadata,
		byte lightIndex
	) {
		this.plantModel.renderStandalone(
			tessellator, metadata, lightIndex
		);
	}

	@Override
	public boolean shouldItemRender3d() {
		return false;
	}

	@Override
	public @Nullable IconCoordinate getParticleTexture(
		@NotNull Side side,
		int metadata
	) {
		return this.plantModel.getParticleTexture(side, metadata);
	}

	@Override
	public int particleColorIndex(
		@NotNull WorldSource worldSource,
		@NotNull TilePosc tilePos,
		@NotNull Side side,
		int metadata
	) {
		return -1;
	}

	@Override
	public @Nullable IconCoordinate getOverlayTexture(int metadata) {
		return this.plantModel.getOverlayTexture(metadata);
	}

	public BlockModel<?> getPlantModel() {
		return this.plantModel;
	}

	public BlockModel<?> getWaterModel() {
		return this.waterModel;
	}
}
