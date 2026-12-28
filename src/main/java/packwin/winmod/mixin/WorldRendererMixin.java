package packwin.winmod.mixin;

import packwin.winmod.beacon.SpawnPreviewRenderer;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Shadow;


@Mixin(value = WorldRenderer.class, remap = false)
public abstract class WorldRendererMixin {
	@Shadow public Minecraft mc;

	// Draw before translucent terrain, so tinted glass and water don't hide the tiles
	@Inject(
		method = "renderWorld",
		at = @At(value = "CONSTANT", args = "stringValue=water")
	)
	private void winmod$beacon_renderSpawnPreview(float partialTicks, long updateRenderersUntil, CallbackInfo ci) {
		SpawnPreviewRenderer.render(this.mc.activeCamera, partialTicks);
	}
}
