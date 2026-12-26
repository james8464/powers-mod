package com.powers.power.rites;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.powers.PowersMod;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.network.PacketRateLimiter;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.Ability;
import com.powers.power.AbilityActivationService;
import com.powers.power.MagicUseGate;
import com.powers.testing.TestingOverrides;
import com.powers.util.PowerMessages;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import java.util.EnumMap;
import java.util.UUID;

/** Server ownership of costs, cooldowns, school interactions and free follow-ups. */
public final class RiteCasting extends Ability {
	private static final EnumMap<Rite, RiteCasting> CASTS = new EnumMap<>(Rite.class);
	static {
		for (var rite : Rite.DIAL) CASTS.put(rite, new RiteCasting(rite));
	}

	public final Rite rite;

	private RiteCasting(Rite rite) {
		super(PowersMod.id("rite/" + rite.key), Component.literal(rite.title), rite.recovery * 20, false, false);
		this.rite = rite;
	}

	public static LiteralArgumentBuilder<CommandSourceStack> commands() {
		var root = Commands.literal("rite").executes(ctx -> {
			var player = ctx.getSource().getPlayerOrException();
			player.sendSystemMessage(Component.literal("The Astrolabe  •  Choose a rite with H, then cast with J."));
			for (var rite : Rite.DIAL) player.sendSystemMessage(Component.literal(
					"/powers rite " + rite.key + "   " + rite.title + "   ·   Rank " + rite.rank)
					.withColor(rite.color & 0xffffff));
			return 1;
		});
		for (var rite : Rite.DIAL) root.then(Commands.literal(rite.key).executes(ctx ->
				cast(ctx.getSource().getPlayerOrException(), rite) ? 1 : 0));
		return root.then(Commands.literal("restore").executes(ctx -> {
			var p = ctx.getSource().getPlayerOrException();
			if (!mayRequest(p) || !MagicUseGate.passes(p, true)) return 0;
			return CelestialRite.undo(p) ? 1 : 0;
		}));
	}

	private static boolean mayRequest(ServerPlayer p) {
		return p.isAlive() && !p.isRemoved() && !p.isSpectator()
				&& PacketRateLimiter.allow(p, PacketRateLimiter.Lane.RITUAL);
	}

	public static boolean cast(ServerPlayer p, Rite rite) {
		if (!mayRequest(p)) return false;
		var ability = CASTS.get(rite);
		if (!ability.isSelectionAction(p) && !TestingOverrides.unrestricted(p.getUUID())
				&& !p.gameMode().isCreative() && SkillSystem.effectiveLevel(p) < rite.rank) {
			PowerMessages.overlay(p, Component.literal(rite.title + " opens at rank " + rite.rank + "."));
			return false;
		}
		boolean success = AbilityActivationService.activate(p, ability, ability.id().toString())
				== AbilityActivationService.Result.ACTIVATED;
		if (success) RitePulse.sync(p);
		return success;
	}

	@Override
	public String magicActionId(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		return rite.school;
	}

	@Override
	public boolean isSelectionAction(ServerPlayer player) {
		return switch (rite) {
			case SUN, MOON -> CelestialRite.active(player);
			case QUICKENING, REWIND, STILLSTRIDE, REWRITE -> TemporalRites.active(player, rite.key);
			default -> CombatRites.active(player, rite.key);
		};
	}

	static boolean darkAlignment(ServerPlayer p) {
		var blade = ArtifactWeaponManager.alignment(p.getMainHandItem());
		return blade != null && ArtifactWeaponManager.authorized(p, blade)
				? blade == ArtifactAlignment.DARKNESS : SkillSystem.hasDarknessTag(p);
	}

	@Override
	public boolean activate(ServerPlayer p, PlayerPowers.PlayerPowersData data) {
		boolean dark = darkAlignment(p);
		boolean success = switch (rite) {
			case SUN, MOON -> CelestialRite.cast(p, rite == Rite.MOON, dark);
			case QUICKENING, REWIND, STILLSTRIDE, REWRITE -> TemporalRites.cast(p, rite.key, dark);
			default -> CombatRites.cast(p, rite.key, dark);
		};
		if (!success && (rite == Rite.GRIP || rite == Rite.EFFIGY || rite == Rite.SUNDER)) {
			PowerMessages.overlay(p, Component.literal(rite == Rite.GRIP
					? "Grip lost. Aim at an unguarded mob within 30 blocks."
					: "No mark. Aim at an exposed creature."));
		}
		return success;
	}

	public static void tick(MinecraftServer server) {
		CelestialRite.tick(server);
		TemporalRites.tick(server);
		CombatRites.tick(server);
		RitePulse.tick(server);
	}

	public static void clear(UUID player) {
		CelestialRite.clear(player);
		TemporalRites.clear(player);
		CombatRites.clear(player);
		RitePulse.clear(player);
	}

	public static void reset() {
		CelestialRite.reset();
		TemporalRites.reset();
		CombatRites.reset();
		RitePulse.reset();
	}
}
