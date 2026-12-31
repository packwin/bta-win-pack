package packwin.winmod.network;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.net.packet.PacketCustomPayload;

import java.nio.ByteBuffer;

public final class BoatSync {
	public static final String START = "WM:BoatStart";
	public static final String READY = "WM:BoatReady";
	public static final String STEP = "WM:BoatStep";
	public static final String END = "WM:BoatEnd";

	public static final double MAX_REPORTED_STEP = 0.85;
	public static final double MAX_SERVER_STEP = 0.90;

	public static final int MAX_QUEUE_SIZE = 8;
	public static final int TIMEOUT_TICKS = 40;

	private BoatSync() {}

	public record Step(
		int sequence,
		double x,
		double z,
		float yaw
	) {}

	public record Snapshot(
		double x,
		double y,
		double z,
		float yaw,
		double xd,
		double yd,
		double zd
	) {}

	public static PacketCustomPayload start(int id, long session) {
		return new PacketCustomPayload(
			START,
			ByteBuffer.allocate(12)
				.putInt(id)
				.putLong(session)
				.array()
		);
	}

	public static PacketCustomPayload step(
		Entity boat,
		long session,
		int sequence
	) {
		return new PacketCustomPayload(
			STEP,
			ByteBuffer.allocate(36)
				.putInt(boat.id)
				.putLong(session)
				.putInt(sequence)
				.putDouble(boat.x)
				.putDouble(boat.z)
				.putFloat(boat.yRot)
				.array()
		);
	}

	public static PacketCustomPayload snapshot(
		String channel,
		Entity boat,
		long session
	) {
		return new PacketCustomPayload(
			channel,
			ByteBuffer.allocate(64)
				.putInt(boat.id)
				.putLong(session)
				.putDouble(boat.x)
				.putDouble(boat.y)
				.putDouble(boat.z)
				.putFloat(boat.yRot)
				.putDouble(boat.xd)
				.putDouble(boat.yd)
				.putDouble(boat.zd)
				.array()
		);
	}

	public static Snapshot readSnapshot(ByteBuffer buffer) {
		return new Snapshot(
			buffer.getDouble(),
			buffer.getDouble(),
			buffer.getDouble(),
			buffer.getFloat(),
			buffer.getDouble(),
			buffer.getDouble(),
			buffer.getDouble()
		);
	}

	public interface Client {
		void winmod$receiveSnapshot(
			long session,
			Snapshot snapshot,
			boolean ready
		);
	}

	public interface Server {
		void winmod$beginSync(Entity rider, long session);

		void winmod$receiveStep(
			Entity rider,
			long session,
			Step step
		);

		boolean winmod$requestDismount(Entity rider);
	}
}
