package packwin.winmod.mixin;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.block.entity.TileEntityBasket;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(TileEntityBasket.class)
public abstract class TileEntityBasketMixin implements Container {

	@Shadow
	@Final
	private Object2IntMap<Object> contents;

	@Shadow
	public abstract int getMaxUnits();

	@Invoker("updateNumUnits")
	protected abstract void winmod$updateNumUnits();

	@Invoker("importItemStack")
	protected abstract boolean winmod$importItemStack(ItemStack stack);

	/**
	 * Finds which basket entry occupies a particular virtual slot.
	 * Each item in an entry's count occupies one slot.
	 */
	@Unique
	private Object winmod$getEntryAt(int slot) {
		if (slot < 0 || slot >= getContainerSize()) return null;

		int currentSlot = 0;

		for (Object2IntMap.Entry<Object> entry : contents.object2IntEntrySet()) {
			int count = entry.getIntValue();

			if (slot < currentSlot + count) {
				return entry.getKey();
			}

			currentSlot += count;
		}

		return null;
	}

	@Override
	public int getContainerSize() {
		return getMaxUnits();
	}

	@Override
	public ItemStack getItem(int slot) {
		Object entry = winmod$getEntryAt(slot);
		if (entry == null) return null;

		TileEntityBasketEntryAccessor accessor =
			(TileEntityBasketEntryAccessor) entry;

		return new ItemStack(
			accessor.winmod$getId(),
			1,
			accessor.winmod$getMetadata(),
			accessor.winmod$getTag()
		);
	}

	@Override
	public ItemStack removeItem(int slot, int count) {
		if (count <= 0) return null;

		ItemStack result = getItem(slot);
		if (result == null) return null;

		setItem(slot, null);
		return result;
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		if (slot < 0 || slot >= getContainerSize()) return;

		Object oldEntry = winmod$getEntryAt(slot);

		// Remove the item currently occupying this slot.
		if (oldEntry != null) {
			int oldCount = contents.getInt(oldEntry);

			if (oldCount <= 1) {
				contents.removeInt(oldEntry);
			} else {
				contents.put(oldEntry, oldCount - 1);
			}

			// Recalculate capacity before potentially inserting another item.
			winmod$updateNumUnits();
		}

		// Insert one item into the basket, if a replacement was supplied.
		if (stack != null && stack.stackSize > 0) {
			ItemStack single = stack.copy();
			single.stackSize = 1;

			winmod$importItemStack(single);
			winmod$updateNumUnits();
		}
	}

	@Override
	public String getNameTranslationKey() {
		return "container.basket";
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public void sort() {
		// No sorting needed for the basket.
	}
}
