package packwin.winmod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.nbt.tags.CompoundTag;
import java.util.List;
import java.util.UUID;

import net.minecraft.core.entity.AgedMob;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.MobAge;
import net.minecraft.core.entity.MobPathfinder;
import net.minecraft.core.entity.animal.MobAnimal;
import net.minecraft.core.entity.animal.MobSheep;
import net.minecraft.core.entity.animal.MobWolf;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemFood;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.DyeColor;
import net.minecraft.core.world.World;
import org.jetbrains.annotations.NotNull;
import org.joml.primitives.AABBd;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import packwin.winmod.animals.BabyAge;
import packwin.winmod.animals.IBreedingAnimal;
import packwin.winmod.animals.PersistentAnimals;

@Mixin(value = MobAnimal.class, remap = false)
public abstract class MobAnimalMixin extends MobPathfinder implements IBreedingAnimal, AgedMob {
	@Shadow public abstract boolean isFavouriteItem(ItemStack itemStack);

	@Unique private boolean winmod$hasPartner;

	@Unique private int winmod$love;     // ticks left in love mode
	@Unique private int winmod$cooldown; // ticks until it can breed again

	@Unique private int winmod$babyTicks;
	@Unique private MobAge winmod$age;

	@Unique private MobAnimal winmod$parentA;
	@Unique private MobAnimal winmod$parentB;

	@Unique private int winmod$courtshipTicks;
	@Unique private MobAnimal winmod$courtshipPartner;

	@Unique private static final int WINMOD_COURTSHIP_DURATION = 20 * 3;
	@Unique private static final int WINMOD_LOVE_DURATION = 20 * 60;
	@Unique private static final int WINMOD_REPATH_INTERVAL = 10;
	@Unique private static final float WINMOD_BREED_DISTANCE = 2.5F;
	@Unique private static final float WINMOD_COURTSHIP_DISTANCE = 3.0F;
	@Unique private static final float WINMOD_PARTNER_RANGE = 12.0F;

	protected MobAnimalMixin(World world) {
		super(world);
	}

	@Override
	public boolean canDespawn() {
		return !PersistentAnimals.isPersistentAnimal(((Object) this).getClass()) && super.canDespawn();
	}

	@Override
	public boolean winmod$readyToBreed() {
		return winmod$babyTicks <= 0
			&& winmod$love > 0
			&& winmod$cooldown <= 0;
	}

	@Override
	public void winmod$setCooldown(int ticks) {
		winmod$cooldown = ticks;
		winmod$love = 0;
		winmod$resetCourtship();
	}

	@Override
	public boolean interact(Player player) {
		ItemStack held = player.getHeldItem();

		// Let tamed wolves handle healing before breeding.
		if ((Object) this instanceof MobWolf wolf
			&& wolf.isWolfTamed()
			&& held != null
			&& held.getItem() instanceof ItemFood food
			&& food.getIsWolfsFavoriteMeat()
			&& wolf.getHealth() < wolf.getMaxHealth()) {

			return super.interact(player);
		}

		if (held != null
			&& winmod$babyTicks <= 0
			&& winmod$love <= 0
			&& winmod$cooldown <= 0
			&& winmod$isBreedingItem(held)) {

			if (!world.isClientSide) {
				held.consumeItem(player);
				winmod$love = WINMOD_LOVE_DURATION;
			}

			return true;
		}

		return super.interact(player);
	}

	@Inject(method = "updateAI", at = @At("HEAD"), cancellable = true)
	private void winmod$breed(CallbackInfo ci) {
		if (world.isClientSide) return;

		if (!winmod$readyToBreed() || --winmod$love <= 0) {
			winmod$resetCourtship();
			return;
		}

		if (winmod$love % 10 == 0) {
			world.spawnParticle("heart", x, y + bbHeight + 0.3, z,
				0.0, 0.0, 0.0, 0, false);
		}

		MobAnimal self = (MobAnimal) (Object) this;
		if (!winmod$isValidPartner(winmod$courtshipPartner)) {
			winmod$resetCourtship();
		}

		boolean newPair = false;
		if (winmod$courtshipPartner == null) {
			if (tickCount % WINMOD_REPATH_INTERVAL != 0) return;
			MobAnimal partner = winmod$findPartner();
			if (partner == null) return;
			winmod$setPartner(partner);
			((IBreedingAnimal) partner).winmod$setPartner(self);
			newPair = true;
		}

		MobAnimal partner = winmod$courtshipPartner;
		IBreedingAnimal breedingPartner = (IBreedingAnimal) partner;
		setTarget(null);
		float distance = distanceTo(partner);
		float requiredDistance = winmod$courtshipTicks > 0
			? WINMOD_COURTSHIP_DISTANCE : WINMOD_BREED_DISTANCE;

		if (distance <= requiredDistance && canEntityBeSeen(partner)) {
			winmod$stopMoving();
			lookAt(partner, 30.0F, 30.0F);
			winmod$courtshipTicks++;
			if (winmod$courtshipTicks >= WINMOD_COURTSHIP_DURATION
				&& self.id < partner.id && breedingPartner.winmod$readyToBreed()) {
				winmod$spawnBaby(breedingPartner);
			}
			ci.cancel();
			return;
		}

		winmod$courtshipTicks = Math.max(0, winmod$courtshipTicks - 2);
		if (newPair || tickCount % WINMOD_REPATH_INTERVAL == 0) {
			setPathToEntity(world.getPathToEntity(this, partner, 16.0F));
		}

		// Run only the pathfinder while approaching, not player attraction.
		// Do not allow vanilla wandering to replace the breeding path.
		if (hasPath()) {
			boolean previousRandomWalk = doRandomWalk;
			doRandomWalk = false;
			try {
				super.updateAI();
			} finally {
				doRandomWalk = previousRandomWalk;
			}
		}
		if (!hasPath()) winmod$stopMoving();
		ci.cancel();
	}

	@Override
	public MobAnimal winmod$getPartner() {
		return winmod$courtshipPartner;
	}

	@Override
	public void winmod$setPartner(MobAnimal partner) {
		winmod$courtshipPartner = partner;
		winmod$courtshipTicks = 0;
		winmod$hasPartner = partner != null;
		winmod$stopMoving();
	}

	@Unique
	private boolean winmod$isValidPartner(MobAnimal partner) {
		if (partner == null || !partner.isAlive() || partner.removed
			|| partner.world != world || distanceTo(partner) > WINMOD_PARTNER_RANGE) return false;
		IBreedingAnimal animal = (IBreedingAnimal) partner;
		return animal.winmod$readyToBreed()
			&& animal.winmod$getPartner() == (Object) this;
	}

	@Unique
	private MobAnimal winmod$findPartner() {
		MobAnimal self = (MobAnimal) (Object) this;
		AABBd area = new AABBd(x - 8, y - 4, z - 8, x + 8, y + 4, z + 8);
		MobAnimal closest = null;
		double closestDistance = Double.MAX_VALUE;
		for (MobAnimal other : world.getEntitiesWithinAABB(MobAnimal.class, area)) {
			if (other == self || !other.isAlive() || other.removed
				|| other.getClass() != self.getClass()) continue;
			IBreedingAnimal animal = (IBreedingAnimal) other;
			if (!animal.winmod$readyToBreed() || animal.winmod$getPartner() != null) continue;
			double distance = distanceToSqr(other);
			if (distance > WINMOD_PARTNER_RANGE * WINMOD_PARTNER_RANGE) continue;
			if (distance < closestDistance) {
				closestDistance = distance;
				closest = other;
			}
		}
		return closest;
	}

	@Unique
	private void winmod$stopMoving() {
		setPathToEntity(null);
		setTarget(null);
		moveForward = 0.0F;
		moveStrafing = 0.0F;
		randomYawVelocity = 0.0F;
		isJumping = false;
	}

	@Unique
	private void winmod$resetCourtship() {
		MobAnimal oldPartner = winmod$courtshipPartner;
		if (oldPartner != null || winmod$hasPartner) winmod$stopMoving();
		winmod$courtshipTicks = 0;
		winmod$courtshipPartner = null;
		winmod$hasPartner = false;
		if (oldPartner instanceof IBreedingAnimal animal
			&& animal.winmod$getPartner() == (Object) this) {
			animal.winmod$setPartner(null);
		}
	}

	@Unique
	private void winmod$spawnBaby(IBreedingAnimal partner) {
		if (world.isClientSide) return;
		try {
			MobAnimal self = (MobAnimal) (Object) this;
			MobAnimal other = (MobAnimal) (Object) partner;

			MobAnimal baby = self.getClass()
				.getConstructor(World.class)
				.newInstance(world);

			// Initialise the baby.
			baby.spawnInit();
			baby.setPos(x, y, z);

			// Apply baby age and parent references.
			((IBreedingAnimal) baby).winmod$makeBaby();
			((IBreedingAnimal) baby).winmod$setParents(self, other);

			// Wolf inheritance.
			if (baby instanceof MobWolf babyWolf
				&& self instanceof MobWolf wolfA
				&& other instanceof MobWolf wolfB) {

				UUID ownerA = wolfA.getWolfOwner();
				UUID ownerB = wolfB.getWolfOwner();

				UUID inheritedOwner;

				if (ownerA == null) {
					inheritedOwner = ownerB;
				} else if (ownerB == null) {
					inheritedOwner = ownerA;
				} else if (ownerA.equals(ownerB)) {
					inheritedOwner = ownerA;
				} else {
					inheritedOwner = world.rand.nextBoolean() ? ownerA : ownerB;
				}

				if (inheritedOwner != null) {
					babyWolf.setWolfOwner(inheritedOwner);
					babyWolf.setWolfTamed(true);
				}

				// Babies shouldn't spawn holding records or other items.
				babyWolf.setHeldItem(null);
			}

			// Sheep inheritance.
			if (baby instanceof MobSheep babySheep
				&& self instanceof MobSheep sheepA
				&& other instanceof MobSheep sheepB) {

				DyeColor inheritedColor = winmod$mixSheepColours(
					sheepA.getFleeceColor(),
					sheepB.getFleeceColor()
				);

				babySheep.setFleeceColor(inheritedColor);
			}

			// Spawn the baby.
			world.entityJoinedWorld(baby);

			// Put both parents on breeding cooldown.
			winmod$setCooldown(20 * 100);
			partner.winmod$setCooldown(20 * 100);

		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Could not create baby animal", e);
		}
	}

	@Override
	public void winmod$setParents(MobAnimal first, MobAnimal second) {
		winmod$parentA = first;
		winmod$parentB = second;
	}

	@Inject(method = "updateAI", at = @At("TAIL"))
	private void winmod$followParent(CallbackInfo ci) {
		if (world.isClientSide) return;
		if (winmod$babyTicks <= 0 || tickCount % 10 != 0) return;

		// nearest living parent within 32 blocks
		MobAnimal leader = winmod$closer(winmod$parentA, winmod$parentB, 32.0F);

		// otherwise the nearest adult of the same type
		if (leader == null) {
			MobAnimal self = (MobAnimal) (Object) this;
			AABBd area = new AABBd(x - 16, y - 4, z - 16, x + 16, y + 4, z + 16);
			for (MobAnimal other : world.getEntitiesWithinAABB(MobAnimal.class, area)) {
				if (other != self && other.getClass() == self.getClass()
					&& ((IBreedingAnimal) other).winmod$babyTicks() <= 0) {
					leader = winmod$closer(leader, other, 24.0F);
				}
			}
		}

		if (leader != null && distanceTo(leader) > 3.0F) {
			pathToEntity = world.getPathToEntity(this, leader, 32.0F);
		}
	}

	@Unique
	private MobAnimal winmod$closer(MobAnimal a, MobAnimal b, float maxDistance) {
		if (a != null && (!a.isAlive() || distanceTo(a) > maxDistance)) a = null;
		if (b != null && (!b.isAlive() || distanceTo(b) > maxDistance)) b = null;
		if (a == null) return b;
		if (b == null) return a;
		return distanceTo(a) <= distanceTo(b) ? a : b;
	}

	@Override
	public @NotNull MobAge getMobAge() {
		if (winmod$age == null) winmod$age = new BabyAge((Mob) (Object) this);
		return winmod$age;
	}

	@Override
	public int winmod$babyTicks() {
		return winmod$babyTicks;
	}

	@Override
	public void winmod$makeBaby() {
		winmod$babyTicks = BabyAge.GROW_TICKS;
		winmod$setBabyState(true);
		winmod$cooldown = BabyAge.GROW_TICKS;
	}

	@Inject(method = "checkForPlayerHoldingItem", at = @At("HEAD"), cancellable = true)
	private void winmod$ignorePlayer(CallbackInfo ci) {
		if (winmod$love > 0 && winmod$hasPartner) {
			setTarget(null);
			ci.cancel();
		}
	}

	@Unique
	private boolean winmod$isBreedingItem(ItemStack stack) {
		if (stack == null) return false;

		// Use the animal's existing favourite-item implementation.
		if (isFavouriteItem(stack)) return true;

		// Custom fallback items.
		MobAnimal animal = (MobAnimal) (Object) this;

		if (animal instanceof MobWolf) {
			Item item = stack.getItem();

			if (item instanceof ItemFood food) {
				return food.getIsWolfsFavoriteMeat();
			}
		}

		return false;
	}

	@WrapOperation(
		method = "checkForPlayerHoldingItem",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/core/entity/animal/MobAnimal;isFavouriteItem(Lnet/minecraft/core/item/ItemStack;)Z"
		)
	)
	private boolean winmod$recogniseBreedingFood(
		MobAnimal animal,
		ItemStack stack,
		Operation<Boolean> original
	) {
		return winmod$isBreedingItem(stack);
	}

	@Unique
	private DyeColor winmod$mixSheepColours(DyeColor a, DyeColor b) {
		// White + Gray = Light Gray
		if (winmod$matches(a, b, DyeColor.WHITE, DyeColor.GRAY))
			return DyeColor.SILVER;

		// White + Black = Gray
		if (winmod$matches(a, b, DyeColor.WHITE, DyeColor.BLACK))
			return DyeColor.GRAY;

		// Yellow + Red = Orange
		if (winmod$matches(a, b, DyeColor.YELLOW, DyeColor.RED))
			return DyeColor.ORANGE;

		// White + Green = Lime
		if (winmod$matches(a, b, DyeColor.WHITE, DyeColor.GREEN))
			return DyeColor.LIME;

		// White + Blue = Light Blue
		if (winmod$matches(a, b, DyeColor.WHITE, DyeColor.BLUE))
			return DyeColor.LIGHT_BLUE;

		// Blue + Green = Cyan
		if (winmod$matches(a, b, DyeColor.BLUE, DyeColor.GREEN))
			return DyeColor.CYAN;

		// Blue + Red = Purple
		if (winmod$matches(a, b, DyeColor.BLUE, DyeColor.RED))
			return DyeColor.PURPLE;

		// Purple + Pink = Magenta
		if (winmod$matches(a, b, DyeColor.PURPLE, DyeColor.PINK))
			return DyeColor.MAGENTA;

		// White + Red = Pink
		if (winmod$matches(a, b, DyeColor.WHITE, DyeColor.RED))
			return DyeColor.PINK;

		// No recipe: inherit either parent's colour.
		return world.rand.nextBoolean() ? a : b;
	}

	@Unique
	private boolean winmod$matches(
		DyeColor a,
		DyeColor b,
		DyeColor first,
		DyeColor second
	) {
		return (a == first && b == second)
			|| (a == second && b == first);
	}

	@Override
	public void winmod$tickAge() {
		if (winmod$babyTicks > 0) {
			winmod$babyTicks--;

			if (winmod$babyTicks == 0) {
				winmod$setBabyState(false);

				winmod$parentA = null;
				winmod$parentB = null;
			}
		}

		if (winmod$cooldown > 0) {
			winmod$cooldown--;
		}
	}

	@Override
	public boolean winmod$isBaby() {
		MobAnimal self = (MobAnimal) (Object) this;

		return self.getEntityData().getByte(
			IBreedingAnimal.DATA_BABY
		) != 0;
	}

	@Unique
	private void winmod$setBabyState(boolean baby) {
		MobAnimal self = (MobAnimal) (Object) this;

		self.getEntityData().set(
			IBreedingAnimal.DATA_BABY,
			(byte) (baby ? 1 : 0)
		);
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void winmod$saveBreedingData(CompoundTag tag, CallbackInfo ci) {
		tag.putInt("WinmodBabyTicks", winmod$babyTicks);
		tag.putInt("WinmodLove", winmod$love);
		tag.putInt("WinmodCooldown", winmod$cooldown);
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void winmod$loadBreedingData(CompoundTag tag, CallbackInfo ci) {
		winmod$babyTicks = Math.max(0, tag.getInteger("WinmodBabyTicks"));
		winmod$setBabyState(winmod$babyTicks > 0);
		winmod$love = Math.max(0, tag.getInteger("WinmodLove"));
		winmod$cooldown = Math.max(0, tag.getInteger("WinmodCooldown"));

		// Reset temporary state.
		winmod$hasPartner = false;
		winmod$parentA = null;
		winmod$parentB = null;
		winmod$age = null;
		winmod$resetCourtship();
	}
}
