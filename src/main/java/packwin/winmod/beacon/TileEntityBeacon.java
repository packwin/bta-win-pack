package packwin.winmod.beacon;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.entity.TileEntity;
import packwin.winmod.WMBlocks;
import org.jetbrains.annotations.NotNull;

/** Registers beacons that are not in the saved list yet. */
public class TileEntityBeacon extends TileEntity {
	private boolean registered;
	public int radius;

	@Override
	public void tick() {
		super.tick();

		if (worldObj != null && worldObj.getWorldTime() % 5 == 0) {
			worldObj.spawnParticle(
				"winmod_beacon_splash",
				tilePos.x() + 0.2 + worldObj.rand.nextDouble() * 0.6,
				tilePos.y() + 1.1,
				tilePos.z() + 0.2 + worldObj.rand.nextDouble() * 0.6,
				0.0,
				0.0,
				0.0,
				0,
				false
			);
		}
		if (worldObj == null || worldObj.isClientSide) return;
		if (worldObj.getBlockType(tilePos) != WMBlocks.beacon) return;

		BeaconStore.add(worldObj, tilePos.x(), tilePos.y(), tilePos.z()); // only adds if missing
		radius = BeaconStore.getRadius(worldObj, tilePos.x(), tilePos.y(), tilePos.z());
	}

	@Override
	public void readAdditionalData(@NotNull CompoundTag tag) {}

	@Override
	public void writeAdditionalData(@NotNull CompoundTag tag) {}


}
