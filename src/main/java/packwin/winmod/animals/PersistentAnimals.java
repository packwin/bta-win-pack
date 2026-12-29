package packwin.winmod.animals;

import net.minecraft.core.entity.animal.*;

public final class PersistentAnimals {
	public static boolean isPersistentAnimal(Class<?> type) {
		return type == MobSheep.class
			|| type == MobPig.class
			|| type == MobChicken.class
			|| type == MobCow.class
			|| type == MobWolf.class;
	}
}
