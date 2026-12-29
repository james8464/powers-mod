package com.powers.power.artifact;

import com.powers.PowersMod;
import com.powers.companion.ShadowGuard;
import com.powers.fx.PowerFx;
import com.powers.fx.VisualLightning;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.player.DarknessConversion;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.Ability;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.PowerDamage;
import com.powers.power.PowerTargeting;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.power.abilities.VesselPossessionAbility;
import com.powers.protection.PowerProtection;
import com.powers.testing.TestingOverrides;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** One active rite per wielder. Only a deliberate, paid sword use can advance it. */
public final class ConversionRiteAbility extends Ability {
	private static final int STRIKES = 30;
	private static final int MIN_SPACING = 4;
	private static final int MAX_GAP = 80;
	private static final int RANGE = 24;
	private static final double STILL_RADIUS = 0.15;
	private static final Map<UUID, Rite> ACTIVE = new HashMap<>();
	private final ArtifactAlignment alignment;

	public ConversionRiteAbility(ArtifactAlignment alignment) {
		super(PowersMod.id(key(alignment)), Component.translatable("ability.powers." + key(alignment)), 6, false, false);
		this.alignment = alignment;
	}

	private static String key(ArtifactAlignment alignment) {
		return alignment == ArtifactAlignment.DARKNESS ? "darkness_infusion" : "purification";
	}

	private record Rite(ConversionRiteAbility ability, ServerPlayer target, ServerLevel level, Vec3 anchor,
			long lastHit, int hits) {
		boolean continues(ServerPlayer caster, long tick) {
			return caster != null && caster.level() == level && target.level() == level
					&& tick - lastHit <= MAX_GAP && target.isAlive() && !target.isRemoved() && !target.isSpectator()
					&& target.position().distanceToSqr(anchor) <= STILL_RADIUS * STILL_RADIUS
					&& caster.distanceToSqr(target) <= RANGE * RANGE && ability.canCast(caster)
					&& ability.accepts(target) && !AmethystDampening.isDampened(target)
					&& !VesselPossessionAbility.isControlledPlayer(target.getUUID());
		}
	}

	private boolean canCast(ServerPlayer caster) {
		if (!ArtifactWeaponManager.holds(caster, alignment) || !ArtifactWeaponManager.authorized(caster, alignment)
				|| ArtifactWeaponManager.rank(caster, alignment) < 8 || !MagicUseGate.ongoingAllowed(caster)
				|| VesselPossessionAbility.isControlledPlayer(caster.getUUID())) return false;
		var selected = ArtifactWeaponManager.selected(caster, alignment);
		return selected != null && selected.ability() == this;
	}

	private boolean accepts(ServerPlayer target) {
		return SkillSystem.hasDarknessTag(target) == (alignment == ArtifactAlignment.LIGHT);
	}

	@Override
	public boolean activate(ServerPlayer caster, PlayerPowers.PlayerPowersData data) {
		if (!canCast(caster)) return false;
		var id = caster.getUUID();
		var level = caster.level();
		long now = level.getServer().getTickCount();
		var previous = ACTIVE.get(id);
		if (previous != null && now - previous.lastHit() < MIN_SPACING) return false;
		if (!(PowerTargeting.findLivingTarget(caster, RANGE) instanceof ServerPlayer target)
				|| target == caster || target.isSpectator() || !target.isAlive() || target.isRemoved()) {
			return reject(caster, "aim");
		}
		if (!accepts(target)) return reject(caster, "aligned");
		if (AmethystDampening.isDampened(target) || VesselPossessionAbility.isControlledPlayer(target.getUUID())
				|| target.isCreative() && !TestingOverrides.unrestricted(caster.getUUID())
				|| !caster.canHarmPlayer(target) || !PowerProtection.mayHarm(caster, target)
				|| PowerProtection.isSafeZone(level, caster.position())) return reject(caster, "protected");

		boolean dark = alignment == ArtifactAlignment.DARKNESS;
		if (!dark && ShadowGuard.resistsPurification(target)) {
			ACTIVE.remove(id);
			return reject(caster, "shadow");
		}

		// Ground each bolt at a ward before it reaches the player. A shattering hit still counts as blocked.
		if (ForcefieldAbility.absorbDamage(target, new PowerDamage.Lightning(caster), 6.0f)) {
			ACTIVE.remove(id);
			VisualLightning.spawn(level, target.position().add(0, 2.25, 0));
			caster.sendSystemMessage(Component.translatable("conversion.powers.grounded"), true);
			return true;
		}

		boolean continuing = previous != null && previous.ability() == this && previous.target() == target
				&& previous.continues(caster, now);
		int hits = continuing ? previous.hits() + 1 : 1;
		Vec3 anchor = continuing ? previous.anchor() : target.position();
		// Visual bolts are inert on the server. No fire, copper activation, damage or extra singularity hits.
		VisualLightning.spawn(level, target.position(), hits > 1 && hits % 5 != 0);
		if (hits == STRIKES) {
			ACTIVE.remove(id);
			boolean changed = dark ? DarknessConversion.infect(target) : DarknessConversion.purify(target);
			if (changed) caster.sendSystemMessage(Component.translatable("conversion.powers.complete", target.getName()), true);
			return changed;
		}
		ACTIVE.put(id, new Rite(this, target, level, anchor, now, hits));
		if (hits == 1) target.sendSystemMessage(Component.translatable("conversion.powers.warning",
				caster.getName(), Component.translatable("ability.powers." + key(alignment))));
		var progress = Component.translatable("conversion.powers.progress",
				Component.translatable("ability.powers." + key(alignment)), hits, STRIKES);
		caster.sendSystemMessage(progress, true);
		target.sendSystemMessage(Component.translatable("conversion.powers.move", progress), true);
		if (hits % 5 == 0) {
			PowerFx.sound(level, anchor, dark ? SoundEvents.SCULK_CATALYST_BLOOM : SoundEvents.AMETHYST_BLOCK_CHIME,
					0.85f, dark ? 1.35f - hits * 0.024f : 0.7f + hits * 0.035f);
		}
		return true;
	}

	/** The stain climbs from the feet. Purifying light pushes it back down. */
	private void trace(Rite rite) {
		boolean dark = alignment == ArtifactAlignment.DARKNESS;
		var target = rite.target();
		double fraction = (double) rite.hits() / STRIKES;
		double height = 0.12 + (dark ? fraction : 1.0 - fraction) * target.getBbHeight() * 0.78;
		PowerFx.clarityBurst(rite.level(), target.position().add(0, height, 0),
				PowerFx.dust(dark ? 0x08090A : 0xFFEBB3, 0.88f),
				3 + rite.hits() / 8, target.getBbWidth() * 0.52, 0.01);
	}

	private static boolean reject(ServerPlayer caster, String reason) {
		caster.sendSystemMessage(Component.translatable("conversion.powers." + reason), true);
		return false;
	}

	/** A Life Bloom can wash off an unfinished stain. The sword rite remains the
	 * only way to switch an infected player back to Light. Outside a team the
	 * recipient must ask for help by crouching, so bystanders can still heal
	 * around a voluntary conversion without breaking it. */
	public static void breakInfusions(ServerPlayer healer, List<ServerPlayer> companions) {
		if (ACTIVE.isEmpty() || (SkillSystem.hasDarknessTag(healer)
				&& !TestingOverrides.unrestricted(healer.getUUID()))) return;
		var nearby = new HashSet<>(companions);
		var freed = new HashSet<ServerPlayer>();
		var broken = Component.translatable("conversion.powers.broken");
		ACTIVE.entrySet().removeIf(entry -> {
			var rite = entry.getValue();
			if (rite.ability().alignment != ArtifactAlignment.DARKNESS || healer.level() != rite.level()) return false;
			var target = rite.target();
			if (target != healer && !freed.contains(target)) {
				if (!nearby.contains(target) || AmethystDampening.blocksPowerImpact(target)) return false;
				if (!target.isShiftKeyDown() && !healer.isAlliedTo(target)) return false;
				if (!healer.hasLineOfSight(target)) return false;
			}
			var attacker = rite.level().getServer().getPlayerList().getPlayer(entry.getKey());
			if (attacker != null) attacker.sendSystemMessage(broken, true);
			if (freed.add(target)) {
				target.sendSystemMessage(broken, true);
				PowerFx.sound(rite.level(), target.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 0.65F, 1.35F);
			}
			return true;
		});
	}

	/** The original anchor catches a step away and back between consecutive strikes. */
	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		long now = server.getTickCount();
		ACTIVE.entrySet().removeIf(entry -> {
			var caster = server.getPlayerList().getPlayer(entry.getKey());
			var rite = entry.getValue();
			if (rite.continues(caster, now)) {
				if (now - rite.lastHit() < 20 && (now + rite.target().getId()) % 5 == 0) {
					rite.ability().trace(rite);
				}
				return false;
			}
			var broken = Component.translatable("conversion.powers.broken");
			if (caster != null) caster.sendSystemMessage(broken, true);
			if (!rite.target().isRemoved() && rite.ability().accepts(rite.target()))
				rite.target().sendSystemMessage(broken, true);
			return true;
		});
	}

	public static void forget(UUID id) {
		ACTIVE.remove(id);
		ACTIVE.values().removeIf(rite -> rite.target().getUUID().equals(id));
	}

	public static void clear() {
		ACTIVE.clear();
	}
}
