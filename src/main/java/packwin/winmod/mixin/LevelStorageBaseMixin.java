package packwin.winmod.mixin;

import com.mojang.nbt.tags.CompoundTag;
import packwin.winmod.beacon.BeaconStore;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.save.DimensionData;
import net.minecraft.core.world.save.ISaveFormat;
import net.minecraft.core.world.save.LevelStorageBase;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LevelStorageBase.class, remap = false)
public abstract class LevelStorageBaseMixin {
	@Shadow @Final protected ISaveFormat saveFormat;
	@Shadow @Final protected String worldDirName;

	@Inject(method = "getDimensionData", at = @At("HEAD"))
	private void winmod$beacon_load(Dimension dimension, CallbackInfoReturnable<DimensionData> cir) {
		BeaconStore.load(this, dimension.id, saveFormat.getDimensionDataRaw(worldDirName, dimension));
	}

	@Inject(method = "saveDimensionDataRaw", at = @At("HEAD"))
	private void winmod$beacon_save(int dimensionId, CompoundTag data, CallbackInfo ci) {
		BeaconStore.save(dimensionId, data);
	}
}
