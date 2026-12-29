package packwin.winmod.mixin;


import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import packwin.winmod.ICoffeeDrinker;

@Mixin(value = Player.class, remap = false)
public abstract class PlayerMixin extends Mob implements ICoffeeDrinker {
	@Shadow
	protected float baseSpeed;
	@Unique
	private int winmod$coffeeTicks;

	protected PlayerMixin(World world) {
		super(world);
	}

	@Override
	public void winmod$startCoffeeBuff(int ticks) {
		winmod$coffeeTicks = ticks;
	}

	@Inject(method = "onLivingUpdate", at = @At(value = "FIELD",
	target = "Lnet/minecraft/core/entity/player/Player;speed:F", shift = At.Shift.AFTER))
	private void winmod$boostSpeed(CallbackInfo ci) {
		if (winmod$coffeeTicks > 0) {
			winmod$coffeeTicks--;
			this.speed = baseSpeed + 0.05f;
		}
	}
}
