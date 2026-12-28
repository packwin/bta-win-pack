package packwin.winmod.mixin;

import packwin.winmod.beacon.SpawnPreview;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import packwin.winmod.beacon.BeaconStore;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = Minecraft.class, remap = false)
public class MinecraftMixin {
	@Unique
	private boolean winmod$beacon_hadWorld;

	@Inject(method = "runTick", at = @At("TAIL"))
	private void winmod$beacon_tickPreview(CallbackInfo ci) {
		Minecraft mc = (Minecraft) (Object) this;
		boolean hasWorld = mc.currentWorld != null;
		if (winmod$beacon_hadWorld && !hasWorld) BeaconStore.clear();
		winmod$beacon_hadWorld = hasWorld;
		SpawnPreview.tick(mc);
	}
}
