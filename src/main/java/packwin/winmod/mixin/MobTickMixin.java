package packwin.winmod.mixin;

import net.minecraft.core.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import packwin.winmod.animals.IBreedingAnimal;

@Mixin(value = Mob.class, remap = false)
public abstract class MobTickMixin {

	@Inject(method = "tick", at = @At("TAIL"))
	private void winmod$tickBreedingAge(CallbackInfo ci) {
		Mob mob = (Mob) (Object) this;

		if (mob.world.isClientSide) return;
		if (!mob.isAlive()) return;

		if (mob instanceof IBreedingAnimal animal) {
			animal.winmod$tickAge();
		}
	}
}
