package packwin.winmod.seavent;

import com.mojang.nbt.tags.CompoundTag;

import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.pos.TilePos;

import org.jetbrains.annotations.NotNull;
import org.joml.primitives.AABBd;

import packwin.winmod.WMBlocks;

public class TileEntitySeaVent extends TileEntity {

	public static final int MAX_HEIGHT = 12;
	public static final double LIFT_STRENGTH = 0.06;
	public static final double MAX_UPWARD_SPEED = 0.3;

	private static final int SCAN_INTERVAL = 10;

	private int columnHeight = 0;
	private int scanTimer = 0;

	@Override
	public void tick() {
		super.tick();

		if (worldObj == null) return;
		if (worldObj.getBlockType(tilePos) != WMBlocks.SEA_VENT) return;

		if (scanTimer-- <= 0) {
			columnHeight = calculateColumnHeight();
			scanTimer = SCAN_INTERVAL - 1;
		}

		if (columnHeight <= 0) return;

		spawnParticles();

		if (!worldObj.isClientSide) {
			pushEntities();
		}
	}

	private int calculateColumnHeight() {
		TilePos pos = new TilePos();

		for (int i = 1; i <= MAX_HEIGHT; i++) {
			pos.set(
				tilePos.x(),
				tilePos.y() + i,
				tilePos.z()
			);

			if (!pos.inBounds(worldObj)) {
				return i - 1;
			}

			if (!worldObj.getBlockType(pos).hasTag(BlockTags.IS_WATER)) {
				return i - 1;
			}
		}

		return MAX_HEIGHT;
	}

	private void spawnParticles() {
		if (worldObj.getWorldTime() % 2 != 0) return;

		for (int i = 0; i < 3; i++) {
			worldObj.spawnParticle(
				"winmod_seavent_bubble",
				tilePos.x() + 0.2 + worldObj.rand.nextDouble() * 0.6,
				tilePos.y() + 1.05,
				tilePos.z() + 0.2 + worldObj.rand.nextDouble() * 0.6,
				0.0,
				0.15,
				0.0,
				worldObj.dimension.id,
				false
			);
		}
	}

	private void pushEntities() {
		AABBd area = new AABBd(
			tilePos.x(),
			tilePos.y() + 1,
			tilePos.z(),
			tilePos.x() + 1,
			tilePos.y() + 1 + columnHeight,
			tilePos.z() + 1
		);

		for (Entity entity : worldObj.getEntitiesWithinAABB(
			Entity.class, area
		)) {
			// Players are handled by PlayerLocalMixin.
			if (entity instanceof Player) continue;

			if (entity.removed) continue;
			if (entity.hasNoPhysics()) continue;
			if (!entity.isInWater()) continue;

			if (entity.yd < MAX_UPWARD_SPEED) {
				double lift = Math.min(
					LIFT_STRENGTH,
					MAX_UPWARD_SPEED - entity.yd
				);

				entity.push(0.0, lift, 0.0);
			}
		}
	}

	@Override
	public void readAdditionalData(@NotNull CompoundTag tag) {}

	@Override
	public void writeAdditionalData(@NotNull CompoundTag tag) {}
}
