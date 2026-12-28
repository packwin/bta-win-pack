package packwin.winmod.beacon;

import org.jetbrains.annotations.NotNull;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.sound.SoundCategory;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.enums.EnumDropCause;

import packwin.winmod.WMBlocks;

public class BlockLogicBeacon extends BlockLogic {
	public BlockLogicBeacon(Block<?> block, Material material) {
		super(block, material);
		block.withEntity(TileEntityBeacon::new);
	}

	@Override
	public void onPlacedByWorld(@NotNull World world, @NotNull TilePosc pos) {
		super.onPlacedByWorld(world, pos);
		BeaconStore.add(world, pos.x(), pos.y(), pos.z());
	}

	@Override
	public void onRemoved(@NotNull World world, @NotNull TilePosc pos, int data) {
		BeaconStore.remove(world, pos.x(), pos.y(), pos.z());
		super.onRemoved(world, pos, data);
	}

	@Override
	public boolean onInteracted(@NotNull World world, @NotNull TilePosc pos, Player player, Side side, double xHit, double yHit) {
		ItemStack held = player.getCurrentEquippedItem();
		if (held == null || !held.getItem().equals(Items.DIAMOND)) return false;

		if (!world.isClientSide) {
			if (!BeaconStore.upgrade(world, pos.x(), pos.y(), pos.z())) {
				world.playSoundEffect(null, SoundCategory.WORLD_SOUNDS,
					pos.x() + 0.5, pos.y() + 0.5, pos.z() + 0.5, "random.drr", 0.5F, 1.5F);
				return false;
			}

			held.consumeItem(player);
			world.playSoundEffect(null, SoundCategory.WORLD_SOUNDS,
				pos.x() + 0.5, pos.y() + 0.5, pos.z() + 0.5, "note.celesta", 0.5F, 1.5F);
		}
		return true;
	}

	@Override
	public ItemStack[] getBreakResult(@NotNull World world, @NotNull EnumDropCause cause, int data, TileEntity tile) {
		ItemStack stack = new ItemStack(WMBlocks.BEACON);
		if (tile instanceof TileEntityBeacon beacon && beacon.radius > BeaconConfig.RADIUS) {
			stack.getData().putInt("BeaconRadius", beacon.radius);
		}
		return new ItemStack[]{stack};
	}

	@Override
	public void onPlacedByMob(World world, @NotNull TilePosc pos, @NotNull Side side, @NotNull Mob mob, double x, double y) {
		if (world.isClientSide || !(mob instanceof Player player)) return;

		ItemStack held = player.getCurrentEquippedItem();
		if (held == null) return;

		int radius = held.getData().getIntegerOrDefault("BeaconRadius", 0);
		if (radius > 0) BeaconStore.setRadius(world, pos.x(), pos.y(), pos.z(), radius);
	}
}
