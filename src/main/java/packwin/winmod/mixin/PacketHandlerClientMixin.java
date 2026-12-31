package packwin.winmod.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.vehicle.EntityBoat;
import net.minecraft.core.net.packet.PacketCustomPayload;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import packwin.winmod.network.BoatSync;

import java.nio.ByteBuffer;

@Mixin(value = PacketHandlerClient.class, remap = false)
public abstract class PacketHandlerClientMixin {

	@Shadow @Final private Minecraft mc;

	@Shadow
	protected abstract Entity getEntityByID(int id);

	@Inject(
		method = "handleCustomPayload",
		at = @At("HEAD"),
		cancellable = true
	)
	private void winmod$handleBoatSnapshot(
		PacketCustomPayload packet,
		CallbackInfo ci
	) {
		boolean ready = BoatSync.READY.equals(packet.channel);
		boolean end = BoatSync.END.equals(packet.channel);

		if (!ready && !end) return;

		ci.cancel();

		if (mc.thePlayer == null || mc.currentWorld == null) return;

		if (packet.data == null || packet.data.length != 64) return;

		ByteBuffer buffer = ByteBuffer.wrap(packet.data);

		int entityId = buffer.getInt();
		long session = buffer.getLong();

		Entity entity = this.getEntityByID(entityId);

		if (!(entity instanceof EntityBoat boat)) return;

		BoatSync.Snapshot snapshot = BoatSync.readSnapshot(buffer);

		((BoatSync.Client) boat).winmod$receiveSnapshot(
			session,
			snapshot,
			ready
		);
	}
}
