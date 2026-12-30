package packwin.winmod.client.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.client.render.block.color.BlockColor;
import net.minecraft.client.render.block.color.BlockColorDispatcher;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGenericLeaves;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.useless.dragonfly.models.block.StaticBlockModel;

import packwin.winmod.blocks.BlockLogicLeavesAppleFlowering;

@Environment(EnvType.CLIENT)
public class BlockModelGenericLeavesAppleFlowering
	<T extends BlockLogic>
	extends BlockModelGenericLeaves<T> {

	public final StaticBlockModel overlay =
		BlockModelDispatcher.loadDataModel(
			"winmod:block/leaves/apple_overlay"
		).asModel();

	public final StaticBlockModel overlayFlowering =
		BlockModelDispatcher.loadDataModel(
			"winmod:block/leaves/apple_overlay_flowering"
		).asModel();

	public BlockModelGenericLeavesAppleFlowering(
		@NotNull Block<T> block) {

		super(block, "minecraft:block/leaves/oak");
	}

	@Override
	public void renderStandalone(
		@NotNull TessellatorGeneral tessellator,
		int metadata,
		byte lightIndex) {

		super.renderStandalone(
			tessellator, metadata, lightIndex
		);

		this.overlay.renderStandalone(
			this,
			tessellator,
			0.0, 0.0, 0.0,
			metadata,
			lightIndex,
			(BlockColor) BlockColorDispatcher
				.getInstance()
				.getDispatch(this.block)
		);
	}

	@Override
	public boolean renderAttached(
		@NotNull TessellatorGeneral tessellator,
		@NotNull WorldSource worldSource,
		@NotNull TilePosc tilePos,
		boolean cullFaces,
		@Nullable IconCoordinate overrideTexture) {

		boolean didRender = super.renderAttached(
			tessellator,
			worldSource,
			tilePos,
			cullFaces,
			overrideTexture
		);

		int growthRate =
			BlockLogicLeavesAppleFlowering.getGrowthRate(
				worldSource.getBlockData(tilePos)
			);

		StaticBlockModel activeOverlay =
			growthRate > 0
				? this.overlay
				: this.overlayFlowering;

		didRender |= activeOverlay.renderAttached(
			this,
			tessellator,
			worldSource,
			tilePos,
			0, 0, 0,
			0.0, 0.0, 0.0,
			false,
			cullFaces,
			overrideTexture
		);

		return didRender;
	}
}
