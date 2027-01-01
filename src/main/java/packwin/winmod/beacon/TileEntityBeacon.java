package packwin.winmod.beacon;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.entity.TileEntity;
import packwin.winmod.WMBlocks;
import org.jetbrains.annotations.NotNull;

public class TileEntityBeacon extends TileEntity {
	public int radius;

	@Override
	public void tick() {
		super.tick();

		if (worldObj == null) return;

		// Ensure the beacon still exists before doing anything.
		if (worldObj.getBlockType(tilePos) != WMBlocks.BEACON) {
			BeaconStore.remove(
				worldObj,
				tilePos.x(),
				tilePos.y(),
				tilePos.z()
			);
			return;
		}

		// Beacon particles.
		if (worldObj.getWorldTime() % 5 == 0) {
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

		// Server-side beacon mechanics.
		if (worldObj.isClientSide) return;

		BeaconStore.add(
			worldObj,
			tilePos.x(),
			tilePos.y(),
			tilePos.z()
		);

		radius = BeaconStore.getRadius(
			worldObj,
			tilePos.x(),
			tilePos.y(),
			tilePos.z()
		);
	}

	@Override
	public void readAdditionalData(@NotNull CompoundTag tag) {}

	@Override
	public void writeAdditionalData(@NotNull CompoundTag tag) {}
}
