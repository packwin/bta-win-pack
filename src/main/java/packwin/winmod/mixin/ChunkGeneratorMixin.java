package packwin.winmod.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.core.entity.EntityDispatcher;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.SpawnListEntry;
import net.minecraft.core.entity.animal.MobAnimal;
import net.minecraft.core.enums.MobCategory;
import net.minecraft.core.world.World;
import net.minecraft.core.world.biome.Biome;
import net.minecraft.core.world.biome.Biomes;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.generate.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import packwin.winmod.WinModConfig;
import packwin.winmod.animals.PersistentAnimals;
import packwin.winmod.world.AquaticWorldGeneration;

@Mixin(value = ChunkGenerator.class, remap = false)
public abstract class ChunkGeneratorMixin {

	@Shadow
	@Final
	protected World world;

	@Inject(method = "decorate", at = @At("TAIL"))
	private void winmod$spawnHerd(Chunk chunk, CallbackInfo ci) {
		if (world.isClientSide || !WinModConfig.BREEDING_BACKPORT) return;

		Random random = chunk.getChunkRandom(0x57494E4D4F44L);

		if (random.nextInt(10) != 0) return;

		int startX = chunk.pos.x * 16 + 4 + random.nextInt(8);
		int startZ = chunk.pos.z * 16 + 4 + random.nextInt(8);

		Biome biome = world.getBiomeProvider().getBiome(startX, 0, startZ);

		if (biome == null) return;

		List<SpawnListEntry> choices = new ArrayList<>();
		int totalWeight = 0;

		for (SpawnListEntry entry : biome.getSpawnableList(MobCategory.CREATURE)) {
			if (PersistentAnimals.isPersistentAnimal(entry.entityClass)) {
				choices.add(entry);
				totalWeight += entry.spawnFrequency;
			}
		}

		if (choices.isEmpty() || totalWeight <= 0) return;

		// Weighted selection using the biome's natural spawn frequencies.
		int selection = random.nextInt(totalWeight);
		SpawnListEntry type = null;

		for (SpawnListEntry entry : choices) {
			selection -= entry.spawnFrequency;

			if (selection < 0) {
				type = entry;
				break;
			}
		}

		if (type == null) return;

		int spawned = 0;

		for (int attempt = 0; attempt < 16 && spawned < 4; attempt++) {

			int x = startX + random.nextInt(9) - 4;
			int z = startZ + random.nextInt(9) - 4;

			Mob mob = (Mob) EntityDispatcher.getInstance().createEntityInWorld(type.entityClass, world);

			if (mob == null) continue;

			mob.moveTo(x + 0.5, world.getHeightValue(x, z), z + 0.5, random.nextFloat() * 360.0F, 0.0F);

			int blockX = (int) Math.floor(mob.x);
			int blockY = (int) Math.floor(mob.bb.minY);
			int blockZ = (int) Math.floor(mob.z);

			if (!mob.canSpawnHere()) continue;

			mob.spawnInit();
			world.entityJoinedWorld(mob);

			spawned++;
		}
	}

	@Inject(method = "decorate", at = @At("TAIL"))
	private void winmod$generateAquaticFeatures(Chunk chunk, CallbackInfo ci) {
		if (world.isClientSide || !WinModConfig.OCEAN_FEATURES) return;

		Random random = chunk.getChunkRandom(0x41515541544943L);

		int x = chunk.pos.x * 16 + 8;
		int z = chunk.pos.z * 16 + 8;

		Biome biome = world.getBiomeProvider().getBiome(x, 0, z);

		AquaticWorldGeneration.WaterRegion region = AquaticWorldGeneration.getWaterRegion(world, x, z);

		// Generate a new reef or extend an existing one.
		boolean reefGenerated = AquaticWorldGeneration.generateReefForChunk(world, random, x, z);

		// Rare standalone sea vents.
		if (!reefGenerated && region == AquaticWorldGeneration.WaterRegion.OCEAN && random.nextInt(4000) == 0) {

			AquaticWorldGeneration.generateSeaVent(world, random, x, z, 7);
		}

		// Seagrass generation.
		if (biome == Biomes.OVERWORLD_SWAMPLAND) {
			AquaticWorldGeneration.generateSeagrass(world, random, x, z, 7, 160);

		} else if (region == AquaticWorldGeneration.WaterRegion.OCEAN) {
			if (random.nextInt(3) != 0) {
				AquaticWorldGeneration.generateSeagrass(world, random, x, z, 7, 73);
			}

		} else {
			if (random.nextInt(3) == 0) {
				AquaticWorldGeneration.generateSeagrass(world, random, x, z, 7, 24);
			}
		}
	}
}
