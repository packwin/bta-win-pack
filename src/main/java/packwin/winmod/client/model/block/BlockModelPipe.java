package packwin.winmod.client.model.block;

import net.minecraft.client.render.block.model.generic.BlockModelGenericRotatable;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.BlockLogicRotatable;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.useless.dragonfly.models.block.StaticBlockModel;

public class BlockModelPipe<T extends BlockLogic> extends BlockModelGenericRotatable<T> {
	public BlockModelPipe(@NotNull Block<T> block, @NotNull StaticBlockModel model) {
		super(block, model);
	}

	@Override
	public boolean renderAttached(@NotNull TessellatorGeneral tessellator, @NotNull WorldSource world, @NotNull TilePosc pos, boolean cullFaces, @Nullable IconCoordinate overrideTexture) {
		int x = 0;
		int y = 0;
		switch (BlockLogicRotatable.getDirectionFromMeta(world.getBlockData(pos))) {
			case UP -> x = 1;
			case DOWN -> x = -1;
			case SOUTH -> y = 2;
			case EAST -> y = 3;
			case WEST -> y = 1;
			default -> {} // north: no rotation
		}
		return getModel(world, pos).renderAttached(this, tessellator, world, pos, x, y, 0,
			0.0, 0.0, 0.0, false, cullFaces, overrideTexture);
	}
}
