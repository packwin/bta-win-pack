package packwin.winmod.mixin;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.animal.MobAnimal;
import net.minecraft.core.entity.animal.MobWolf;
import net.minecraft.core.item.ItemFood;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MobWolf.class, remap = false)
public abstract class MobWolfMixin extends MobAnimal {
	protected MobWolfMixin(World world) {
		super(world);
	}

	@Inject(
		method = "checkForPlayerHoldingItem",
		at = @At("HEAD"),
		cancellable = true
	)
	private void winmod$followPlayerHoldingMeat(CallbackInfo ci) {
		MobWolf wolf = (MobWolf) (Object) this;

		// Sitting wolves shouldn't follow players.
		if (wolf.isWolfSitting()) {
			wolf.setTarget(null);
			this.closestPlayer = null;
			ci.cancel();
			return;
		}

		// Find a nearby player if we don't already have a target.
		if (wolf.getTarget() == null) {
			this.closestPlayer = world.getClosestPlayer(
				wolf.x, wolf.y, wolf.z, 10.0
			);
		}

		if (this.closestPlayer != null) {
			ItemStack held = this.closestPlayer.getHeldItem();

			boolean favouriteMeat =
				held != null
					&& held.getItem() instanceof ItemFood food
					&& food.getIsWolfsFavoriteMeat();

			if (favouriteMeat) {
				wolf.setTarget(this.closestPlayer);
			} else {
				wolf.setTarget(null);
				this.closestPlayer = null;
			}
		}

		// Match MobAnimal's stopping behaviour.
		Entity target = wolf.getTarget();

		if (target != null && target.distanceTo(wolf) < 3.0F) {
			this.moveForward = 0.0F;
		}

		ci.cancel();
	}
}
