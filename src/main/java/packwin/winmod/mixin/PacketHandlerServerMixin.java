package packwin.winmod.mixin;

import net.minecraft.core.entity.vehicle.EntityBoat;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.net.packet.PacketUpdatePlayerState;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.handler.PacketHandlerServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import packwin.winmod.network.BoatSync;

import java.nio.ByteBuffer;

@Mixin(value = PacketHandlerServer.class, remap = false)
public abstract class PacketHandlerServerMixin {

	@Shadow private PlayerServer playerEntity;

	@Shadow
	public abstract boolean canInteract();

	@Inject(
		method = "handleCustomPayload",
		at = @At("HEAD"),
		cancellable = true
	)
	private void winmod$handleBoatPayload(
		PacketCustomPayload packet,
		CallbackInfo ci
	) {
		boolean start = BoatSync.START.equals(packet.channel);
		boolean step = BoatSync.STEP.equals(packet.channel);

		if (!start && !step) return;

		if (step && packet.data != null && packet.data.length >= 16) {
			int sequence = ByteBuffer.wrap(packet.data).getInt(12);

			if (sequence == 1) {
				System.out.println(
					"[WinMod] Received first boat movement packet"
						+ ", length=" + packet.data.length
						+ ", canInteract=" + this.canInteract()
				);
			}
		}

		ci.cancel();

		if (!this.canInteract()) return;

		if (!(playerEntity.vehicle instanceof EntityBoat boat)) return;

		int expectedLength = start ? 12 : 36;

		if (packet.data == null ||
			packet.data.length != expectedLength) {
			return;
		}

		ByteBuffer buffer = ByteBuffer.wrap(packet.data);

		int entityId = buffer.getInt();
		long session = buffer.getLong();

		if (entityId != boat.id) return;

		BoatSync.Server sync = (BoatSync.Server) boat;

		if (start) {
			sync.winmod$beginSync(playerEntity, session);
		} else {
			sync.winmod$receiveStep(
				playerEntity,
				session,
				new BoatSync.Step(
					buffer.getInt(),
					buffer.getDouble(),
					buffer.getDouble(),
					buffer.getFloat()
				)
			);
		}
	}

	@Inject(
		method = "handleUpdatePlayerState",
		at = @At("HEAD"),
		cancellable = true
	)
	private void winmod$handleBoatDismount(
		PacketUpdatePlayerState packet,
		CallbackInfo ci
	) {
		if (packet.state != 1 || !playerEntity.isAlive()) return;

		if (!(playerEntity.vehicle instanceof EntityBoat boat)) return;

		if (((BoatSync.Server) boat)
			.winmod$requestDismount(playerEntity)) {

			playerEntity.setSneaking(true);
			ci.cancel();
		}
	}
}
