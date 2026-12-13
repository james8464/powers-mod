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
		int[] result = {0};
		var observer = source.withCallback((success, value) -> {
			if (success) result[0] += value;
		});
		source.getServer().getCommands().performPrefixedCommand(observer, command);
		return result[0];
	}
}
