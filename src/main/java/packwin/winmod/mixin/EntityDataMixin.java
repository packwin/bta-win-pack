package packwin.winmod.mixin;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.animal.MobAnimal;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import packwin.winmod.animals.IBreedingAnimal;

@Mixin(value = Entity.class, remap = false)
public abstract class EntityDataMixin {

	@Inject(method = "<init>", at = @At("RETURN"))
	private void winmod$defineBabyData(World world, CallbackInfo ci) {
		Entity entity = (Entity) (Object) this;

		if (entity instanceof MobAnimal) {
			entity.getEntityData().define(
				IBreedingAnimal.DATA_BABY,
				(byte) 0,
				Byte.class
			);
		}
	}
}
