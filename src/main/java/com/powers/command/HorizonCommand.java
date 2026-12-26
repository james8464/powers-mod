package com.powers.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.powers.audit.OperatorAuditAction;
import com.powers.audit.OperatorAuditResult;
import com.powers.power.rites.HorizonSavedData;
import com.powers.power.rites.OrbitArts;
import com.powers.power.rites.OrbitMotion;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.UUID;

/** Administrative inspection and recovery, including disconnected owners. */
final class HorizonCommand {
	private HorizonCommand() {}

	static LiteralArgumentBuilder<CommandSourceStack> commands() {
		return Commands.literal("horizon").requires(PermissionNodes.require("ruin", false))
				.then(Commands.literal("list").executes(ctx -> list(ctx.getSource())))
				.then(Commands.literal("clear").then(Commands.argument("id", StringArgument.word())
						.executes(ctx -> clear(ctx.getSource(), StringArgument.getString(ctx, "id")))));
	}

	private static int list(CommandSourceStack source) {
		var wells = HorizonSavedData.get(source.getServer()).wells();
		if (wells.isEmpty()) source.sendSuccess(() -> Component.literal("No open horizons."), false);
		for (var well : wells) {
			var owner = source.getServer().getPlayerList().getPlayer(well.caster());
			String name = owner == null ? well.caster().toString() : owner.getScoreboardName();
			source.sendSuccess(() -> Component.literal(well.id() + " · " + name + " · "
					+ well.dimension().identifier() + " " + BlockPos.containing(well.center()).toShortString()
					+ " · stage " + (1 + OrbitMotion.stage(well.age()))
					+ " · " + well.remaining() + " resistance left")
					.withStyle(style -> style.withClickEvent(new net.minecraft.network.chat.ClickEvent.SuggestCommand(
							"/powers horizon clear " + well.id()))), false);
		}
		return wells.size();
	}

	private static int clear(CommandSourceStack source, String value) {
		UUID id;
		try {
			id = UUID.fromString(value);
		} catch (IllegalArgumentException ignored) {
			source.sendFailure(Component.literal("Choose a cast ID from /powers horizon list."));
			return 0;
		}
		boolean removed = id.toString().equalsIgnoreCase(value) && OrbitArts.dismiss(source.getServer(), id);
		OperatorCommandAudit.record(source, OperatorAuditAction.CATASTROPHIC_RITUAL,
				removed ? OperatorAuditResult.SUCCESS : OperatorAuditResult.DENIED, id.toString(), "horizon_clear");
		if (!removed) {
			source.sendFailure(Component.literal("That horizon is no longer open."));
			return 0;
		}
		source.sendSuccess(() -> Component.literal("Closed Event Horizon " + id + "."), true);
		return 1;
	}
}
