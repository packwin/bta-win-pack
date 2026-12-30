package packwin.winmod.mixin;

import net.minecraft.core.WeightedRandomBag;
import net.minecraft.core.WeightedRandomLootObject;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.world.generate.feature.WorldFeatureLabyrinth;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import packwin.winmod.WMBlocks;

import java.util.Random;

@Mixin(value = WorldFeatureLabyrinth.class, remap = false)
public abstract class WorldFeatureLabyrinthLootMixin {

	@Shadow
	public WeightedRandomBag<WeightedRandomLootObject> chestLoot;

	@Inject(
		method = "place",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/core/world/generate/feature/WorldFeatureLabyrinth;dispenserLoot:Lnet/minecraft/core/WeightedRandomBag;",
			opcode = Opcodes.PUTFIELD,
			shift = At.Shift.BEFORE
		)
	)
	private void winmod$addLoot(
		World world,
		Random random,
		int x,
		int y,
		int z,
		CallbackInfoReturnable<Boolean> cir
	) {
		chestLoot.addEntry(
			new WeightedRandomLootObject(
				new ItemStack(WMBlocks.SAPLING_APPLE),
				1,
				2
			),
			40.0F
		);
	}
}
