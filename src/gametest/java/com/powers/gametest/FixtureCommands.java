package com.powers.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseContext;

/** Parse with the current server's permissions and collect real command results on the game thread. */
public final class FixtureCommands {
	private FixtureCommands() {
	}

	static void parse(String command, CommandSourceStack source) throws CommandSyntaxException {
		source.getServer().getCommands().parseBox().parse(command, ParseContext.of(source)).unpack();
	}

	public static int execute(String command, CommandSourceStack source) throws CommandSyntaxException {
		parse(command, source);
		boolean[] succeeded = {false};
		var observer = source.withCallback((success, value) -> {
			// Commands such as "profile status" validly return zero when inactive.
			succeeded[0] |= success;
		});
		source.getServer().getCommands().performPrefixedCommand(observer, command);
		return succeeded[0] ? 1 : 0;
	}
}
