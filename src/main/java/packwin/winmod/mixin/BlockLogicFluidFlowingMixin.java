package packwin.winmod.mixin;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicFluidFlowing;
import net.minecraft.core.block.Blocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import packwin.winmod.blocks.BlockLogicSeagrassFlowing;

@Mixin(value = BlockLogicFluidFlowing.class, remap = false)
public abstract class BlockLogicFluidFlowingMixin {

	@ModifyArg(
		method = "updateTick",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/core/world/World;setBlockTypeDataNotify(Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/block/Block;I)Z"
		),
		index = 1
	)
	private Block<?> winmod$spreadWaterDown(Block<?> block) {
		if ((Object) this instanceof BlockLogicSeagrassFlowing) {
			return Blocks.FLUID_WATER_FLOWING;
		}
		return block;
	}

	@ModifyArg(
		method = "flowIntoBlock",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/core/world/World;setBlockTypeDataNotify(Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/block/Block;I)Z"
		),
		index = 1
	)
	private Block<?> winmod$spreadWaterHorizontally(Block<?> block) {
		if ((Object) this instanceof BlockLogicSeagrassFlowing) {
			return Blocks.FLUID_WATER_FLOWING;
		}
		return block;
	}
}
