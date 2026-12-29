
package packwin.winmod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.animal.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import org.useless.dragonfly.models.entity.BoneTransform;
import org.useless.dragonfly.models.entity.StaticEntityModel;

import packwin.winmod.animals.IBreedingAnimal;

@Mixin(value = MobRenderer.class, remap = false)
public abstract class BabyHeadMixin {

	@WrapOperation(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/entity/MobRenderer;getAndSetupModelForLayer(Lnet/minecraft/core/entity/Mob;FFI)Lorg/useless/dragonfly/models/entity/StaticEntityModel;"
		)
	)
	private StaticEntityModel winmod$bigHead(
		MobRenderer<?> renderer,
		Mob entity,
		float brightness,
		float partialTick,
		int layer,
		Operation<StaticEntityModel> original
	) {
		StaticEntityModel model = original.call(
			renderer, entity, brightness, partialTick, layer
		);

		if (!(entity instanceof IBreedingAnimal animal)
			|| !animal.winmod$isBaby()
			|| model == null) {
			return model;
		}

		BoneTransform head = model.getTransform("head");

		if (head == null) return model;

		winmod$scaleHead(entity, head);

		return model;
	}

	private void winmod$scaleHead(Mob entity, BoneTransform head) {
		double scale = 2.2;
		double offsetY = 20.0;
		double offsetZ = 8.0;

		if (entity instanceof MobSheep) {
			scale = 2.0;
			offsetY = 18.0;
			offsetZ = 6.0;
		} else if (entity instanceof MobCow) {
			scale = 2.1;
			offsetY = 19.0;
			offsetZ = 9.0;
		} else if (entity instanceof MobPig) {
			scale = 2.0;
			offsetY = 10;
			offsetZ = 5.0;
		} else if (entity instanceof MobChicken) {
			scale = 2.0;
			offsetY = 11;
			offsetZ = 5.0;
		} else if (entity instanceof MobWolf) {
			scale = 2.0;
			offsetY = 10;
			offsetZ = 7.0;
		} else {
			scale = 2.0;
			offsetY = 16;
			offsetZ = 7.0;
		}

		head.scaleX = scale;
		head.scaleY = scale;
		head.scaleZ = scale;

		head.posY = -(scale - 1.0) * offsetY;
		head.posZ = (scale - 1.0) * offsetZ;
	}
}
