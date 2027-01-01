package packwin.winmod.mixin;

import net.minecraft.core.entity.vehicle.EntityBoat;
import net.minecraft.core.net.command.CommandSource;
import net.minecraft.core.net.packet.Packet;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.net.packet.PacketUpdatePlayerState;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.handler.PacketHandlerServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import packwin.winmod.network.BoatSync;
import packwin.winmod.network.IPingHandler;
import packwin.winmod.network.PingProtocol;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Mixin(value = PacketHandlerServer.class, remap = false)
public abstract class PacketHandlerServerMixin implements IPingHandler {

	@Unique
	private static final long winmod$PING_TIMEOUT = TimeUnit.SECONDS.toNanos(5);
	@Unique
	private final List<CommandSource> winmod$pingRequesters = new ArrayList<>();
	@Shadow
	public boolean connectionClosed;
	@Shadow
	private PlayerServer playerEntity;

	// ========================================
	// Ping fields
	// ========================================
	@Unique
	private long winmod$pingStarted;
	@Unique
	private long winmod$pingNonce;
	@Unique
	private boolean winmod$pingPending;

	@Shadow
	public abstract boolean canInteract();

	@Shadow
	public abstract void sendPacket(Packet packet);

	// ========================================
	// Ping functionality
	// ========================================

	@Override
	public void winmod$requestPing(CommandSource source) {

		if (connectionClosed) {
			source.sendMessage(playerEntity.username + ": Disconnected");
			return;
		}

		if (winmod$pingPending) {
			if (!winmod$pingRequesters.contains(source)) {
				winmod$pingRequesters.add(source);
			}
			return;
		}

		winmod$pingRequesters.add(source);

		winmod$pingNonce = ThreadLocalRandom.current().nextLong();

		byte[] payload = ByteBuffer.allocate(PingProtocol.PAYLOAD_SIZE).putLong(winmod$pingNonce).array();

		winmod$pingStarted = System.nanoTime();
		winmod$pingPending = true;

		this.sendPacket(new PacketCustomPayload(PingProtocol.PING, payload));
	}

	@Inject(method = "handleCustomPayload", at = @At("HEAD"), cancellable = true)
	private void winmod$handlePong(PacketCustomPayload packet, CallbackInfo ci) {
		if (!PingProtocol.PONG.equals(packet.channel)) return;

		ci.cancel();

		if (!winmod$pingPending || packet.data == null || packet.data.length != PingProtocol.PAYLOAD_SIZE) {
			return;
		}

		long nonce = ByteBuffer.wrap(packet.data).getLong();

		if (nonce != winmod$pingNonce) return;

		long elapsed = System.nanoTime() - winmod$pingStarted;

		if (elapsed >= winmod$PING_TIMEOUT) {
			winmod$finishPing(playerEntity.username + ": Timed out");
			return;
		}

		long ping = TimeUnit.NANOSECONDS.toMillis(elapsed);

		winmod$finishPing(playerEntity.username + ": " + ping + " ms");
	}

	@Inject(method = "handlePackets", at = @At("TAIL"))
	private void winmod$checkPingTimeout(CallbackInfo ci) {

		if (!winmod$pingPending) return;

		if (System.nanoTime() - winmod$pingStarted >= winmod$PING_TIMEOUT) {

			winmod$finishPing(playerEntity.username + ": Timed out");
		}
	}

	@Inject(method = {"kickPlayer", "handleErrorMessage"}, at = @At("HEAD"))
	private void winmod$handlePingDisconnect(CallbackInfo ci) {

		if (winmod$pingPending) {
			winmod$finishPing(playerEntity.username + ": Disconnected");
		}
	}

	@Unique
	private void winmod$finishPing(String message) {

		winmod$pingPending = false;

		List<CommandSource> requesters = new ArrayList<>(winmod$pingRequesters);

		winmod$pingRequesters.clear();

		for (CommandSource source : requesters) {

			if (source.getSender() instanceof PlayerServer player) {
				if (player.playerNetServerHandler == null || player.playerNetServerHandler.connectionClosed) {
					continue;
				}
			}

			source.sendMessage(message);
		}
	}

	// ========================================
	// Boat synchronisation
	// ========================================

	@Inject(method = "handleCustomPayload", at = @At("HEAD"), cancellable = true)
	private void winmod$handleBoatPayload(PacketCustomPayload packet, CallbackInfo ci) {
		boolean start = BoatSync.START.equals(packet.channel);
		boolean step = BoatSync.STEP.equals(packet.channel);

		if (!start && !step) return;

		if (step && packet.data != null && packet.data.length >= 16) {
			int sequence = ByteBuffer.wrap(packet.data).getInt(12);

			if (sequence == 1) {
				System.out.println("[WinMod] Received first boat movement packet" + ", length=" + packet.data.length + ", canInteract=" + this.canInteract());
			}
		}

		ci.cancel();

		if (!this.canInteract()) return;

		if (!(playerEntity.vehicle instanceof EntityBoat boat)) return;

		int expectedLength = start ? 12 : 36;

		if (packet.data == null || packet.data.length != expectedLength) {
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
			sync.winmod$receiveStep(playerEntity, session, new BoatSync.Step(buffer.getInt(), buffer.getDouble(), buffer.getDouble(), buffer.getFloat()));
		}
	}

	@Inject(method = "handleUpdatePlayerState", at = @At("HEAD"), cancellable = true)
	private void winmod$handleBoatDismount(PacketUpdatePlayerState packet, CallbackInfo ci) {
		if (packet.state != 1 || !playerEntity.isAlive()) return;

		if (!(playerEntity.vehicle instanceof EntityBoat boat)) return;

		if (((BoatSync.Server) boat).winmod$requestDismount(playerEntity)) {

			playerEntity.setSneaking(true);
			ci.cancel();
		}
	}
}
