package packwin.winmod.mixin;

import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import packwin.winmod.ICoffeeDrinker;

@Mixin(value = Player.class, remap = false)
public abstract class PlayerMixin extends Mob implements ICoffeeDrinker {

	@Unique
	private static final double WINMOD_COFFEE_JUMP_BOOST = 0.18D;
	@Unique
	private int winmod$coffeeTicks;

	protected PlayerMixin(World world) {
		super(world);
	}

	@Override
	public void winmod$startCoffeeBuff(int ticks) {
		winmod$coffeeTicks = ticks;
	}

	@Inject(method = "onLivingUpdate", at = @At("TAIL"))
	private void winmod$tickCoffeeBuff(CallbackInfo ci) {
		if (winmod$coffeeTicks > 0) {
			winmod$coffeeTicks--;
		}
	}

	@Override
	protected void jump() {
		double originalJumpHeight = this.jumpHeight;

		try {
			if (winmod$coffeeTicks > 0) {
				this.jumpHeight += WINMOD_COFFEE_JUMP_BOOST;
			}

			super.jump();
		} finally {
			this.jumpHeight = originalJumpHeight;
		}
	}
}
