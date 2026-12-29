package packwin.winmod.animals;

import net.minecraft.core.entity.animal.MobAnimal;

public interface IBreedingAnimal {
	int DATA_BABY = 31;

	boolean winmod$readyToBreed();
	void winmod$setCooldown(int ticks);
	int winmod$babyTicks();
	void winmod$makeBaby();
	void winmod$setParents(MobAnimal first, MobAnimal second);
	void winmod$tickAge();
	boolean winmod$isBaby();
	MobAnimal winmod$getPartner();
	void winmod$setPartner(MobAnimal partner);
}
