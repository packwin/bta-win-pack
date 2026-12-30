package packwin.winmod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import packwin.winmod.WinModConfig;
import packwin.winmod.animals.PersistentAnimals;
import packwin.winmod.beacon.BeaconStore;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.monster.MobMonster;
import net.minecraft.core.world.SpawnerMobs;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Only natural spawning goes through here, so monster spawner blocks are unaffected. */
@Mixin(value = SpawnerMobs.class, remap = false)
public class SpawnerMobsMixin {
	@WrapOperation(method = {"performSpawning", "performSleepSpawning", "isUnsafeToSleep"}, at = @At(value = "INVOKE",
		target = "Lnet/minecraft/core/entity/Mob;canSpawnHere()Z"))
	private static boolean winmod$beacon_blockSpawn(Mob mob, Operation<Boolean> original, World world) {
		if (WinModConfig.BREEDING_BACKPORT && PersistentAnimals.isPersistentAnimal(mob.getClass())) return false;
		if (mob instanceof MobMonster && BeaconStore.isProtected(world, mob)) return false;
		return original.call(mob);
	}
}
