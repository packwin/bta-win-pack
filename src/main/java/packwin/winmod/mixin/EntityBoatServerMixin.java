package packwin.winmod.mixin;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.vehicle.EntityBoat;
import net.minecraft.core.net.packet.PacketSetRiding;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.world.World;
import net.minecraft.server.entity.player.PlayerServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import packwin.winmod.network.BoatSync;

@Mixin(value = EntityBoat.class, remap = false)
public abstract class EntityBoatServerMixin extends Entity
	implements BoatSync.Server {

	// Normal maximum boat speed is 0.8.
	// Allow a little additional movement for catching up.
	@Unique private static final double MOVEMENT_PER_TICK = 0.9;
	@Unique private static final double MAX_BURST_MOVEMENT = 1.6;
	@Unique private static final double MAX_MOVEMENT_BUDGET = 2.4;

	@Unique private static final double MAX_POSITION_ERROR = 6.0;
	@Unique private static final double POSITION_TOLERANCE = 0.125;

	@Unique private PlayerServer winmod$driver;
	@Unique private long winmod$session;
	@Unique private int winmod$lastSequence;
	@Unique private int winmod$quietTicks;

	@Unique private double winmod$lastReportedX;
	@Unique private double winmod$lastReportedZ;

	@Unique private BoatSync.Step winmod$latestStep;
	@Unique private double winmod$movementBudget;

	@Unique private boolean winmod$appliedMovement;
	@Unique private double winmod$expectedX;
	@Unique private double winmod$expectedZ;

	@Unique private int winmod$blockedTicks;
	@Unique private boolean winmod$dismountRequested;
	@Unique private String winmod$resetReason;

	protected EntityBoatServerMixin(World world) {
		super(world);
	}

	@Override
	public void winmod$beginSync(Entity rider, long session) {
		if (world.isClientSide || session == 0) return;
		if (!(rider instanceof PlayerServer player)) return;

		if (this.passenger != rider ||
			player.vehicle != (EntityBoat) (Object) this) {
			return;
		}

		if (winmod$driver != null) return;

		winmod$driver = player;
		winmod$session = session;
		winmod$lastSequence = 0;
		winmod$quietTicks = 0;

		winmod$lastReportedX = this.x;
		winmod$lastReportedZ = this.z;

		winmod$latestStep = null;
		winmod$movementBudget = 0.0;
		winmod$blockedTicks = 0;
		winmod$dismountRequested = false;
		winmod$resetReason = null;

		player.playerNetServerHandler.sendPacket(
			BoatSync.snapshot(
				BoatSync.READY,
				this,
				winmod$session
			)
		);

		System.out.println(
			"[WinMod] Started boat sync for " + player.username
		);
	}

	@Override
	public void winmod$receiveStep(
		Entity rider,
		long session,
		BoatSync.Step step
	) {
		if (winmod$driver != rider ||
			this.passenger != rider ||
			winmod$session != session ||
			winmod$dismountRequested ||
			winmod$resetReason != null) {
			return;
		}

		if (step.sequence() <= winmod$lastSequence) return;

		if (step.sequence() != winmod$lastSequence + 1) {
			winmod$resetReason = "Missing movement sample";
			return;
		}

		if (!Double.isFinite(step.x()) ||
			!Double.isFinite(step.z()) ||
			!Float.isFinite(step.yaw())) {
			winmod$resetReason = "Invalid coordinates";
			return;
		}

		if (Math.abs(step.x()) > 31999900.0 ||
			Math.abs(step.z()) > 31999900.0) {
			winmod$resetReason = "Outside world bounds";
			return;
		}

		double distance = Math.hypot(
			step.x() - winmod$lastReportedX,
			step.z() - winmod$lastReportedZ
		);

		if (distance > BoatSync.MAX_REPORTED_STEP) {
			winmod$resetReason = "Excessive movement distance";
			return;
		}

		winmod$lastReportedX = step.x();
		winmod$lastReportedZ = step.z();
		winmod$lastSequence = step.sequence();
		winmod$quietTicks = 0;

		// Replace the previous target instead of queuing samples.
		winmod$latestStep = step;
	}

	@Inject(method = "tick", at = @At("HEAD"))
	private void winmod$beforeServerTick(CallbackInfo ci) {
		winmod$appliedMovement = false;

		if (winmod$driver == null) return;

		if (this.passenger != winmod$driver ||
			winmod$driver.vehicle != (EntityBoat) (Object) this ||
			!winmod$driver.isAlive()) {

			winmod$finishSync("Rider detached");
			return;
		}

		winmod$movementBudget = Math.min(
			MAX_MOVEMENT_BUDGET,
			winmod$movementBudget + MOVEMENT_PER_TICK
		);

		if (++winmod$quietTicks > BoatSync.TIMEOUT_TICKS) {
			winmod$resetReason = "Movement timeout";
		}
	}

	@Inject(method = "boatMovement", at = @At("RETURN"))
	private void winmod$applyClientMovement(CallbackInfo ci) {
		if (world.isClientSide || winmod$driver == null) return;

		// Do not interfere with vanilla movement until the
		// first valid movement sample has actually arrived.
		if (winmod$latestStep == null) return;

		this.xd = 0.0;
		this.zd = 0.0;

		if (winmod$resetReason != null) return;

		double dx = winmod$latestStep.x() - this.x;
		double dz = winmod$latestStep.z() - this.z;

		double distance = Math.hypot(dx, dz);

		if (distance > MAX_POSITION_ERROR) {
			winmod$resetReason =
				"Excessive position error: " + distance;
			return;
		}

		double allowedMovement = Math.min(
			MAX_BURST_MOVEMENT,
			winmod$movementBudget
		);

		// Catch up gradually if multiple samples arrived
		// since the previous server tick.
		if (distance > allowedMovement && distance > 0.0) {
			double scale = allowedMovement / distance;

			dx *= scale;
			dz *= scale;
		}

		int minX = (int) Math.floor(
			Math.min(this.bb.minX, this.bb.minX + dx)
		) - 1;

		int minZ = (int) Math.floor(
			Math.min(this.bb.minZ, this.bb.minZ + dz)
		) - 1;

		int maxX = (int) Math.floor(
			Math.max(this.bb.maxX, this.bb.maxX + dx)
		) + 1;

		int maxZ = (int) Math.floor(
			Math.max(this.bb.maxZ, this.bb.maxZ + dz)
		) + 1;

		if (!world.areBlocksLoaded(
			minX, 0, minZ,
			maxX, world.getHeightBlocks() - 1, maxZ
		)) {
			winmod$resetReason = "Movement into unloaded chunks";
			return;
		}

		winmod$expectedX = this.x + dx;
		winmod$expectedZ = this.z + dz;
		winmod$appliedMovement = true;

		winmod$movementBudget = Math.max(
			0.0,
			winmod$movementBudget - Math.hypot(dx, dz)
		);

		this.xd = dx;
		this.zd = dz;
		this.yRot = MathHelper.normalizeRotation(
			winmod$latestStep.yaw()
		);

		// Vertical movement remains server-controlled.
	}

	@Inject(method = "tick", at = @At("RETURN"))
	private void winmod$afterServerTick(CallbackInfo ci) {
		if (winmod$driver == null) return;

		if (winmod$appliedMovement) {
			double error = Math.hypot(
				this.x - winmod$expectedX,
				this.z - winmod$expectedZ
			);

			// Don't reset synchronisation because of one
			// isolated collision or small movement discrepancy.
			if (error > POSITION_TOLERANCE) {
				winmod$blockedTicks++;

				if (winmod$blockedTicks >= 4) {
					winmod$resetReason =
						"Persistent collision mismatch: " + error;
				}
			} else {
				winmod$blockedTicks = 0;
			}
		}

		if (winmod$dismountRequested) {
			double remaining = winmod$getRemainingDistance();

			if (remaining <= POSITION_TOLERANCE ||
				winmod$resetReason != null) {

				winmod$dismount();
				return;
			}
		}

		if (winmod$resetReason != null) {
			winmod$finishSync(winmod$resetReason);
		}
	}

	@Unique
	private double winmod$getRemainingDistance() {
		if (winmod$latestStep == null) return 0.0;

		return Math.hypot(
			winmod$latestStep.x() - this.x,
			winmod$latestStep.z() - this.z
		);
	}

	@Override
	public boolean winmod$requestDismount(Entity rider) {
		if (winmod$driver != rider ||
			this.passenger != rider) {
			return false;
		}

		winmod$dismountRequested = true;
		return true;
	}

	@Unique
	private void winmod$dismount() {
		PlayerServer rider = winmod$driver;

		if (rider == null) return;

		System.out.println(
			"[WinMod] Dismount position error: "
				+ winmod$getRemainingDistance()
		);

		String reason = winmod$resetReason == null
			? "Dismounted"
			: "Dismounted (" + winmod$resetReason + ")";

		winmod$finishSync(reason);

		if (this.passenger == rider) {
			((EntityBoat) (Object) this).ejectRider();

			rider.playerNetServerHandler.sendPacket(
				new PacketSetRiding(rider, (Entity) null)
			);

			rider.playerNetServerHandler.teleportAndRotate(
				rider.x,
				rider.y,
				rider.z,
				rider.yRot,
				rider.xRot
			);
		}
	}

	@Unique
	private void winmod$finishSync(String reason) {
		if (winmod$driver != null) {
			System.out.println(
				"[WinMod] Boat sync ended: " + reason
			);

			if (!winmod$driver.playerNetServerHandler.connectionClosed) {
				winmod$driver.playerNetServerHandler.sendPacket(
					BoatSync.snapshot(
						BoatSync.END,
						this,
						winmod$session
					)
				);
			}
		}

		winmod$driver = null;
		winmod$session = 0;
		winmod$latestStep = null;
		winmod$movementBudget = 0.0;
		winmod$blockedTicks = 0;
		winmod$appliedMovement = false;
		winmod$dismountRequested = false;
		winmod$resetReason = null;
	}
}
