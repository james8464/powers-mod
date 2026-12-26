package com.powers.power.rites;

import com.powers.config.ResolvedPowerPolicy;
import com.powers.fx.PowerFx;
import com.powers.player.SkillSystem;
import com.powers.power.MagicUseGate;
import com.powers.protection.PowerProtection;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import com.powers.util.PowerMessages;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** One sustained working per caster. Each follows its original ground or physical anchor. */
public final class EarthRites {
	private static final Map<UUID, Working> ACTIVE = new LinkedHashMap<>();
	private static int silences;

	private EarthRites() {}

	abstract static class Working {
		final ServerLevel level;
		final Rite rite;
		final BlockPos origin;
		final int rank;
		final long expires;

		Working(ServerPlayer p, Rite rite, BlockPos origin, int duration) {
			this.level = p.level();
			this.rite = rite;
			this.origin = origin.immutable();
			rank = Math.clamp(SkillSystem.effectiveLevel(p), 0, 10);
			expires = level.getGameTime() + duration;
		}

		abstract boolean step(ServerPlayer owner);
	}

	static boolean active(ServerPlayer p, Rite rite) {
		var current = ACTIVE.get(p.getUUID());
		return current != null && current.rite == rite;
	}

	static boolean cast(ServerPlayer p, Rite rite, boolean dark) {
		if (active(p, rite)) {
			clear(p.getUUID());
			return true;
		}
		if (PowerProtection.isSafeZone(p.level(), p.position())) return false;
		if (rite == Rite.RECLAIM) {
			int restored = ScarMemory.restore(p);
			return restored != 0 || fail(p, "No recent scars can be mended here.");
		}
		if (rite == Rite.TREMOR) return sense(p);
		if (ACTIVE.size() >= 32 || ACTIVE.containsKey(p.getUUID()))
			return fail(p, "Release your current working first.");
		Working next;
		if (rite == Rite.SUNDERING) {
			if (!p.isShiftKeyDown() && !ResolvedPowerPolicy.resolve(p.level()).allowTerrainDamage())
				return fail(p, "Sneak to send a shock without digging.");
			next = new Fault(p);
			if (!next.step(p)) return fail(p, "Stand on natural ground facing earth or stone.");
		} else {
			var site = aimedBlock(p, 40);
			if (site == null || !AnchoredRite.matches(p.level(), site, rite))
				return fail(p, "Aim at " + AnchoredRite.anchorName(rite) + ".");
			if (!PowerProtection.mayRitual(p, p.level(), site)
					|| PowerProtection.isSafeZone(p.level(), Vec3.atCenterOf(site))) return false;
			for (var other : ACTIVE.values()) {
				if (other.level == p.level() && other.origin.equals(site)) return fail(p, "Already bound.");
			}
			next = new AnchoredRite(p, rite, site, dark);
			if (!next.step(p)) return false;
		}
		ACTIVE.put(p.getUUID(), next);
		if (rite == Rite.SILENCE) silences++;
		return true;
	}

	public static boolean aligned(ServerPlayer player, Rite rite, BlockPos locked, double range) {
		return locked != null && locked.equals(aimedBlock(player, Math.min(40, range)))
				&& AnchoredRite.matches(player.level(), locked, rite);
	}

	/** Grimoire channels lock the catalyst, block and discipline at acquisition. */
	public static boolean invoke(ServerPlayer p, Rite rite, BlockPos locked, double range) {
		if (rite != Rite.RECLAIM && rite != Rite.LODESTONE && rite != Rite.SILENCE && rite != Rite.REFUGE)
			return false;
		if (active(p, rite) || (rite != Rite.RECLAIM && (locked == null
				|| !locked.equals(aimedBlock(p, Math.min(40, range)))))) return false;
		boolean success = cast(p, rite, SkillSystem.hasDarknessTag(p));
		if (success) RitePulse.sync(p);
		return success;
	}

	public static BlockPos aimedBlock(ServerPlayer p, double range) {
		var start = p.getEyePosition();
		var axis = p.getLookAngle();
		var end = start.add(axis.scale(range));
		while (range > 0 && !SingularityBounds.loaded(p.level(), start, end)) {
			range -= 2;
			end = start.add(axis.scale(range));
		}
		if (range <= 0) return null;
		var hit = p.level().clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, p));
		return hit.getType() == HitResult.Type.BLOCK ? hit.getBlockPos() : null;
	}

	/** Called only by the regular player Lightning Strike power. */
	public static boolean strike(ServerPlayer p, double range) {
		if (ACTIVE.isEmpty()) return false;
		var pos = aimedBlock(p, Math.min(range, 128));
		if (pos == null) return false;
		for (var entry : ACTIVE.entrySet()) {
			if (entry.getValue() instanceof AnchoredRite anchor && anchor.level == p.level()
					&& anchor.origin.equals(pos)) {
				var owner = p.level().getServer().getPlayerList().getPlayer(entry.getKey());
				if (owner == null || owner.level() != p.level() || !anchor.strike(p, owner)) return false;
				if (anchor.spent()) clear(entry.getKey());
				return true;
			}
		}
		return false;
	}

	public static boolean silenced(LivingEntity target) {
		if (silences == 0 || !(target.level() instanceof ServerLevel level)) return false;
		for (var entry : ACTIVE.entrySet()) {
			if (entry.getValue() instanceof AnchoredRite anchor && anchor.level == level
					&& anchor.rite == Rite.SILENCE && anchor.suppresses(entry.getKey(), target)) return true;
		}
		return false;
	}

	static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		for (var id : List.copyOf(ACTIVE.keySet())) {
			var cast = ACTIVE.get(id);
			var p = server.getPlayerList().getPlayer(id);
			if (cast == null) continue;
			if (p == null || p.level() != cast.level || p.isSpectator() || !MagicUseGate.ongoingAllowed(p)
					|| cast.level.getGameTime() >= cast.expires || !LoadedChunks.contains(cast.level, cast.origin)
					|| PowerProtection.isSafeZone(cast.level, p.position()) || !cast.step(p)) clear(id);
		}
	}

	static void clear(UUID id) {
		var old = ACTIVE.remove(id);
		if (old != null && old.rite == Rite.SILENCE) silences--;
	}

	static void reset() {
		ACTIVE.clear();
		silences = 0;
		ScarMemory.reset();
	}

	private static boolean fail(ServerPlayer p, String reason) {
		PowerMessages.overlay(p, Component.literal(reason));
		return false;
	}

	private static boolean sense(ServerPlayer p) {
		if (!p.onGround()) return fail(p, "Put your feet on the ground.");
		var level = p.level();
		int reach = 12 + 2 * SkillSystem.effectiveLevel(p);
		var contacts = BoundedEntityCandidates.living(level, p.getBoundingBox().inflate(reach), 64,
				t -> t instanceof Mob && t.isAlive() && t.onGround() && !t.isInvisible()
						&& t.getType().getCategory() == MobCategory.MONSTER && p.distanceToSqr(t) <= reach * reach
						&& PowerProtection.mayLocate(p, t), Comparator.comparingDouble(p::distanceToSqr));
		if (contacts.isEmpty()) return fail(p, "The ground is still.");
		// Only the listener sees the bearings. Deeper footsteps give a lower note.
		for (int i = 0; i < Math.min(5, contacts.size()); i++) {
			var delta = contacts.get(i).position().subtract(p.position());
			var d = delta.normalize();
			for (int n = 1; n <= 4; n++) {
				var point = p.getEyePosition().add(d.scale(.6 + n * .4));
				level.sendParticles(p, ParticleTypes.WAX_ON, false, false,
						point.x, Math.max(p.getY() + .1, point.y), point.z, 1, .03, .03, .03, .01);
			}
		}
		var nearest = contacts.getFirst();
		double dy = nearest.getY() - p.getY();
		PowerFx.sound(level, p.position(), SoundEvents.SCULK_CLICKING, .6f, dy < -2 ? .63f : dy > 2 ? 1.6f : 1);
		PowerMessages.overlay(p, Component.literal(nearest.getName().getString() + " · "
				+ Math.round(nearest.distanceTo(p)) + " blocks " + (dy < -2 ? "below" : dy > 2 ? "above" : "away")));
		return true;
	}
}
