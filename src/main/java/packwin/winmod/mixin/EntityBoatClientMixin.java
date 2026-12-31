package packwin.winmod.mixin;

import net.minecraft.client.entity.player.PlayerLocalMultiplayer;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.vehicle.EntityBoat;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import packwin.winmod.network.BoatSync;

import java.util.concurrent.ThreadLocalRandom;

@Mixin(value = EntityBoat.class, remap = false)
public abstract class EntityBoatClientMixin extends Entity
	implements BoatSync.Client {

	@Shadow private double lerpX;
	@Shadow private double lerpZ;
	@Shadow private int lerpTicks;

	@Unique private boolean winmod$hadLocalRider;
	@Unique private boolean winmod$syncActive;
	@Unique private long winmod$session;
	@Unique private int winmod$sequence;
	@Unique private int winmod$handshakeCooldown;

	protected EntityBoatClientMixin(World world) {
		super(world);
	}

	@Inject(method = "tick", at = @At("HEAD"))
	private void winmod$beforeBoatTick(CallbackInfo ci) {
		if (!world.isClientSide) return;

		if (!(passenger instanceof PlayerLocalMultiplayer player)) {
			winmod$syncActive = false;
			winmod$hadLocalRider = false;
			return;
		}

		if (!winmod$hadLocalRider) {
			winmod$hadLocalRider = true;
			winmod$syncActive = false;
			winmod$sequence = 0;
			winmod$handshakeCooldown = 0;

			do {
				winmod$session =
					ThreadLocalRandom.current().nextLong();
			} while (winmod$session == 0);
		}

		if (!winmod$syncActive) {
			if (winmod$handshakeCooldown-- <= 0) {
				player.sendQueue.addToSendQueue(
					BoatSync.start(this.id, winmod$session)
				);

				winmod$handshakeCooldown = 20;
			}

			return;
		}

		// Retain vertical interpolation, but prevent the server's
		// older horizontal position from pulling the boat backwards.
		if (lerpTicks > 0) {
			lerpX = this.x;
			lerpZ = this.z;
		}
	}

	@Inject(method = "tick", at = @At("RETURN"))
	private void winmod$afterBoatTick(CallbackInfo ci) {
		if (!world.isClientSide || !winmod$syncActive) return;

		if (!(passenger instanceof PlayerLocalMultiplayer player)) {
			return;
		}

		int sequence = ++winmod$sequence;

		if (sequence == 1) {
			System.out.println("[WinMod] Sending first boat movement sample");
		}

		player.sendQueue.addToSendQueue(
			BoatSync.step(this, winmod$session, sequence)
		);
	}

	@Override
	public void winmod$receiveSnapshot(
		long session,
		BoatSync.Snapshot snapshot,
		boolean ready
	) {
		if (session != winmod$session) return;

		if (ready &&
			!(passenger instanceof PlayerLocalMultiplayer)) {
			return;
		}

		if (passenger != null &&
			!(passenger instanceof PlayerLocalMultiplayer)) {
			return;
		}

		this.setPos(snapshot.x(), snapshot.y(), snapshot.z());
		this.setRot(snapshot.yaw(), 0.0F);

		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;
		this.yRotO = this.yRot;

		this.xd = snapshot.xd();
		this.yd = snapshot.yd();
		this.zd = snapshot.zd();

		lerpTicks = 0;

		winmod$syncActive = ready;

		if (ready) {
			winmod$sequence = 0;
			System.out.println("[WinMod] Boat sync active");
		} else {
			winmod$hadLocalRider = false;
			System.out.println("[WinMod] Boat sync ended");
		}
	}
}
