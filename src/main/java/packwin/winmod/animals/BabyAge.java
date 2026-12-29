package packwin.winmod.animals;

import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.MobAge;

public class BabyAge extends MobAge {

	public static final int GROW_TICKS = 20 * 60 * 5;

	private final IBreedingAnimal animal;

	public BabyAge(Mob mob) {
		super(mob, 1, 1);
		this.animal = (IBreedingAnimal) mob;
	}

	@Override
	public float getAgeScale() {
		return animal.winmod$isBaby() ? 0.5F : 1.0F;
	}
}
