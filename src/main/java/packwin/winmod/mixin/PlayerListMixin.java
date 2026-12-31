package packwin.winmod.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.net.PlayerList;
import org.joml.primitives.AABBd;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = PlayerList.class, remap = false)
public abstract class PlayerListMixin {

	@ModifyExpressionValue(
		method = "playerLoggedIn",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/server/entity/player/PlayerServer;bb:Lorg/joml/primitives/AABBd;"
		)
	)
	private AABBd winmod$adjustLoginBounds(AABBd bounds) {
		double epsilon = 0.0001D;

		return new AABBd(
			bounds.minX() + epsilon,
			bounds.minY() + epsilon,
			bounds.minZ() + epsilon,
			bounds.maxX() - epsilon,
			bounds.maxY() - epsilon,
			bounds.maxZ() - epsilon
		);
	}
}
