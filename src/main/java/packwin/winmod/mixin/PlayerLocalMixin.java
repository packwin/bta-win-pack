package packwin.winmod.mixin;

import net.minecraft.client.entity.player.PlayerLocal;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import packwin.winmod.WMBlocks;
import packwin.winmod.seavent.TileEntitySeaVent;

@Mixin(value = PlayerLocal.class, remap = false)
public abstract class PlayerLocalMixin extends Player {

	protected PlayerLocalMixin(World world) {
		super(world);
	}

	@Inject(method = "onLivingUpdate", at = @At("TAIL"))
	private void winmod$applySeaVentLift(CallbackInfo ci) {
		if (this.hasNoPhysics()) return;
		if (!this.isInWater()) return;
		if (this.yd >= TileEntitySeaVent.MAX_UPWARD_SPEED) return;

		if (!winmod$isAboveSeaVent()) return;

		this.yd = Math.min(this.yd + TileEntitySeaVent.LIFT_STRENGTH, TileEntitySeaVent.MAX_UPWARD_SPEED);
	}

	@Unique
	private boolean winmod$isAboveSeaVent() {
		int x = MathHelper.floor(this.x);
		int y = MathHelper.floor(this.bb.minY);
		int z = MathHelper.floor(this.z);

		TilePos pos = new TilePos();

		for (int i = 0; i <= TileEntitySeaVent.MAX_HEIGHT; i++) {
			pos.set(x, y - i, z);

			if (!pos.inBounds(this.world)) return false;

			Block<?> block = this.world.getBlockType(pos);

			if (block == WMBlocks.SEA_VENT) {
				return i > 0;
			}

			if (!block.hasTag(BlockTags.IS_WATER)) {
				return false;
			}
		}

		return false;
	}
}
