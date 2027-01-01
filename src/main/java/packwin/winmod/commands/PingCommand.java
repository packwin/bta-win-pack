package packwin.winmod.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentTypeString;
import com.mojang.brigadier.builder.ArgumentBuilderLiteral;
import com.mojang.brigadier.builder.ArgumentBuilderRequired;
import net.minecraft.core.net.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.player.PlayerServer;
import packwin.winmod.network.IPingHandler;

import java.util.Locale;

public final class PingCommand {

	private PingCommand() {}

	public static void register(
		CommandDispatcher<CommandSource> dispatcher
	) {
		dispatcher.register(
			ArgumentBuilderLiteral
				.<CommandSource>literal("ping")

				// /ping
				.executes(context -> {
					CommandSource source = context.getSource();

					if (source.getSender() instanceof PlayerServer player) {
						ping(source, player);
						return 1;
					}

					return pingAll(source);
				})

				// /ping all
				.then(
					ArgumentBuilderLiteral
						.<CommandSource>literal("all")
						.executes(context ->
							pingAll(context.getSource())
						)
				)

				// /ping <player>
				.then(
					ArgumentBuilderRequired
						.<CommandSource, String>argument(
							"player",
							ArgumentTypeString.word()
						)
						.suggests((context, builder) -> {
							String remaining = builder
								.getRemaining()
								.toLowerCase(Locale.ROOT);

							for (String username :
								context.getSource().getPlayerUsernames()) {

								if (username.toLowerCase(Locale.ROOT)
									.startsWith(remaining)) {
									builder.suggest(username);
								}
							}

							return builder.buildFuture();
						})
						.executes(context ->
							pingPlayer(
								context.getSource(),
								ArgumentTypeString.getString(
									context, "player"
								)
							)
						)
				)
		);
	}

	private static void ping(
		CommandSource source,
		PlayerServer player
	) {
		IPingHandler handler =
			(IPingHandler) player.playerNetServerHandler;

		handler.winmod$requestPing(source);
	}

	private static int pingAll(CommandSource source) {
		int count = 0;

		for (PlayerServer player :
			MinecraftServer.getInstance().playerList.playerEntities) {

			ping(source, player);
			count++;
		}

		if (count == 0) {
			source.sendMessage("No players online.");
		}

		return count;
	}

	private static int pingPlayer(
		CommandSource source,
		String username
	) {
		for (PlayerServer player :
			MinecraftServer.getInstance().playerList.playerEntities) {

			if (player.username.equalsIgnoreCase(username)) {
				ping(source, player);
				return 1;
			}
		}

		source.sendMessage("Player not found: " + username);
		return 0;
	}
}
