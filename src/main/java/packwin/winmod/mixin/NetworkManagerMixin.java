package packwin.winmod.mixin;

import net.minecraft.core.net.NetworkManager;
import net.minecraft.core.net.handler.PacketHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.net.Socket;
import java.net.SocketException;

@Mixin(value = NetworkManager.class, remap = false)
public abstract class NetworkManagerMixin {

	@Inject(
		method = "<init>(Ljava/net/Socket;Ljava/lang/String;Lnet/minecraft/core/net/handler/PacketHandler;IZ)V",
		at = @At(
			value = "INVOKE",
			target = "Ljava/net/Socket;getInputStream()Ljava/io/InputStream;",
			shift = At.Shift.BEFORE
		)
	)
	private void winmod$disableNagle(
		Socket socket,
		String name,
		PacketHandler handler,
		int incomingThroughput,
		boolean silent,
		CallbackInfo ci
	) {
		try {
			socket.setTcpNoDelay(true);

			System.out.println(
				"[WinMod] TCP_NODELAY enabled: "
					+ socket.getTcpNoDelay()
			);
		} catch (SocketException e) {
			System.err.println(
				"[WinMod] Failed to enable TCP_NODELAY: "
					+ e.getMessage()
			);
		}
	}
}
