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
		// A stale key-up can only finish an existing channel. Never start or pay for a new one.
		var release = Commands.literal("release");
		for (var rite : Rite.DIAL) {
			if (!rite.channelled()) continue;
			release.then(Commands.literal(rite.key).executes(ctx -> {
				var p = ctx.getSource().getPlayerOrException();
				if (!CASTS.get(rite).isSelectionAction(p)) return 0;
				return cast(p, rite) ? 1 : 0;
			}));
		}
		root.then(release);
		for (String gesture : new String[]{"near", "far", "crush", "rend"}) {
			root.then(Commands.literal(gesture).executes(ctx -> {
				var p = ctx.getSource().getPlayerOrException();
				if (!mayRequest(p) || !CombatRites.active(p, "grip") || !MagicUseGate.ongoingAllowed(p)) return 0;
				boolean result = switch (gesture) {
					case "near", "far" -> CombatRites.adjustGrip(p, gesture.equals("near") ? -1 : 1);
					default -> CombatRites.finishGrip(p, gesture.equals("rend"));
				};
				if (result) RitePulse.sync(p);
				return result ? 1 : 0;
			}));
		}
		return root;
	}

	private static boolean mayRequest(ServerPlayer p) {
		return p.isAlive() && !p.isRemoved() && !p.isSpectator()
				&& PacketRateLimiter.allow(p, PacketRateLimiter.Lane.RITUAL);
	}

	public static boolean unlocked(ServerPlayer p, Rite rite) {
		if (TestingOverrides.unrestricted(p.getUUID()) || p.gameMode().isCreative()
				|| SkillSystem.effectiveLevel(p) >= rite.rank) return true;
		PowerMessages.overlay(p, Component.literal(rite.title + " opens at rank " + rite.rank + "."));
		return false;
	}

	public static RiteCasting forKey(String key) {
		return CASTS.get(Rite.valueOf(key.toUpperCase(java.util.Locale.ROOT)));
	}

	public static boolean cast(ServerPlayer p, Rite rite) {
		return CASTS.get(rite).invoke(p, false);
	}

	/** A held, authorized blade supplies the unlock. The rite still owns all costs and follow-ups. */
	public boolean castFromSword(ServerPlayer p) {
		return ArtifactWeaponManager.isSwordSelection(p, this) && invoke(p, true);
	}

	private boolean invoke(ServerPlayer p, boolean blade) {
		if (!mayRequest(p)) return false;
		var ability = this;
		if (!blade && !ability.isSelectionAction(p) && !unlocked(p, rite)) return false;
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
			case HORIZON -> false;
			case SUNDERING, LODESTONE, REFUGE, SILENCE -> EarthRites.active(player, rite);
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
			case HORIZON -> OrbitArts.cast(p, rite, dark);
			case SUNDERING, RECLAIM, TREMOR, LODESTONE, REFUGE, SILENCE -> EarthRites.cast(p, rite, dark);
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
		ScarMemory.tick(server);
		EarthRites.tick(server);
		TemporalRites.tick(server);
		CombatRites.tick(server);
		OrbitArts.tick(server);
		RitePulse.tick(server);
	}

	public static void clear(UUID player) {
		ScarMemory.clear(player);
		EarthRites.clear(player);
		TemporalRites.clear(player);
		CombatRites.clear(player);
		OrbitArts.clear(player);
		RitePulse.clear(player);
	}

	public static void reset() {
		EarthRites.reset();
		TemporalRites.reset();
		CombatRites.reset();
		OrbitArts.reset();
		RitePulse.reset();
	}
}
